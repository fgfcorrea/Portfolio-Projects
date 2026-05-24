const { createOrder, capturePayment } = require('../config/paypal');
const User = require('../models/User');
const ProductListing = require('../models/ProductListing');
const Invoice = require('../models/Invoice'); // New invoice model
const Store = require('../models/Store'); // Assuming you have a Store model

exports.createPayPalOrder = async (req, res) => {
  try {
    const { products, total, shipping, userId } = req.body;
    
    console.log("Received payment request:", req.body);
    
    // Validate required fields
    if (!products || !Array.isArray(products) || products.length === 0) {
      return res.status(400).json({ 
        success: false, 
        message: 'Products are required and must be a non-empty array' 
      });
    }
    
    if (total === undefined || isNaN(parseFloat(total))) {
      return res.status(400).json({ 
        success: false, 
        message: 'A valid total amount is required' 
      });
    }
    
    if (!userId) {
      return res.status(400).json({ 
        success: false, 
        message: 'User ID is required' 
      });
    }

    // Validate all products are available (commented out for debugging)
    /*
    for (const item of products) {
      const listing = await ProductListing.findById(item.listingId);
      if (!listing || listing.status !== 'active') {
        return res.status(400).json({
          success: false,
          message: `Product ${item.listingId} is no longer available`
        });
      }
    }
    */

    // Create order data for PayPal
    const orderData = {
      purchase_units: [
        {
          amount: {
            currency_code: 'EUR',
            value: parseFloat(total).toFixed(2),
            breakdown: {
              item_total: {
                currency_code: 'EUR',
                value: (parseFloat(total) - (shipping?.cost || 0)).toFixed(2)
              },
              shipping: {
                currency_code: 'EUR',
                value: (shipping?.cost || 0).toFixed(2)
              }
            }
          },
          description: 'Purchase from SecondHand Store'
        }
      ],
      intent: 'CAPTURE',
      // Add these important return URLs
      application_context: {
        return_url: 'http://localhost:3000/payment-success', // Your success page
        cancel_url: 'http://localhost:3000/payment-cancel',  // Your cancel page
        brand_name: 'SecondHand Store',
        shipping_preference: 'NO_SHIPPING',
        user_action: 'PAY_NOW'
      }
    };

    // Store pending order in session for later use
    req.session = req.session || {};
    req.session.pendingOrder = {
      products,
      total: parseFloat(total),
      shipping,
      userId
    };

    // Create the order in PayPal
    const order = await createOrder(orderData);
    
    // Return success with order ID and links
    res.status(200).json({ 
      success: true, 
      orderID: order.id,
      links: order.links
    });
  } catch (error) {
    console.error('Error creating PayPal order:', error);
    res.status(500).json({
      success: false,
      message: 'Failed to create payment order',
      error: error.message
    });
  }
};

exports.capturePayPalPayment = async (req, res) => {
  try {
    const { orderId } = req.body;
    
    if (!orderId) {
      return res.status(400).json({
        success: false,
        message: 'Order ID is required'
      });
    }

    // Capture payment through PayPal API
    const captureData = await capturePayment(orderId);
    
    // Get pending order details
    const pendingOrder = req.session?.pendingOrder;
    if (!pendingOrder) {
      return res.status(400).json({
        success: false,
        message: 'Order details not found'
      });
    }
    
    // Update product listings to sold
    for (const item of pendingOrder.products) {
      await ProductListing.findByIdAndUpdate(item.listingId, { 
        status: 'sold',
        soldDate: new Date()
      });
    }
    
    // Clear user's cart
    await User.findByIdAndUpdate(pendingOrder.userId, { cart: [] });
    
    // Generate invoice
    const invoice = new Invoice({
      invoiceNumber: `INV-${Date.now()}`, // Temporary, will be replaced by proper sequence
      storeId: pendingOrder.products[0]?.storeId, // Assuming all from same store
      userId: pendingOrder.userId,
      items: pendingOrder.products,
      subtotal: pendingOrder.total - (pendingOrder.shipping?.cost || 0),
      shippingCost: pendingOrder.shipping?.cost || 0,
      totalAmount: pendingOrder.total,
      paymentId: orderId
    });
    
    await invoice.save();
    
    // Clear pending order from session
    delete req.session.pendingOrder;
    
    res.status(200).json({
      success: true,
      captureData,
      invoiceId: invoice._id
    });
  } catch (error) {
    console.error('Error capturing PayPal payment:', error);
    res.status(500).json({
      success: false,
      message: 'Failed to capture PayPal payment'
    });
  }
};

exports.processManualPayment = async (req, res) => {
  try {
    const { products, total, shipping, userId, paymentMethod, storeId } = req.body;
    
    console.log("Processing manual payment:", { products, total, shipping, userId, paymentMethod, storeId });
    
    // Validate required fields
    if (!products || !Array.isArray(products) || products.length === 0) {
      return res.status(400).json({ 
        success: false, 
        message: 'Products are required and must be a non-empty array' 
      });
    }
    
    if (total === undefined || isNaN(parseFloat(total))) {
      return res.status(400).json({ 
        success: false, 
        message: 'A valid total amount is required' 
      });
    }
    
    if (!userId) {
      return res.status(400).json({ 
        success: false, 
        message: 'User ID is required' 
      });
    }
    
    // Update product listings to 'pending' since payment is not yet complete
    for (const item of products) {
      await ProductListing.findByIdAndUpdate(item.listingId, { 
        status: 'pending',
        pendingDate: new Date()
      });
    }
    
    // Clear user's cart
    await User.findByIdAndUpdate(userId, { cart: [] });
    
    // Generate invoice
    const currentYear = new Date().getFullYear();
    
    // Handle case where storeId might be null
    let storeCode = 'STORE';
    if (storeId) {
      const storeInfo = await Store.findById(storeId);
      if (storeInfo && storeInfo.nome) {
        storeCode = storeInfo.nome.substring(0, 5).toUpperCase();
      }
    }
    
    // Find existing invoices with similar pattern
    const invoiceCount = await Invoice.countDocuments({
      invoiceNumber: { $regex: `^${storeCode}-${currentYear}` }
    });
    
    const sequenceNumber = (invoiceCount + 1).toString().padStart(5, '0');
    const invoiceNumber = `${storeCode}-${currentYear}-${sequenceNumber}`;
    
    const invoice = new Invoice({
      invoiceNumber,
      storeId: storeId || null, // Make storeId optional
      userId,
      items: products,
      subtotal: parseFloat(total) - (shipping?.cost || 0),
      shippingCost: shipping?.cost || 0,
      totalAmount: parseFloat(total),
      paymentId: `MANUAL-${Date.now()}`,
      status: 'pending', // Mark as pending since payment is not complete
      paymentMethod: paymentMethod || 'Pay on Delivery'
    });
    
    await invoice.save();
    
    res.status(200).json({
      success: true,
      invoiceId: invoice._id,
      message: 'Order placed successfully'
    });
  } catch (error) {
    console.error('Error processing manual payment:', error);
    res.status(500).json({
      success: false,
      message: 'Failed to process order: ' + error.message
    });
  }
};
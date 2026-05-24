const Invoice = require('../models/Invoice');
const Store = require('../models/Store');
const ProductListing = require('../models/ProductListing');

// Generate invoice after successful payment
async function generateInvoice(req, res) {
  try {
    const { paymentId, userId, items, storeId, subtotal, shippingCost = 0 } = req.body;
    
    // Get the current year
    const currentYear = new Date().getFullYear();
    
    // Get store code (first 5 chars of store name or STORE if not available)
    const store = await Store.findById(storeId);
    const storeCode = store ? store.nome.substring(0, 5).toUpperCase() : 'STORE';
    
    // Count existing invoices for this store and year to generate sequence
    const invoiceCount = await Invoice.countDocuments({
      storeId,
      invoiceNumber: { $regex: `^${storeCode}-${currentYear}` }
    });
    
    // Generate invoice number (STORE-YEAR-SEQUENCE)
    const sequenceNumber = (invoiceCount + 1).toString().padStart(5, '0');
    const invoiceNumber = `${storeCode}-${currentYear}-${sequenceNumber}`;
    
    // Create invoice
    const invoice = new Invoice({
      invoiceNumber,
      storeId,
      userId,
      items,
      subtotal,
      shippingCost,
      totalAmount: subtotal + shippingCost,
      paymentId
    });
    
    await invoice.save();
    
    // Update product listings to sold status
    for (const item of items) {
      await ProductListing.findByIdAndUpdate(item.listingId, { status: 'sold' });
    }
    
    res.status(201).json({ success: true, invoice });
  } catch (error) {
    console.error('Error generating invoice:', error);
    res.status(500).json({ success: false, message: 'Failed to generate invoice' });
  }
}

// Get invoice by ID
async function getInvoiceById(req, res) {
  try {
    const { invoiceId } = req.params;
    
    const invoice = await Invoice.findById(invoiceId)
      .populate('storeId')
      .populate('userId')
      .populate({
        path: 'items.listingId',
        populate: { path: 'productId' }
      });
      
    if (!invoice) {
      return res.status(404).json({ success: false, message: 'Invoice not found' });
    }
    
    res.status(200).json({ success: true, invoice });
  } catch (error) {
    console.error('Error fetching invoice:', error);
    res.status(500).json({ success: false, message: 'Failed to fetch invoice' });
  }
}

// Add to server/controllers/invoice.js
// Update the getUserInvoices function with better error handling
async function getUserInvoices(req, res) {
  try {
    // Check for authentication
    if (!req.user) {
      return res.status(401).json({
        success: false,
        message: 'Authentication required'
      });
    }
    
    // Try to get userId from different possible sources
    let userId;
    
    // Check if user ID is available directly
    if (req.user._id) {
      userId = req.user._id;
    } 
    // Or if user is stored differently in the request
    else if (req.user.userId) {
      userId = req.user.userId;
    }
    // If still no userId, check if the entire user object is the ID
    else if (typeof req.user === 'string') {
      userId = req.user;
    } else {
      console.error('Cannot determine user ID from request:', req.user);
      return res.status(400).json({
        success: false,
        message: 'User ID not found in request'
      });
    }
    
    console.log('Fetching invoices for user ID:', userId);
    
    // Use a more robust query with try/catch for the populate operations
    try {
      const invoices = await Invoice.find({ userId })
        .sort({ createdAt: -1 })
        .populate('storeId');
      
      console.log(`Found ${invoices.length} invoices for user ${userId}`);
      
      return res.status(200).json({ 
        success: true, 
        invoices 
      });
    } catch (dbError) {
      console.error('Database error when fetching invoices:', dbError);
      return res.status(500).json({
        success: false,
        message: 'Database error when fetching invoices: ' + dbError.message
      });
    }
  } catch (error) {
    console.error('Error in getUserInvoices:', error);
    return res.status(500).json({ 
      success: false, 
      message: 'Failed to fetch invoices: ' + error.message 
    });
  }
}

// Add to module.exports
module.exports = { generateInvoice, getInvoiceById, getUserInvoices };
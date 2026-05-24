const Shipping = require('../models/Shipping');
const Order = require('../models/Order'); // You'll need to create this

// Get available shipping methods
async function getShippingMethods(req, res) {
  try {
    const methods = await Shipping.find({ active: true });
    res.status(200).json({ success: true, methods });
  } catch (error) {
    console.error('Error fetching shipping methods:', error);
    res.status(500).json({ success: false, message: 'Failed to fetch shipping methods' });
  }
}

// Calculate shipping cost based on cart and selected method
async function calculateShipping(req, res) {
  try {
    const { methodId, cartTotal } = req.body;
    
    const method = await Shipping.findById(methodId);
    if (!method) {
      return res.status(404).json({ success: false, message: 'Shipping method not found' });
    }
    
    let shippingCost = method.price;
    
    // Apply free shipping for orders over 50€
    if (method.name === 'Envio Normal' && cartTotal >= 50) {
      shippingCost = 0;
    }
    
    res.status(200).json({ 
      success: true, 
      shippingCost,
      methodName: method.name,
      estimatedDelivery: method.estimatedDays
    });
  } catch (error) {
    console.error('Error calculating shipping:', error);
    res.status(500).json({ success: false, message: 'Failed to calculate shipping cost' });
  }
}

async function createShippingMethod(req, res) {
  try {
    const { name, description, price, estimatedDays, provider } = req.body;
    
    if (!name || !description || price === undefined || !estimatedDays || !provider) {
      return res.status(400).json({ success: false, message: 'All fields are required' });
    }
    
    const method = new Shipping({
      name,
      description,
      price: parseFloat(price),
      estimatedDays,
      provider,
      active: true
    });
    
    await method.save();
    res.status(201).json({ success: true, method });
  } catch (error) {
    console.error('Error creating shipping method:', error);
    res.status(500).json({ success: false, message: 'Failed to create shipping method' });
  }
}

async function updateShippingMethod(req, res) {
  try {
    const { methodId } = req.params;
    const updates = req.body;
    
    const method = await Shipping.findByIdAndUpdate(
      methodId,
      updates,
      { new: true }
    );
    
    if (!method) {
      return res.status(404).json({ success: false, message: 'Shipping method not found' });
    }
    
    res.status(200).json({ success: true, method });
  } catch (error) {
    console.error('Error updating shipping method:', error);
    res.status(500).json({ success: false, message: 'Failed to update shipping method' });
  }
}

async function deleteShippingMethod(req, res) {
  try {
    const { methodId } = req.params;
    
    const method = await Shipping.findByIdAndDelete(methodId);
    
    if (!method) {
      return res.status(404).json({ success: false, message: 'Shipping method not found' });
    }
    
    res.status(200).json({ success: true, message: 'Shipping method deleted' });
  } catch (error) {
    console.error('Error deleting shipping method:', error);
    res.status(500).json({ success: false, message: 'Failed to delete shipping method' });
  }
}

// Update module.exports
module.exports = { 
  getShippingMethods, 
  calculateShipping,
  createShippingMethod,
  updateShippingMethod,
  deleteShippingMethod
};
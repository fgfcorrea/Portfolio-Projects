const User = require('../models/User');
const Charity = require('../models/Charity');
const Product = require('../models/Product');

// Make a donation to a charity event
async function makeDonation(req, res) {
  try {
    const { userId } = req.user;
    const { charityId, productId, quantity = 1 } = req.body;
    
    if (!charityId || !productId) {
      return res.status(400).json({ message: "Charity ID and Product ID are required" });
    }
    
    const user = await User.findById(userId);
    if (!user) {
      return res.status(404).json({ message: "User not found" });
    }
    
    const charity = await Charity.findById(charityId);
    if (!charity) {
      return res.status(404).json({ message: "Charity event not found" });
    }
    
    // Check if charity is still active
    if (charity.status !== 'active') {
      return res.status(400).json({ message: `This charity event is ${charity.status} and not accepting donations` });
    }
    
    // Check if the product exists
    const product = await Product.findById(productId);
    if (!product) {
      return res.status(404).json({ message: "Product not found" });
    }
    
    // Check if the product is in the charity's equipment list
    const equipmentItem = charity.equipmentList.find(item => 
      item.productId.toString() === productId.toString()
    );
    
    if (!equipmentItem) {
      return res.status(400).json({ message: "This product is not in the charity's needed equipment list" });
    }
    
    // Check if the donation would exceed what's needed
    if (equipmentItem.receivedQuantity + quantity > equipmentItem.quantity) {
      return res.status(400).json({ 
        message: `Cannot donate ${quantity} units. Only ${equipmentItem.quantity - equipmentItem.receivedQuantity} more needed` 
      });
    }
    
    // Add donation to charity
    charity.donations.push({
      donorId: userId,
      productId,
      quantity,
      donationDate: new Date()
    });
    
    // Update received quantity
    equipmentItem.receivedQuantity += quantity;
    
    // Check if charity is now complete
    const isComplete = charity.equipmentList.every(item => 
      item.receivedQuantity >= item.quantity
    );
    
    if (isComplete) {
      charity.status = 'completed';
    }
    
    await charity.save();
    
    // Add to user's donation history
    user.donations.push({
      charityId,
      equipmentIds: [productId],
      donationDate: new Date()
    });
    
    // Ensure user has donor role
    if (!user.roles.includes('donor')) {
      user.roles.push('donor');
    }
    
    await user.save();
    
    return res.status(200).json({
      message: "Donation successfully made",
      donation: {
        charityId,
        productId,
        quantity,
        donationDate: new Date()
      },
      charityStatus: charity.status
    });
    
  } catch (error) {
    console.error('Make donation error:', error);
    return res.status(500).json({ message: "Error making donation", error: error.message });
  }
}

// Get user's donation history
async function getDonationHistory(req, res) {
  try {
    const { userId } = req.user;
    
    const user = await User.findById(userId)
      .populate({
        path: 'donations.charityId',
        select: 'name entity status'
      })
      .populate({
        path: 'donations.equipmentIds',
        select: 'marca modelo tipo'
      });
    
    if (!user) {
      return res.status(404).json({ message: "User not found" });
    }
    
    return res.status(200).json({
      donations: user.donations
    });
    
  } catch (error) {
    console.error('Get donation history error:', error);
    return res.status(500).json({ message: "Error fetching donation history", error: error.message });
  }
}

module.exports = {
  makeDonation,
  getDonationHistory
};
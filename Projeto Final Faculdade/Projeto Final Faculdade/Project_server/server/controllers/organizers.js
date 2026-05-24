const User = require('../models/User');
const Charity = require('../models/Charity');
const Product = require('../models/Product');


// Create a new charity event
async function createCharityEvent(req, res) {
  try {
    const { userId } = req.user;
    const { name, description, entity, equipmentList, dateLimit } = req.body;
    
    if (!name || !description || !entity || !equipmentList || !dateLimit) {
      return res.status(400).json({ message: "All fields are required" });
    }
    
    const user = await User.findById(userId);
    if (!user) {
      return res.status(404).json({ message: "User not found" });
    }
    
    // Validate equipment list
    if (!Array.isArray(equipmentList) || equipmentList.length === 0) {
      return res.status(400).json({ message: "Equipment list must be a non-empty array" });
    }
    
    // Validate each equipment item
    const validatedEquipmentList = [];
    for (const item of equipmentList) {
      if (!item.productId || !item.quantity || item.quantity < 1) {
        return res.status(400).json({ message: "Each equipment item must have productId and quantity > 0" });
      }
      
      // Check if product exists
      const product = await Product.findById(item.productId);
      if (!product) {
        return res.status(404).json({ message: `Product with ID ${item.productId} not found` });
      }
      
      validatedEquipmentList.push({
        productId: item.productId,
        quantity: item.quantity,
        receivedQuantity: 0
      });
    }
    
    // Create charity event
    const charityEvent = new Charity({
      name,
      description,
      organizerId: userId,
      entity,
      equipmentList: validatedEquipmentList,
      dateLimit: new Date(dateLimit),
      status: 'active'
    });
    
    await charityEvent.save();
    
    // Add to user's organized events
    user.organizedEvents.push(charityEvent._id);
    
    // Ensure user has organizer role
    if (!user.roles.includes('organizer')) {
      user.roles.push('organizer');
    }
    
    await user.save();
    
    return res.status(201).json({
      message: "Charity event created successfully",
      charity: charityEvent
    });
    
  } catch (error) {
    console.error('Create charity event error:', error);
    return res.status(500).json({ message: "Error creating charity event", error: error.message });
  }
}

// Update charity event
async function updateCharityEvent(req, res) {
  try {
    const { userId } = req.user;
    const { charityId } = req.params;
    const { name, description, entity, equipmentList, dateLimit, status } = req.body;
    
    if (!charityId) {
      return res.status(400).json({ message: "Charity ID is required" });
    }
    
    const charity = await Charity.findById(charityId);
    if (!charity) {
      return res.status(404).json({ message: "Charity event not found" });
    }
    
    // Check if user is the organizer
    if (charity.organizerId.toString() !== userId) {
      return res.status(403).json({ message: "Only the organizer can update this charity event" });
    }
    
    // Update fields if provided
    if (name) charity.name = name;
    if (description) charity.description = description;
    if (entity) charity.entity = entity;
    if (dateLimit) charity.dateLimit = new Date(dateLimit);
    if (status && ['active', 'completed', 'expired'].includes(status)) {
      charity.status = status;
    }
    
    // Update equipment list if provided
    if (Array.isArray(equipmentList) && equipmentList.length > 0) {
      // Only allow updating equipment list if no donations have been made
      if (charity.donations.length > 0) {
        return res.status(400).json({ message: "Cannot update equipment list after donations have been made" });
      }
      
      // Validate each equipment item
      const validatedEquipmentList = [];
      for (const item of equipmentList) {
        if (!item.productId || !item.quantity || item.quantity < 1) {
          return res.status(400).json({ message: "Each equipment item must have productId and quantity > 0" });
        }
        
        // Check if product exists
        const product = await Product.findById(item.productId);
        if (!product) {
          return res.status(404).json({ message: `Product with ID ${item.productId} not found` });
        }
        
        validatedEquipmentList.push({
          productId: item.productId,
          quantity: item.quantity,
          receivedQuantity: 0
        });
      }
      
      charity.equipmentList = validatedEquipmentList;
    }
    
    await charity.save();
    
    return res.status(200).json({
      message: "Charity event updated successfully",
      charity
    });
    
  } catch (error) {
    console.error('Update charity event error:', error);
    return res.status(500).json({ message: "Error updating charity event", error: error.message });
  }
}

// Update the getOrganizedEvents function to be more reliable
async function getOrganizedEvents(req, res) {
  try {
    const { userId } = req.user;
    console.log('Getting organized events for user:', userId);
    
    // Find charity events where the user is the organizer
    const events = await Charity.find({ organizerId: userId })
      .populate('organizerId', 'nome email')
      .populate('equipmentList.productId', 'marca modelo tipo')
      .lean();
      
    console.log(`Found ${events.length} events for user ${userId}`);
    
    return res.status(200).json({ events });
  } catch (error) {
    console.error('Get organized events error:', error);
    return res.status(500).json({ 
      message: "Error fetching organized events", 
      error: error.message 
    });
  }
}

// Get charity event details including donations
async function getCharityEventDetails(req, res) {
  try {
    const { charityId } = req.params;
    
    if (!charityId) {
      return res.status(400).json({ message: "Charity ID is required" });
    }
    
    const charity = await Charity.findById(charityId)
      .populate('organizerId', 'nome email')
      .populate('equipmentList.productId', 'marca modelo tipo')
      .populate('donations.donorId', 'nome email')
      .populate('donations.productId', 'marca modelo tipo');
    
    if (!charity) {
      return res.status(404).json({ message: "Charity event not found" });
    }
    
    return res.status(200).json({
      charity
    });
    
  } catch (error) {
    console.error('Get charity event details error:', error);
    return res.status(500).json({ message: "Error fetching charity event details", error: error.message });
  }
}

// Replace the getAllCharityEvents function with this more robust version
async function getAllCharityEvents(req, res) {
  try {
    console.log('Fetching all charity events...');
    
    // Get raw charity data with minimal processing
    const charities = await Charity.find().lean();
    console.log(`Found ${charities.length} charity events`);
    
    if (!charities) {
      return res.status(200).json([]);
    }
    
    // Super simple response with minimal transformation
    return res.status(200).json(
      charities.map(charity => ({
        _id: charity._id,
        name: charity.name || 'Unnamed Charity',
        description: charity.description || '',
        entity: charity.entity || '',
        organizerId: charity.organizerId || null,
        dateCreated: charity.dateCreated || new Date(),
        dateLimit: charity.dateLimit || new Date(),
        status: charity.status || 'active',
        equipmentList: [], // Provide empty arrays to prevent null errors
        donations: []
      }))
    );
  } catch (error) {
    console.error('Error getting all charity events:', error);
    // Send a simpler error response
    return res.status(500).json({ 
      message: "Failed to fetch charity events"
    });
  }
}


// Update the module.exports to include the new function
module.exports = {
  createCharityEvent,
  updateCharityEvent,
  getOrganizedEvents,
  getCharityEventDetails,
  getAllCharityEvents,  // Add this line
};
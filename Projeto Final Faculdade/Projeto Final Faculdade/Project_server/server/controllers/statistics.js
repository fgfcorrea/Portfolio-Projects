const Product = require("../models/Product");
const ProductListing = require("../models/ProductListing");
const User = require('../models/User');
const Store = require("../models/Store");
const Repair = require("../models/Repair");
const Charity = require("../models/Charity");

// Get statistics for unsold equipment and sales per store
async function getStoreStatistics(req, res) {
  try {
    const stores = await Store.find();
    const statistics = await Promise.all(
      stores.map(async (store) => {
        // Get all listings for this store
        const allListings = await ProductListing.find({ storeId: store._id });
        
        // Get unsold (available) listings
        const unsoldListings = await ProductListing.find({ 
          storeId: store._id,
          status: 'available'
        });
        
        // Get sold listings
        const soldListings = await ProductListing.find({ 
          storeId: store._id,
          status: 'sold'
        });
        
        // Calculate total sales
        const totalSales = soldListings.reduce(
          (total, listing) => total + listing.sellingPrice, 
          0
        );
        
        return {
          storeId: store._id,
          storeName: store.nome,
          storeAddress: store.morada,
          totalListings: allListings.length,
          unsoldCount: unsoldListings.length,
          soldCount: soldListings.length,
          totalSales: totalSales,
          averagePrice: soldListings.length > 0 
            ? totalSales / soldListings.length 
            : 0
        };
      })
    );
    
    return res.status(200).json(statistics);
  } catch (error) {
    console.error('Error fetching store statistics:', error);
    return res.status(500).json({ 
      message: "Failed to fetch store statistics", 
      error: error.message 
    });
  }
}

// Get repair statistics per store
async function getRepairStatistics(req, res) {
  try {
    const stores = await Store.find();
    const statistics = await Promise.all(
      stores.map(async (store) => {
        // Get all repairs for this store
        const allRepairs = await Repair.find({ storeId: store._id });
        
        // Count repairs by status
        const pendingRepairs = allRepairs.filter(r => r.status === 'Pending').length;
        const nonRepairableCount = allRepairs.filter(r => r.status === 'Not repairable').length;
        const semiRepairableCount = allRepairs.filter(r => r.status === 'Semi-repairable').length;
        const repairableCount = allRepairs.filter(r => r.status === 'Repairable').length;
        
        return {
          storeId: store._id,
          storeName: store.nome,
          storeAddress: store.morada,
          totalRepairs: allRepairs.length,
          pendingRepairs,
          nonRepairableCount,
          semiRepairableCount,
          repairableCount
        };
      })
    );
    
    return res.status(200).json(statistics);
  } catch (error) {
    console.error('Error fetching repair statistics:', error);
    return res.status(500).json({ 
      message: "Failed to fetch repair statistics", 
      error: error.message 
    });
  }
}

// Replace the getCharityStatistics function with this updated version:
async function getCharityStatistics(req, res) {
  try {
    const charityProjects = await Charity.find().populate('equipmentList.productId');
    
    const statistics = charityProjects.map(project => {
      // Calculate total equipment needed
      const totalEquipmentNeeded = project.equipmentList.reduce(
        (total, item) => total + item.quantity, 
        0
      );
      
      // Calculate total equipment received
      const totalEquipmentReceived = project.equipmentList.reduce(
        (total, item) => total + (item.receivedQuantity || 0), 
        0
      );
      
      // Calculate completion percentage
      const completionPercentage = totalEquipmentNeeded > 0
        ? Math.min(100, (totalEquipmentReceived / totalEquipmentNeeded) * 100)
        : 0;
      
      // Calculate days remaining until deadline
      const daysRemaining = Math.ceil(
        (new Date(project.dateLimit) - new Date()) / (1000 * 60 * 60 * 24)
      );
      
      // Count unique donors
      const uniqueDonorIds = new Set();
      project.donations.forEach(donation => {
        uniqueDonorIds.add(donation.donorId.toString());
      });
      
      return {
        projectId: project._id,
        organizer: project.organizerId?.nome || 'Unknown',
        entity: project.entity,
        name: project.name,
        totalEquipmentNeeded,
        donorsCount: uniqueDonorIds.size,
        completionPercentage,
        daysRemaining,
        isActive: project.status === 'active'
      };
    });
    
    return res.status(200).json(statistics);
  } catch (error) {
    console.error('Error fetching charity statistics:', error);
    return res.status(500).json({ 
      message: "Failed to fetch charity statistics", 
      error: error.message 
    });
  }
}

// Get average selling time by brand
async function getBrandSellingTimeStatistics(req, res) {
  try {
    // Get all sold listings with their products
    const soldListings = await ProductListing.find({ 
      status: 'sold' 
    }).populate('productId');
    
    // Group by brand
    const brandGroups = {};
    
    for (const listing of soldListings) {
      if (!listing.productId) continue;
      
      const brand = listing.productId.marca;
      if (!brandGroups[brand]) {
        brandGroups[brand] = [];
      }
      
      // Calculate time to sell in days (difference between listing date and current date as proxy for sold date)
      // In a real system, you'd store the actual sold date
      const listedDate = new Date(listing.dateListed);
      const soldDate = new Date(); // This is a proxy, ideally you'd have actual soldDate
      const daysToSell = Math.ceil((soldDate - listedDate) / (1000 * 60 * 60 * 24));
      
      brandGroups[brand].push(daysToSell);
    }
    
    // Calculate average selling time for each brand
    const statistics = Object.keys(brandGroups).map(brand => {
      const sellingTimes = brandGroups[brand];
      const averageTime = sellingTimes.reduce((sum, time) => sum + time, 0) / sellingTimes.length;
      
      return {
        brand,
        totalSold: sellingTimes.length,
        averageSellingTimeDays: Math.round(averageTime * 10) / 10, // Round to 1 decimal place
        fastestSale: Math.min(...sellingTimes),
        slowestSale: Math.max(...sellingTimes)
      };
    });
    
    return res.status(200).json(statistics);
  } catch (error) {
    console.error('Error fetching brand selling time statistics:', error);
    return res.status(500).json({ 
      message: "Failed to fetch brand selling statistics", 
      error: error.message 
    });
  }
}

// Get interest manifestation statistics
async function getInterestStatistics(req, res) {
  try {
    // Get all products with interest counts
    const products = await Product.find();
    
    const statistics = await Promise.all(
      products.map(async (product) => {
        // Count users interested in this product
        const interestedUsers = await User.countDocuments({
          'interested.productId': product._id
        });
        
        // Get number of listings for this product
        const listingsCount = await ProductListing.countDocuments({
          productId: product._id
        });
        
        // Get number of sold listings for this product
        const soldListingsCount = await ProductListing.countDocuments({
          productId: product._id,
          status: 'sold'
        });
        
        return {
          productId: product._id,
          productName: `${product.marca} ${product.modelo}`,
          category: product.categoria || product.tipo,
          interestCount: interestedUsers,
          listingsCount,
          soldListingsCount,
          // Calculate conversion rate: what percentage of interests led to sales
          conversionRate: interestedUsers > 0 
            ? (soldListingsCount / interestedUsers) * 100 
            : 0
        };
      })
    );
    
    // Sort by interest count descending
    statistics.sort((a, b) => b.interestCount - a.interestCount);
    
    return res.status(200).json(statistics);
  } catch (error) {
    console.error('Error fetching interest statistics:', error);
    return res.status(500).json({ 
      message: "Failed to fetch interest statistics", 
      error: error.message 
    });
  }
}

module.exports = {
  getStoreStatistics,
  getRepairStatistics,
  getCharityStatistics,
  getBrandSellingTimeStatistics,
  getInterestStatistics
};
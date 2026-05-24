
/* const mongoose = require("mongoose");

const ProductListingSchema = new mongoose.Schema({
  productId: { type: mongoose.Schema.Types.ObjectId, ref: 'Product', required: true }, 
  sellingPrice: { type: Number, required: true }, 
  condition: { type: String, enum: ['New', 'Used - Like New', 'Used - Very Good', 'Used - Good', 'Used - Fair', 'Repair'], required: true },
  seller: { type: mongoose.Schema.Types.ObjectId, ref: 'User', default: null },
  status: { type: String, enum: ['available', 'sold', 'pending', 'archived'], required: true, default: 'available' },
  notes: { type: String }, 
  dateListed: { type: Date, default: Date.now },
  isRetailStock: { type: Boolean, default: false }
});

module.exports = mongoose.model("ProductListing", ProductListingSchema); */


const mongoose = require("mongoose");

const ProductListingSchema = new mongoose.Schema({
  productId: { type: mongoose.Schema.Types.ObjectId, ref: 'Product', required: true }, 
  sellingPrice: { type: Number, required: true }, 
  condition: { type: String, enum: ['New', 'Used - Like New', 'Used - Very Good', 'Used - Good', 'Used - Fair', 'Repair'], required: true },
  seller: { type: mongoose.Schema.Types.ObjectId, ref: 'User', default: null },
  // Add store reference
  storeId: { type: mongoose.Schema.Types.ObjectId, ref: 'Store', required: true },
  status: { type: String, enum: ['available', 'sold', 'pending', 'archived'], required: true, default: 'available' },
  notes: { type: String }, 
  dateListed: { type: Date, default: Date.now },
  isRetailStock: { type: Boolean, default: false }
});

module.exports = mongoose.model("ProductListing", ProductListingSchema);
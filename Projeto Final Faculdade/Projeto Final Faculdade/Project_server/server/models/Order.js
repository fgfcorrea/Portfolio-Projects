const mongoose = require("mongoose");

const OrderSchema = new mongoose.Schema({
  userId: { type: mongoose.Schema.Types.ObjectId, ref: "User", required: true },
  items: [{
    listingId: { type: mongoose.Schema.Types.ObjectId, ref: "ProductListing", required: true },
    productId: { type: mongoose.Schema.Types.ObjectId, ref: "Product" },
    price: { type: Number, required: true },
    quantity: { type: Number, required: true, default: 1 }
  }],
  shipping: {
    methodId: { type: mongoose.Schema.Types.ObjectId, ref: "Shipping" },
    name: { type: String },
    cost: { type: Number, default: 0 },
    estimatedDelivery: { type: String }
  },
  subtotal: { type: Number, required: true },
  total: { type: Number, required: true },
  status: { 
    type: String, 
    enum: ['pending', 'processing', 'shipped', 'delivered', 'cancelled'], 
    default: 'pending'
  },
  paymentId: { type: String },
  createdAt: { type: Date, default: Date.now },
  updatedAt: { type: Date, default: Date.now }
});

module.exports = mongoose.model("Order", OrderSchema);
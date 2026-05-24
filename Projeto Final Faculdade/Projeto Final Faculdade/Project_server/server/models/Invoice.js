const mongoose = require("mongoose");

const InvoiceSchema = new mongoose.Schema({
  invoiceNumber: { type: String, required: true }, // Format: STORE-YEAR-SEQUENCE (e.g., ST001-2023-00001)
  storeId: { type: mongoose.Schema.Types.ObjectId, ref: "Store" }, // Make this optional
  userId: { type: mongoose.Schema.Types.ObjectId, ref: "User", required: true },
  items: [{
    productId: { type: mongoose.Schema.Types.ObjectId, ref: "Product" },
    listingId: { type: mongoose.Schema.Types.ObjectId, ref: "ProductListing" },
    price: { type: Number, required: true },
    quantity: { type: Number, required: true, default: 1 }
  }],
  subtotal: { type: Number, required: true },
  shippingCost: { type: Number, default: 0 },
  totalAmount: { type: Number, required: true },
  paymentId: { type: String, required: true }, // PayPal order ID or Manual payment ID
  paymentMethod: { type: String, default: 'PayPal' }, // Add payment method field
  status: { type: String, enum: ['pending', 'paid', 'refunded', 'partial_refund'], default: 'paid' },
  createdAt: { type: Date, default: Date.now }
});

module.exports = mongoose.model("Invoice", InvoiceSchema);
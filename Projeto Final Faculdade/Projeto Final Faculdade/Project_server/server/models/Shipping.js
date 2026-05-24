const mongoose = require("mongoose");

const ShippingSchema = new mongoose.Schema({
  name: { type: String, required: true },
  description: { type: String, required: true },
  price: { type: Number, required: true },
  estimatedDays: { type: String, required: true },
  provider: { type: String, required: true },
  active: { type: Boolean, default: true }
});

module.exports = mongoose.model("Shipping", ShippingSchema);
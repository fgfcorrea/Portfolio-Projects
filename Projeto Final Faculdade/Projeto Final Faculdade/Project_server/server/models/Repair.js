const mongoose = require("mongoose");

const RepairSchema = new mongoose.Schema({
  storeId: { type: mongoose.Schema.Types.ObjectId, ref: "Store", required: true },
  storeNumber: { type: Number, required: true }, // Should be assigned sequentially per store
  productId: { type: mongoose.Schema.Types.ObjectId, ref: "Product", required: true },
  userId: { type: mongoose.Schema.Types.Mixed, required: true }, 
  // Can be an ObjectId (ref to User) or a string (email if user does not exist)
  
  productIssue: { type: String, required: true },
  dateDelivered: { type: Date, default: Date.now },
  employeeId: { type: mongoose.Schema.Types.ObjectId, ref: "Employee", required: true },

  status: {
    type: String,
    enum: ['Pending', 'Not repairable', 'Semi-repairable', 'Repairable'],
    default: 'Pending',
  },

  notifiedToCustomer: { type: Boolean, default: false },
  notificationDate: { type: Date, default: null },
});

module.exports = mongoose.model("Repair", RepairSchema);
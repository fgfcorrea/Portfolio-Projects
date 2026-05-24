/* const mongoose = require("mongoose");

const charityProductSchema = new mongoose.Schema({
  productId: { type: mongoose.Schema.Types.ObjectId, ref: 'Product', required: true },
  quantity: { type: Number, required: true, default: 1 },
});


const CharitySchema = new mongoose.Schema({
  organizer: { type: String, required: true },
  donors: { type: [String], required: true },
  entity: { type: String, required: true },
  equipmentList: [charityProductSchema],
  dateLimit: { type: Date, required: true },
});

module.exports = mongoose.model("Charity", CharitySchema);
 */

const mongoose = require("mongoose");

const charityProductSchema = new mongoose.Schema({
  productId: { type: mongoose.Schema.Types.ObjectId, ref: 'Product', required: true },
  quantity: { type: Number, required: true, default: 1 },
  receivedQuantity: { type: Number, default: 0 },
});

const donationSchema = new mongoose.Schema({
  donorId: { type: mongoose.Schema.Types.ObjectId, ref: 'User', required: true },
  productId: { type: mongoose.Schema.Types.ObjectId, ref: 'Product', required: true },
  quantity: { type: Number, default: 1 },
  donationDate: { type: Date, default: Date.now }
});

const CharitySchema = new mongoose.Schema({
  name: { type: String, required: true },
  description: { type: String, required: true },
  organizerId: { type: mongoose.Schema.Types.ObjectId, ref: 'User', required: true },
  entity: { type: String, required: true },
  equipmentList: [charityProductSchema],
  donations: [donationSchema],
  dateCreated: { type: Date, default: Date.now },
  dateLimit: { type: Date, required: true },
  status: { 
    type: String, 
    enum: ['active', 'completed', 'expired'],
    default: 'active'
  }
});

module.exports = mongoose.model("Charity", CharitySchema);
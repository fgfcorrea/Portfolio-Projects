const mongoose = require("mongoose");

const CartItemSchema = new mongoose.Schema({
  listingId: { type: mongoose.Schema.Types.ObjectId, ref: 'ProductListing', required: true }, 
  quantity: { type: Number, required: true, default: 1, min: 1 }, 
  price: { type: Number, required: true } 
});

const UserSchema = new mongoose.Schema({
  nif: { type: Number, required: true, unique: true },
  nic: { type: Number, required: true, unique: true },
  nome: { type: String, required: true },
  sexo: {
    type: String,
    enum: ["masculino", "feminino", "outro"],
    required: true,
  },
  telemovel: { type: Number, required: true, unique: true },
  email: { type: String, required: true, unique: true },
  dataNascimento: { type: Date, required: true },
  morada: { type: String, required: true },
  numFuncionario: {type: Number, required: false},
  password: {type: String, required: true},
  cart: [CartItemSchema],
  interested: [
    {
      productId: { type: mongoose.Schema.Types.ObjectId, ref: 'Product' }
    }
  ],
  // Add roles array to support multiple roles per user
  roles: {
    type: [String],
    enum: ["user", "employee", "donor", "organizer", "admin"],
    default: ["user"]
  },
  // Donation history for donors
  donations: [{
    charityId: { type: mongoose.Schema.Types.ObjectId, ref: 'Charity' },
    equipmentIds: [{ type: mongoose.Schema.Types.ObjectId, ref: 'Product' }],
    donationDate: { type: Date, default: Date.now }
  }],
  // Charity events for organizers
  organizedEvents: [{
    type: mongoose.Schema.Types.ObjectId, 
    ref: 'Charity'
  }]
});

module.exports = mongoose.model("User", UserSchema);
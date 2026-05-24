const mongoose = require("mongoose");

const StoreSchema = new mongoose.Schema({
  nipc: { type: Number, required: true, unique: true },
  nome: { type: String, required: true },
  telemovel: { type: Number, required: true },
  email: { type: String, required: true },
  morada: { type: String, required: true },
});

module.exports = mongoose.model("Store", StoreSchema);

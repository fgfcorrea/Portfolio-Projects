/* const mongoose = require("mongoose");

const repairListSchema = new mongoose.Schema({
  nome: { type: String, required: true }, 
  preco: { type: Number, required: true } 
}, { _id: false });

const ProductSchema = new mongoose.Schema({
  ean13: { type: String, required: true, unique: true },
  tipo: { type: String, required: true },
  marca: { type: String, required: true },
  modelo: { type: String, required: true },
  preco: { type: Number, required: false },
  anoLancamento: { type: Number, required: true },
  dataTransacao: {type: Date, required: false},
  fotoProduto: { type: String, required: true },
  repairList: { 
    type: [repairListSchema], 
    default: [] // Garante que, se não for fornecido, é um array vazio por padrão.
                // Isto torna-o implicitamente "required: false" no sentido de que não falha se ausente.
  }


});

module.exports = mongoose.model("Product", ProductSchema); */


const mongoose = require("mongoose");

const repairListSchema = new mongoose.Schema({
  nome: { type: String, required: true }, 
  preco: { type: Number, required: true } 
}, { _id: false });

const ProductSchema = new mongoose.Schema({
  ean13: { type: String, required: true, unique: true },
  // Modified tipo to support hierarchy
  categoria: {
    type: String,
    enum: ['Not Defined', 'Smartphone', 'Tablet', 'Laptop', 'Desktop', 'Smartwatch', 'Other'],
    default: 'Not Defined',
  }, // Main category (e.g. "Smartphones")
  subcategoria: { type: String, required: false }, // Subcategory (e.g. "Android")
  tipo: { type: String, required: true }, // Keep original field for backward compatibility
  marca: { type: String, required: true },
  modelo: { type: String, required: true },
  preco: { type: Number, required: false },
  anoLancamento: { type: Number, required: true },
  dataTransacao: {type: Date, required: false},
  fotoProduto: { type: String, required: true },
  repairList: { 
    type: [repairListSchema], 
    default: []
  }
});

module.exports = mongoose.model("Product", ProductSchema);
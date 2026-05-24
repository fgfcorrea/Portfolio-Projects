const multer = require('multer');
const path = require('path');
const Product = require("../models/Product");
const ProductListing = require("../models/ProductListing"); 
const User = require('../models/User');
const Store = require("../models/Store"); // Assuming you have a Store model
const Repair = require("../models/Repair");
const { Resend } = require('resend'); // Import Resend SDK
// Load environment variables (assuming dotenv is configured in app.js for process.env.RESEND_API_KEY)
const resend = new Resend(process.env.RESEND_API_KEY);

// Update the addProduct function to include storeId

async function addProduct(req, res) { // Keeping original name addProduct as requested
    try {
        const { userId } = req.user;
        const user = await User.findById(userId);
        if (!user) return res.status(404).json({ message: "Usuário não encontrado" });

        const { productId, sellingPrice, condition, isRetailStock = false, seller, notes, storeId } = req.body;

        if (!productId || sellingPrice === undefined || sellingPrice === null || !condition) {
            return res.status(400).json({ message: "ID do produto base, preço de venda e condição são obrigatórios para criar um listing!" });
        }

        if (!storeId) {
            return res.status(400).json({ message: "ID da loja é obrigatório para criar um listing!" });
        }

        const product = await Product.findById(productId);
        if (!product) {
            return res.status(404).json({ message: "Produto base não encontrado!" });
        }

        // Check if store exists
        const store = await Store.findById(storeId);
        if (!store) {
            return res.status(404).json({ message: "Loja não encontrada!" });
        }

        let actualSeller = null;
        const isStoreRetail = isRetailStock === true;

        if (!isStoreRetail) {
             actualSeller = seller || userId;
        }

        const newListing = new ProductListing({
            productId: productId,
            sellingPrice: sellingPrice,
            condition: condition,
            seller: actualSeller,
            status: 'available',
            storeId: storeId, // Add storeId field here
            notes: notes,
            isRetailStock: isStoreRetail,
            dateListed: new Date()
        });

        await newListing.save();

        // --- Start Email Notification Logic ---
        // Find all users who are interested in this base product
        const interestedUsers = await User.find({
            'interested.productId': productId // Find users who have this productId in their interested array
        });

        if (interestedUsers.length > 0) {
            // Fetch full product details for the email content
            const baseProduct = await Product.findById(productId);

            for (const interestedUser of interestedUsers) {
                try {
                    await resend.emails.send({
                        from: 'noreply@notifications.techcycle.me', // IMPORTANT: Replace with your verified domain email (e.g., 'noreply@yourdomain.com')
                        to: interestedUser.email,
                        subject: `Novo Anúncio: ${baseProduct.marca} ${baseProduct.modelo} disponível!`,
                        html: `
                            <p>Olá, <strong>${interestedUser.nome}</strong>!</p>
                            <p>Boas notícias! Um novo anúncio para um produto que você está interessado foi adicionado:</p>
                            <p><strong>Produto:</strong> ${baseProduct.marca} ${baseProduct.modelo}</p>
                            <p><strong>Preço:</strong> €${newListing.sellingPrice.toFixed(2)}</p>
                            <p><strong>Condição:</strong> ${newListing.condition}</p>
                            <p><strong>Loja:</strong> ${store.nome}</p>
                            <p>Não perca esta oportunidade! Visite nossa loja para mais detalhes.</p>
                            <p>Obrigado por usar nossos serviços!</p>
                        `,
                    });
                    console.log(`Email sent to ${interestedUser.email} for new listing of ${baseProduct.modelo}`);
                } catch (emailError) {
                    console.error(`Failed to send email to ${interestedUser.email}:`, emailError);
                    // Log the error but continue to try sending to other users
                }
            }
        }
        // --- End Email Notification Logic ---

        return res.status(201).json({ message: "Novo listing de produto criado com sucesso! Notificações enviadas.", listing: newListing });
    } catch (error) {
        console.error("Erro ao criar listing de produto:", error); // Log the error for debugging
        return res.status(500).json({ message: "Erro ao criar listing de produto!", error: error.message });
    }
}


async function addProductRepair(req, res) {
  try {
    const { email, productId, storeId, productIssue } = req.body;
    const employeeId = req.user.userId; // comes from JWT

    if (!productId || !storeId || !productIssue || !email) {
      return res.status(400).json({ message: "Campos obrigatórios em falta: produto, loja, descrição do problema ou email do cliente!" });
    }

    const employee = await User.findOne({ _id: employeeId, numFuncionario: { $exists: true, $ne: null } });
    if (!employee) {
      return res.status(403).json({ message: "Apenas funcionários podem registrar reparações!" });
    }

    const product = await Product.findById(productId);
    if (!product) {
      return res.status(404).json({ message: "Produto base não encontrado!" });
    }

    const store = await Store.findById(storeId);
    if (!store) {
      return res.status(404).json({ message: "Loja não encontrada!" });
    }

    // Get or fallback to email for customer
    const user = await User.findOne({ email });
    const userId = user ? user._id : email;

    // Generate storeNumber
    const count = await Repair.countDocuments({ storeId });
    const storeNumber = count + 1;

    const newRepair = new Repair({
      storeId,
      storeNumber,
      productId,
      userId,
      productIssue,
      dateDelivered: new Date(),
      employeeId,
      notifiedToCustomer: false,
      notificationDate: null,
    });

    await newRepair.save();

    return res.status(201).json({ message: "Produto registrado para reparo!", repair: newRepair });
  } catch (error) {
    console.error(error);
    return res.status(500).json({ message: "Erro ao registrar produto para reparo!", error: error.message });
  }
}

async function getRepairsByStore(req, res) {
  try {
    const { storeId } = req.query;

    if (!storeId) {
      return res.status(400).json({ message: "storeId query parameter is required" });
    }

    const repairs = await Repair.find({ storeId }).sort({ dateDelivered: -1 }); // newest first

    return res.status(200).json(repairs);
  } catch (error) {
    console.error("Error fetching repairs by store:", error);
    return res.status(500).json({ message: "Failed to fetch repairs", error: error.message });
  }
}

async function getRepairById(req, res) {
  try {
    const { repairId } = req.query;

    if (!repairId) {
      return res.status(400).json({ message: "repairId query parameter is required" });
    }

    const repair = await Repair.findById(repairId);

    if (!repair) {
      return res.status(404).json({ message: "Repair not found" });
    }

    return res.status(200).json(repair);
  } catch (error) {
    console.error("Error fetching repair by ID:", error);
    return res.status(500).json({ message: "Failed to fetch repair", error: error.message });
  }
}

async function updateRepairStatus(req, res) {
  try {
    const { repairId, status } = req.body;

    if (!repairId || !status) {
      return res.status(400).json({ message: 'repairId and status are required' });
    }

    const repair = await Repair.findByIdAndUpdate(repairId, { status }, { new: true });
    if (!repair) return res.status(404).json({ message: 'Repair not found' });

    return res.status(200).json({ message: 'Repair status updated', repair });
  } catch (error) {
    console.error('Error updating repair status:', error);
    return res.status(500).json({ message: 'Internal server error', error: error.message });
  }
}

async function sendRepairStatusEmail(req, res) {
  try {
    const { repairId, totalPartsPrice } = req.body;

    if (!repairId) {
      return res.status(400).json({ message: 'repairId is required' });
    }

    const repair = await Repair.findById(repairId);
    if (!repair) return res.status(404).json({ message: 'Repair not found' });

    // Determine user email (could be email string or ObjectId)
    let userEmail = '';
    if (repair.userId && typeof repair.userId === 'string' && !repair.userId.match(/^[a-fA-F0-9]{24}$/)) {
      userEmail = repair.userId;
    } else if (repair.userId) {
      const user = await User.findById(repair.userId);
      if (user) userEmail = user.email;
    }

    if (!userEmail) {
      return res.status(400).json({ message: 'User email not found, cannot send notification' });
    }

    const product = await Product.findById(repair.productId);

    await resend.emails.send({
      from: 'noreply@notifications.techcycle.me',
      to: userEmail,
      subject: `Status de reparo atualizado: ${repair.status}`,
      html: `
        <p>Olá,</p>
        <p>O status da reparação do seu produto <strong>${product?.marca} ${product?.modelo}</strong> foi atualizado para: <strong>${repair.status}</strong>.</p>
        <p>Descrição do problema: ${repair.productIssue}</p>
        ${typeof totalPartsPrice === 'number' ? `<p>Preço total das peças selecionadas: <strong>€${totalPartsPrice.toFixed(2)}</strong></p>` : ''}
        <p>Obrigado por confiar em nossos serviços!</p>
      `,
    });

    return res.status(200).json({ message: 'Email notification sent successfully' });
  } catch (error) {
    console.error('Error sending repair status email:', error);
    return res.status(500).json({ message: 'Internal server error', error: error.message });
  }
}
async function addProductToCatalogue(req, res) {
  try {
    const { ean13, tipo, marca, modelo, preco, anoLancamento, repairList, categoria, subcategoria } = req.body;

    if (!ean13 || !tipo || !marca || !modelo || !anoLancamento || !req.file) {
      return res.status(400).json({ message: "Todos os campos são obrigatórios!" });
    }

    const existingProduct = await Product.findOne({ ean13 });
    if (existingProduct) {
      return res.status(409).json({ message: "Produto já existe no catálogo!" });
    }

    let parsedRepairList = [];
    try {
      if (repairList) {
        parsedRepairList = JSON.parse(repairList); // <-- Critical fix
      }
    } catch (err) {
      return res.status(400).json({ message: "Formato inválido para repairList" });
    }

    const newProduct = new Product({
      ean13,
      tipo,
      marca,
      modelo,
      preco,
      anoLancamento,
      categoria,
      subcategoria,
      fotoProduto: req.file.filename,
      repairList: parsedRepairList
    });


    console.log('Raw repairList from body:', req.body.repairList);
    await newProduct.save();

    

    return res.status(201).json({ message: "Produto adicionado ao catálogo!", product: newProduct });
  } catch (error) {
    return res.status(500).json({ message: "Erro ao adicionar produto ao catálogo!", error: error.message });
  }
}

async function removeProductToCatalogue(req, res) {
  try {
    const { id } = req.body;

    // Verifica se o ID foi fornecido
    if (!id) {
      return res.status(400).json({ message: "O ID do produto é obrigatório!" });
    }

    // Procurar o product na BD
    const product = await Product.findById(id);
    if (!product) {
      return res.status(404).json({ message: "Produto não encontrado no catálogo!" });
    }

    // Remove o product da BD
    await Product.findByIdAndDelete(id);

    return res.status(200).json({ message: "Produto removido do catálogo com sucesso!" });
  } catch (error) {
    return res.status(500).json({ message: "Erro ao remover produto do catálogo!", error: error.message });
  }
}

// Add to employee-product.js controller

async function updateProductInCatalogue(req, res) {
  try {
    const { productId } = req.body;
    
    if (!productId) {
      return res.status(400).json({ message: "Product ID is required!" });
    }
    
    const product = await Product.findById(productId);
    if (!product) {
      return res.status(404).json({ message: "Product not found!" });
    }
    
    // Update fields if provided
    if (req.body.ean13) product.ean13 = req.body.ean13;
    if (req.body.tipo) product.tipo = req.body.tipo;
    if (req.body.marca) product.marca = req.body.marca;
    if (req.body.modelo) product.modelo = req.body.modelo;
    if (req.body.preco) product.preco = req.body.preco;
    if (req.body.anoLancamento) product.anoLancamento = req.body.anoLancamento;
    
    // Handle image update if a new file was uploaded
    if (req.file) {
      product.fotoProduto = req.file.filename;
    }
    
    await product.save();
    
    return res.status(200).json({ 
      message: "Product successfully updated!", 
      product: product 
    });
  } catch (error) {
    console.error(error);
    return res.status(500).json({ 
      message: "Error updating product!", 
      error: error.message 
    });
  }
}

module.exports = { addProduct, addProductRepair,getRepairsByStore,getRepairById,updateRepairStatus,sendRepairStatusEmail, addProductToCatalogue, removeProductToCatalogue, updateProductInCatalogue};
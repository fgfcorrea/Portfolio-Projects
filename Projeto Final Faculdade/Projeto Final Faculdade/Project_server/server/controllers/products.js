const Product = require("../models/Product");
const ProductListing = require("../models/ProductListing");
const User = require('../models/User');

async function getAllProductsInCatalogue(req, res) {
    try {
        const products = await Product.find({});
        return res.status(200).json(products); // Return 200 OK, products will be an empty array if none found
    } catch (error) {
        console.error(error);
        res.status(500).json({ message: 'Erro ao buscar produtos do catálogo.', error: error.message });
    }
}

async function search(req, res) {
    try {
        const { query } = req.query;

        if (!query) {
            return res.status(400).json({ message: "O termo de busca é obrigatório!" });
        }


        const matchingProducts = await Product.find({
            $or: [
                { tipo: { $regex: query, $options: "i" } },
                { marca: { $regex: query, $options: "i" } },
                { modelo: { $regex: query, $options: "i" } },
            ],
        });
        return res.status(200).json(matchingProducts); 

    } catch (error) {
        console.error(error);
        return res.status(500).json({ message: "Erro ao buscar produtos no catálogo!", error: error.message });
    }
}

async function getProductListingsByProductId(req, res) {
    try {
        const { productId } = req.query; // Expect the base product ID in the query

        if (!productId) {
            return res.status(400).json({ message: "O ID do produto base é obrigatório!" });
        }

        const productExists = await Product.findById(productId);
        if (!productExists) {
             return res.status(404).json({ message: "Produto base não encontrado!" });
        }

        const availableListings = await ProductListing.find({
            productId: productId,
            status: 'available', // Only show available listings
        });

        return res.status(200).json(availableListings);

    } catch (error) {
        console.error(error);
        return res.status(500).json({ message: "Erro ao buscar listings para o produto!", error: error.message });
    }
}


async function advancedSearch(req, res) {
    try {
        const { type, brand, model, minPrice, maxPrice, condition } = req.query;
        const listingQuery = {
            status: 'available',
        };

        if (minPrice !== undefined && minPrice !== null) listingQuery.sellingPrice = { $gte: parseFloat(minPrice) };
        if (maxPrice !== undefined && maxPrice !== null) {
            if (listingQuery.sellingPrice) {
                listingQuery.sellingPrice.$lte = parseFloat(maxPrice);
            } else {
                listingQuery.sellingPrice = { $lte: parseFloat(maxPrice) };
            }
        }
        if (condition) listingQuery.condition = condition;

        const productQuery = {};
        if (type) productQuery.tipo = { $regex: type, $options: "i" };
        if (brand) productQuery.marca = { $regex: brand, $options: "i" };
        if (model) productQuery.modelo = { $regex: model, $options: "i" };

        let productIds = null;
        if (Object.keys(productQuery).length > 0) {
             const matchingProducts = await Product.find(productQuery).select('_id');
             productIds = matchingProducts.map(p => p._id);
             if (productIds.length === 0) {
                 return res.status(404).json({ message: "Nenhum produto base encontrado com os critérios especificados!" });
             }
             listingQuery.productId = { $in: productIds };
        }

        const availableListings = await ProductListing.find(listingQuery)
                                                    .populate('productId');

        if (availableListings.length === 0) {
            return res.status(404).json({ message: "Nenhum listing disponível encontrado com os critérios especificados!" });
        }

        return res.status(200).json(availableListings);
    } catch (error) {
        console.error(error);
        return res.status(500).json({ message: "Erro na busca avançada de produtos!", error: error.message });
    }
}

async function mostRecent(req, res) {
    try {
        const recentListings = await ProductListing.find({
            status: 'available',
        })
        .sort({ dateListed: -1 })
        .limit(10)
        .populate('productId');
        
        res.status(200).json(recentListings);
    } catch (error) {
        console.error(error);
        res.status(500).json({ message: 'Erro ao buscar listings recentes.' });
    }
}

async function interested(req, res) {
    try {
        const { productId } = req.query;
        const {userId} = req.user;

        if (!userId || !productId) {
            return res.status(400).json({ success: false, message: 'Parâmetros inválidos' });
        }

        const user = await User.findById(userId);
        if (!user) {
            return res.status(404).json({ success: false, message: 'Usuário não encontrado' });
        }

        const product = await Product.findById(productId);
        if (!product) {
            return res.status(404).json({ success: false, message: 'Produto não encontrado' });
        }

        const isAlreadyInterested = user.interested.some(item => item.productId.equals(product._id));

        if (!isAlreadyInterested) {
            user.interested.push({ productId: product._id });
            await user.save();
        }

        return res.status(200).json({
            success: true,
            message: 'Produto adicionado à lista de interesse',
            updatedUser: {
                interested: user.interested
            }

        });
    } catch (error) {
        console.error(error);
        return res.status(500).json({ success: false, message: 'Erro no servidor' });
    }
}

async function getProductById(req, res) {
    try {
        const { productId } = req.query;

        if (!productId) {
            return res.status(400).json({ message: "O ID do produto é obrigatório!" });
        }

        const product = await Product.findById(productId);

        if (!product) {
            return res.status(404).json({ message: "Produto não encontrado no catálogo!" });
        }

        return res.status(200).json(product);

    } catch (error) {
        console.error(error);
        return res.status(500).json({ message: "Erro ao buscar produto por ID!", error: error.message });
    }
}



async function buyProduct(req, res) {
    try {
        const { listingId, quantity = 1 } = req.query;
        const {userId} = req.user;

        if (!userId || !listingId) {
            return res.status(400).json({ success: false, message: 'Parâmetros inválidos (listingId é obrigatório)' });
        }

        const user = await User.findById(userId);
        if (!user) {
            return res.status(404).json({ success: false, message: 'Usuário não encontrado' });
        }

        const parsedQuantity = parseInt(quantity, 10);
        if (isNaN(parsedQuantity) || parsedQuantity <= 0) {
            return res.status(400).json({ success: false, message: 'Quantidade inválida' });
        }

        const listingToBuy = await ProductListing.findById(listingId);
        if (!listingToBuy) {
            return res.status(404).json({ success: false, message: 'Produto listing não encontrado!' });
        }

        if (listingToBuy.status !== 'available') {
            return res.status(400).json({ success: false, message: 'Este produto listing específico não está disponível para compra.' });
        }

        if (parsedQuantity !== 1) {
            return res.status(400).json({ success: false, message: 'A quantidade para listings específicos deve ser 1.' });
        }

        const itemPrice = listingToBuy.sellingPrice;

        const cartItem = user.cart.find(item => item.listingId && item.listingId.equals(listingToBuy._id));
        if (cartItem) {
            return res.status(400).json({ success: false, message: 'Este item já está no seu carrinho.' });
        }

        listingToBuy.status = 'pending';
        await listingToBuy.save();

        const itemToAddToCart = {
            listingId: listingToBuy._id,
            quantity: 1,
            price: itemPrice
        };
        user.cart.push(itemToAddToCart);

        await user.save();

        return res.status(200).json({
            success: true,
            message: 'Produto adicionado ao carrinho',
              updatedUser: {
                cart: user.cart,

  }
        });
    } catch (error) {
        console.error(error);
        return res.status(500).json({ success: false, message: 'Erro no servidor' });
    }
}

async function getUserCart(req, res) {
    try {
        // Get userId from auth middleware
        const { userId } = req.user;

        const user = await User.findById(userId).populate({
            path: 'cart.listingId', // Populate listingId from the cart
            model: 'ProductListing', // Specify the model to populate
            populate: {
                path: 'productId', // Populate productId inside listingId
                model: 'Product', // Specify the model to populate
            }
        });

        if (!user) {
            // This check is included as requested, although authMiddleware should ideally prevent this.
            return res.status(404).json({ success: false, message: 'Usuário não encontrado' });
        }

        return res.status(200).json({
            success: true,
            cart: user.cart // Return the populated cart
        });

    } catch (error) {
        console.error('Error in getUserCart:', error);
        return res.status(500).json({
            success: false,
            message: 'Erro ao buscar carrinho do usuário!',
            error: error.message,
        });
    }
}



// Add this function to products.js controller

async function getProductListingsByStores(req, res) {
  try {
    const { storeIds } = req.query; // Expect comma-separated store IDs
    
    if (!storeIds) {
      return res.status(400).json({ message: "storeIds parameter is required" });
    }
    
    const storeIdArray = storeIds.split(',');
    
    const listings = await ProductListing.find({
      storeId: { $in: storeIdArray },
      status: 'available'
    }).populate('productId');
    
    return res.status(200).json(listings);
  } catch (error) {
    console.error("Error fetching listings by stores:", error);
    return res.status(500).json({ message: "Failed to fetch listings by stores", error: error.message });
  }
}

// Don't forget to update the module.exports to include the new function
module.exports = {
  getAllProductsInCatalogue,
  search,
  advancedSearch,
  mostRecent,
  interested,
  buyProduct,
  getProductListingsByProductId,
  getProductById,
  getUserCart,
  getProductListingsByStores // Add this line
};
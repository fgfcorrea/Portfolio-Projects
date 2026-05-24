const User = require('../models/User');
const ProductListing = require('../models/ProductListing');




async function remove(req, res) {
  try {
    const { listingId } = req.query;
    const {userId} = req.user; // Get userId from auth middleware

    if (!userId || !listingId) {
      return res.status(400).json({ success: false, message: 'Parâmetros inválidos (listingId é obrigatório)' });
    }

    const user = await User.findById(userId);
    if (!user) {
        return res.status(404).json({ success: false, message: 'Usuário não encontrado' });
    }

    const itemIndexToRemove = user.cart.findIndex(item => item.listingId && item.listingId.equals(listingId));


    if (itemIndexToRemove === -1) {
      return res.status(404).json({ success: false, message: 'Item não encontrado no carrinho' });
    }

    user.cart.splice(itemIndexToRemove, 1);

    const listing = await ProductListing.findById(listingId);

    if (listing && listing.status === 'pending') {
        listing.status = 'available';
        await listing.save(); // Save the updated listing status
    }


    await user.save(); // Save the updated user cart

    return res.status(200).json({
        success: true,
        message: 'Item removido do carrinho',
        cart: user.cart
    });

  } catch (error) {
    console.error(error);
    return res.status(500).json({ success: false, message: 'Erro no servidor' });
  }
}


async function confirm(req, res) {}


module.exports = { remove, confirm };
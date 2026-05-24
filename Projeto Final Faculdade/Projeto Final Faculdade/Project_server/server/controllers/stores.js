const Store = require('../models/Store');


async function addStore(req, res) {
    try {
        // Dados da loja 
        const { nipc, nome, telemovel, email, morada } = req.body;
    
        // Verificar se todos os campos obrigatórios foram fornecidos
        if (!nipc || !nome || !telemovel || !email || !morada) {
          return res.status(400).json({ message: "Todos os campos são obrigatórios!" });
        }
    
        // Verificar se já existe uma loja com o mesmo NIPC
        const existingStore = await Store.findOne({ nipc });
        if (existingStore) {
          return res.status(409).json({ message: "Já existe uma loja com esse NIPC!" });
        }
    
        // Criar uma nova loja
        const newStore = new Store({
          nipc,
          nome,
          telemovel,
          email,
          morada,
        });
    
        // Save Store BD
        await newStore.save();
    
        return res.status(201).json({ message: "Loja adicionada com sucesso!", store: newStore });
      } catch (error) {
        return res.status(500).json({ message: "Erro ao adicionar loja!", error: error.message });
      }
}

async function deleteStore(req, res) {
    try {
        const { nipc } = req.body;
    
        // Verificar se o NIPC foi fornecido
        if (!nipc) {
          return res.status(400).json({ message: "O NIPC da loja é obrigatório!" });
        }
    
        // Procurar a loja na BD
        const store = await Store.findOne({ nipc });
        if (!store) {
          return res.status(404).json({ message: "Loja não encontrada!" });
        }
    
        // Remover a loja da BD
        await Store.deleteOne({ nipc });
    
        return res.status(200).json({ message: "Loja removida com sucesso!" });
      } catch (error) {
        return res.status(500).json({ message: "Erro ao remover loja!", error: error.message });
      }
}
async function editStore(req, res) {
  try {
    const { nipc, nome, telemovel, email, morada } = req.body;

    // Verificar se o NIPC foi fornecido
    if (!nipc) {
      return res.status(400).json({ message: "O NIPC da loja é obrigatório para a edição!" });
    }

    // Verificar se a loja existe
    const store = await Store.findOne({ nipc });
    if (!store) {
      return res.status(404).json({ message: "Loja não encontrada!" });
    }

    // Atualizar apenas os campos fornecidos
    if (nome !== undefined) store.nome = nome;
    if (telemovel !== undefined) store.telemovel = telemovel;
    if (email !== undefined) store.email = email;
    if (morada !== undefined) store.morada = morada;

    await store.save();

    return res.status(200).json({ message: "Loja atualizada com sucesso!", store });
  } catch (error) {
    return res.status(500).json({ message: "Erro ao atualizar loja!", error: error.message });
  }
}
async function getAllStores(req, res) {
  try {
    const stores = await Store.find();
    return res.status(200).json({ stores }); // always return an array
  } catch (error) {
    return res.status(500).json({ message: "Erro ao buscar lojas!", error: error.message });
  }
}

module.exports = { addStore, deleteStore, getAllStores,editStore };
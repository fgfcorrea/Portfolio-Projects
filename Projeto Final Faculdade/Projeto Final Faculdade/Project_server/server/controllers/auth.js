const bcrypt = require("bcrypt");
const jwt = require("jsonwebtoken");
const User = require("../models/User"); 
// Remove this circular import
// const { login, deleteUser, logout, register, getProfile, getUserByEmail, updateProfile } = require("../controllers/auth");

const SECRET_KEY = process.env.JWT_SECRET || "jwtKey"


async function register(req, res) {
  try {
    const { 
      name, 
      email,
      password,
      nif,
      nic,
      sexo,
      telemovel,
      dataNascimento,
      morada 
    } = req.body;

    // Validate required fields
    if (!name || !email || !password || !nif || !nic || !sexo || !telemovel || !dataNascimento || !morada) {
      return res.status(400).json({ message: "Todos os campos são obrigatórios" });
    }

    const existingUser = await User.findOne({ email });
    if (existingUser) {
      return res.status(400).json({ message: "E-mail já cadastrado" });
    }

    const existingUserByTelemovel = await User.findOne({ telemovel });
    if (existingUserByTelemovel) {
    return res.status(400).json({ message: "Número de telemóvel já cadastrado" });
    }

    const existingUserByNif = await User.findOne({ nif });
    if (existingUserByNif) {
      return res.status(400).json({ message: "NIF já cadastrado" }); 
    }

    const existingUserByNic = await User.findOne({ nic });
    if (existingUserByNic) {
      return res.status(400).json({ message: "NIC já cadastrado" });
    }

    const hashedPassword = await bcrypt.hash(password, 10);

    const newUser = new User({
      nome: name, // Map 'name' to 'nome'
      email,
      password: hashedPassword,
      nif,
      nic,
      sexo,
      telemovel,
      dataNascimento,
      morada
    });

    await newUser.save();
    res.status(201).json({ message: "Usuário registrado com sucesso!" });
  } catch (error) {
    console.error(error);
    res.status(500).json({ message: "Erro no servidor", error });
  }
}


async function login(req, res) {
  try {
    const { email, password } = req.body;
    
    console.log("Received password:", password); // Debugging

    if (!email || !password) {
      return res.status(400).json({ message: "Email e senha são obrigatórios" });
    }

    const user = await User.findOne({ email });
    if (!user) return res.status(404).json({ message: "Usuário não encontrado" });

    console.log("Stored hashed password:", user.password); // Debugging

    const isPasswordValid = await bcrypt.compare(password, user.password);
    if (!isPasswordValid) return res.status(401).json({ message: "Credenciais inválidas" });

    const token = jwt.sign({ userId: user._id }, SECRET_KEY, { expiresIn: "7d" });

     const userObj = user.toObject();
    delete userObj.password;


    res.status(200).json({ message: "Login bem-sucedido", token, user: userObj });
  } catch (error) {
    console.error("Login error:", error);
    res.status(500).json({ message: "Erro no servidor", error: error.message });
  }
}


function logout(req, res) {
  res.status(200).json({ message: "Logout bem-sucedido" });
}

// Deletar usuário
async function deleteUser(req, res) {
  try {
    const { userId } = req.user;  // Get userId from the authentication middleware

    // Verify user exists
    const user = await User.findById(userId);
    if (!user) return res.status(404).json({ message: "Usuário não encontrado" });

    // Delete user
    await User.findByIdAndDelete(userId);

    res.status(200).json({ message: "Usuário deletado com sucesso!" });
  } catch (error) {
    console.error(error);
    res.status(500).json({ message: "Erro no servidor", error: error.message });
  }
}

async function getProfile(req, res) {
  try {
    const { userId } = req.user;

    // Find user and exclude password from returned data
    const user = await User.findById(userId).select('-password');
    
    if (!user) {
      return res.status(404).json({ message: "Usuário não encontrado" });
    }

    res.status(200).json(user);
  } catch (error) {
    console.error(error);
    res.status(500).json({ message: "Erro no servidor", error: error.message });
  }
}

async function getUserByEmail(req, res) {
    try {
        const { email } = req.query; // Expect email as a query parameter

        if (!email) {
            return res.status(400).json({ message: 'Email é obrigatório' });
        }

        // Find the user by email
        const user = await User.findOne({ email }).select('_id'); // Select only the ID

        if (!user) {
            return res.status(404).json({ message: 'Usuário não encontrado com este email' });
        }

        // Return the user's ID
        res.json({ success: true, userId: user._id });

    } catch (error) {
        console.error(error);
        res.status(500).json({ success: false, message: error.message });
    }
}
async function getProfileById(req, res) {
  try {
    const { userId } = req.query;
    if (!userId) return res.status(400).json({ message: "userId query param is required" });

    const user = await User.findById(userId).select('-password');
    if (!user) return res.status(404).json({ message: "Usuário não encontrado" });

    return res.status(200).json(user);
  } catch (error) {
    console.error(error);
    return res.status(500).json({ message: "Erro ao buscar perfil do usuário", error: error.message });
  }
}

// Add this function to the existing controller

async function updateProfile(req, res) {
  try {
    const { userId } = req.user;
    const { nome, email, telemovel, morada } = req.body;

    // Validate required fields
    if (!nome || !email || !telemovel || !morada) {
      return res.status(400).json({ message: "Todos os campos são obrigatórios" });
    }

    // Check if email already exists (if changed)
    const existingUser = await User.findOne({ email, _id: { $ne: userId } });
    if (existingUser) {
      return res.status(400).json({ message: "Este e-mail já está em uso por outro usuário" });
    }

    // Find and update the user
    const updatedUser = await User.findByIdAndUpdate(
      userId,
      { nome, email, telemovel, morada },
      { new: true, runValidators: true }
    ).select('-password');

    if (!updatedUser) {
      return res.status(404).json({ message: "Usuário não encontrado" });
    }

    res.status(200).json({ 
      message: "Perfil atualizado com sucesso", 
      user: updatedUser 
    });

  } catch (error) {
    console.error(error);
    res.status(500).json({ message: "Erro no servidor", error: error.message });
  }
}

// Don't forget to update the module.exports
module.exports = { 
  register, 
  login, 
  logout, 
  deleteUser, 
  getProfile, 
  getUserByEmail,
  getProfileById,
  updateProfile
};
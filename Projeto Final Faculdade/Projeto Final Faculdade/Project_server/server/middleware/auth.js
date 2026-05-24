const jwt = require("jsonwebtoken");
const User = require("../models/User");

const SECRET_KEY = process.env.JWT_SECRET || "jwtKey"

function authMiddleware(req, res, next) {
  const token = req.header("Authorization");

  if (!token) {
    return res.status(401).json({ message: "Acesso negado. Token não fornecido." });
  }

  try {
    const decoded = jwt.verify(token.replace("Bearer ", ""), SECRET_KEY); // Remove "Bearer " se estiver presente
    req.user = decoded; // Armazena os dados do usuário no request
    next();
  } catch (error) {
    res.status(403).json({ message: "Token inválido ou expirado" });
  }
}


async function workerMiddleware(req, res, next) {
  const { userId } = req.user; 
  try {
   
    const user = await User.findById(userId);
    
    if (!user) {
      return res.status(404).json({ message: "Usuário não encontrado" });
    }

    
    if (user.numFuncionario) {
      return next(); 
    }

    return res.status(403).json({ message: "Usuário não tem permissão" }); // Se não tiver permissão, retorne erro
  } catch (error) {
    return res.status(500).json({ message: "Erro ao buscar usuário", error: error.message });
  }
}

module.exports = {authMiddleware, workerMiddleware};

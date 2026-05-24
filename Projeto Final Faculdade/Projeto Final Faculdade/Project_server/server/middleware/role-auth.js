const User = require("../models/User");

// Base middleware for checking if user has any of the specified roles
function roleMiddleware(allowedRoles) {
  return async (req, res, next) => {
    try {
      const { userId } = req.user;
      
      const user = await User.findById(userId);
      
      if (!user) {
        return res.status(404).json({ message: "Usuário não encontrado" });
      }
      
      // Check if user has employee role via numFuncionario (legacy method)
      if (user.numFuncionario && allowedRoles.includes('employee')) {
        return next();
      }
      
      // Check if user has any of the allowed roles
      const hasRole = user.roles.some(role => allowedRoles.includes(role));
      
      if (hasRole) {
        return next();
      }
      
      return res.status(403).json({ message: "Usuário não tem permissão para esta ação" });
    } catch (error) {
      console.error('Role middleware error:', error);
      return res.status(500).json({ message: "Erro ao verificar permissões", error: error.message });
    }
  };
}

// Specific middleware for each role for more readable route definitions
const employeeMiddleware = roleMiddleware(['employee', 'admin']);
const donorMiddleware = roleMiddleware(['donor', 'admin']);
const organizerMiddleware = roleMiddleware(['organizer', 'admin']);
const adminMiddleware = roleMiddleware(['admin']);

// Multi-role middleware
const donorOrOrganizerMiddleware = roleMiddleware(['donor', 'organizer', 'admin']);

module.exports = {
  roleMiddleware,
  employeeMiddleware,
  donorMiddleware,
  organizerMiddleware,
  adminMiddleware,
  donorOrOrganizerMiddleware
};
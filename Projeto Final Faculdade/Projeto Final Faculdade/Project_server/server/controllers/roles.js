const User = require('../models/User');

// Add a role to a user
async function addUserRole(req, res) {
  try {
    const { userId, role } = req.body;
    
    if (!userId || !role) {
      return res.status(400).json({ message: "User ID and role are required" });
    }
    
    // Validate role is one of the allowed roles
    const allowedRoles = ["user", "employee", "donor", "organizer", "admin"];
    if (!allowedRoles.includes(role)) {
      return res.status(400).json({ message: `Role must be one of: ${allowedRoles.join(', ')}` });
    }
    
    const user = await User.findById(userId);
    if (!user) {
      return res.status(404).json({ message: "User not found" });
    }
    
    // Check if user already has this role
    if (user.roles.includes(role)) {
      return res.status(409).json({ message: `User already has role: ${role}` });
    }
    
    // Add the role to the user
    user.roles.push(role);
    await user.save();
    
    // Special handling for employee role (legacy compatibility)
    if (role === 'employee' && !user.numFuncionario) {
      // Generate a random employee number if one isn't already set
      const employeeNumber = Math.floor(10000 + Math.random() * 90000);
      user.numFuncionario = employeeNumber;
      await user.save();
    }
    
    return res.status(200).json({ 
      message: `Role ${role} added to user successfully`,
      user: {
        _id: user._id,
        nome: user.nome,
        email: user.email,
        roles: user.roles,
        numFuncionario: user.numFuncionario
      }
    });
    
  } catch (error) {
    console.error('Add user role error:', error);
    return res.status(500).json({ message: "Error adding role to user", error: error.message });
  }
}

// Remove a role from a user
async function removeUserRole(req, res) {
  try {
    const { userId, role } = req.body;
    
    if (!userId || !role) {
      return res.status(400).json({ message: "User ID and role are required" });
    }
    
    const user = await User.findById(userId);
    if (!user) {
      return res.status(404).json({ message: "User not found" });
    }
    
    // Check if user has this role
    if (!user.roles.includes(role)) {
      return res.status(400).json({ message: `User does not have role: ${role}` });
    }
    
    // Don't allow removing the last role
    if (user.roles.length === 1 && user.roles[0] === role) {
      return res.status(400).json({ message: "Cannot remove the only role from user" });
    }
    
    // Remove the role
    user.roles = user.roles.filter(r => r !== role);
    await user.save();
    
    // Special handling for employee role (legacy compatibility)
    if (role === 'employee' && user.numFuncionario && !user.roles.includes('employee')) {
      user.numFuncionario = null;
      await user.save();
    }
    
    return res.status(200).json({ 
      message: `Role ${role} removed from user successfully`,
      user: {
        _id: user._id,
        nome: user.nome,
        email: user.email,
        roles: user.roles,
        numFuncionario: user.numFuncionario
      }
    });
    
  } catch (error) {
    console.error('Remove user role error:', error);
    return res.status(500).json({ message: "Error removing role from user", error: error.message });
  }
}

// Get all users with specific role
async function getUsersByRole(req, res) {
  try {
    const { role } = req.query;
    
    if (!role) {
      return res.status(400).json({ message: "Role query parameter is required" });
    }
    
    let query = {};
    
    // Special handling for employee role (legacy compatibility)
    if (role === 'employee') {
      query = { 
        $or: [
          { roles: role },
          { numFuncionario: { $exists: true, $ne: null } }
        ]
      };
    } else {
      query = { roles: role };
    }
    
    const users = await User.find(query).select('_id nome email roles numFuncionario');
    
    return res.status(200).json({ users });
    
  } catch (error) {
    console.error('Get users by role error:', error);
    return res.status(500).json({ message: "Error fetching users by role", error: error.message });
  }
}

module.exports = {
  addUserRole,
  removeUserRole,
  getUsersByRole
};
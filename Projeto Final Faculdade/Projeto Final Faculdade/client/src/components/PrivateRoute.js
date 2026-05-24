import React from 'react';
import { Navigate } from 'react-router-dom';

const PrivateRoute = ({ children, roles = [] }) => {
  const userString = localStorage.getItem('user');
  const user = userString ? JSON.parse(userString) : null;
  const token = localStorage.getItem('token');
  
  if (!token || !user) {
    // Not logged in, redirect to login
    return <Navigate to="/login" />;
  }
  
  // Check if specific roles are required
  if (roles.length > 0) {
    // For admin check
    if (roles.includes('admin') && user.isAdmin) {
      return children;
    }
    
    // For employee check
    if (roles.includes('employee') && user.numFuncionario) {
      return children;
    }
    
    // For other role checks (if you implement them)
    // Add additional role checks here
    
    // If user doesn't have required role, redirect to home
    return <Navigate to="/" />;
  }
  
  // No specific roles required, just authentication
  return children;
};

export default PrivateRoute;
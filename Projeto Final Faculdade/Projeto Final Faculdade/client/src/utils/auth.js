import axios from 'axios';

// Get the JWT token from localStorage
export const getToken = () => {
  return localStorage.getItem('token');
};

// Set the JWT token in localStorage
export const setToken = (token) => {
  localStorage.setItem('token', token);
};

// Remove the JWT token from localStorage
export const removeToken = () => {
  localStorage.removeItem('token');
};

// Check if user is authenticated
export const isAuthenticated = () => {
  const token = getToken();
  return !!token;
};

// Get user information from the server
export const getUserInfo = async () => {
  try {
    const token = getToken();
    
    if (!token) {
      console.log('No token found, returning default user role');
      return { role: 'user' };
    }
    
    // Use your actual API endpoint URL - adjust this to match your server
    const response = await axios.get('http://localhost:4000/api/users/me', {
      headers: {
        Authorization: `Bearer ${token}`
      }
    });
    
    console.log('User data from server:', response.data);
    
    // Check if the user has a numFuncionario (worker)
    if (response.data.user && response.data.user.numFuncionario) {
      console.log('User has numFuncionario, assigning worker role');
      return { ...response.data.user, role: 'worker' };
    }
    
    // Check if the user has specific roles
    if (response.data.user && response.data.user.roles && response.data.user.roles.includes('admin')) {
      console.log('User has admin role');
      return { ...response.data.user, role: 'admin' };
    }
    
    console.log('User has default user role');
    return { ...response.data.user, role: 'user' };
  } catch (error) {
    console.error('Error fetching user info:', error);
    // For debugging - show the actual error in console
    if (error.response) {
      console.error('Server responded with:', error.response.status, error.response.data);
    }
    return { role: 'user' }; // Default role if there's an error
  }
};

// Simpler alternative if API isn't ready yet
export const getUserRole = () => {
  // For testing - you can manually set the role here
  const roleFromStorage = localStorage.getItem('userRole');
  return roleFromStorage || 'user';
};

// Log out the user
export const logout = () => {
  removeToken();
  localStorage.removeItem('userRole');
};
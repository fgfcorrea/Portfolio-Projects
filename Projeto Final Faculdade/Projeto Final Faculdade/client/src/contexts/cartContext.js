import React, { createContext, useContext, useEffect, useState } from 'react';
import axios from 'axios';

const CartContext = createContext();
export const useCart = () => useContext(CartContext);

export const CartProvider = ({ children }) => {
  const [cart, setCart] = useState([]);

  const fetchCart = async () => {
    try {
      const token = localStorage.getItem('token');
      if (!token) return;

      const res = await axios.get('http://localhost:4000/api/getUserCart', {
        headers: { Authorization: `Bearer ${token}` },
      });
      setCart(res.data.cart || []);
    } catch (err) {
      console.error('Erro ao buscar carrinho:', err);
    }
  };

  useEffect(() => {
    fetchCart(); // Fetch cart on load
  }, []);

  return (
    <CartContext.Provider value={{ cart, refreshCart: fetchCart }}>
      {children}
    </CartContext.Provider>
  );
};
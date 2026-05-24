import React, { createContext, useState, useContext } from 'react';
import axios from 'axios';

const PaymentContext = createContext();

export const PaymentProvider = ({ children }) => {
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState(null);

  const createOrder = async (cartItems, totalAmount, shippingDetails) => {
    setLoading(true);
    setError(null);
    try {
      // Get user info from localStorage
      const userString = localStorage.getItem('user');
      const user = userString ? JSON.parse(userString) : null;
      
      if (!user || !user._id) {
        throw new Error('User not logged in');
      }
      
      // Format products data correctly for the API
      const products = cartItems.map(item => {
        return {
          listingId: item.listingId._id,
          productId: item.listingId.productId._id,
          price: parseFloat(item.listingId.sellingPrice),
          quantity: item.quantity || 1
        };
      });
      
      const token = localStorage.getItem('token');
      const response = await axios.post(
        'http://localhost:4000/api/payment/create-paypal-order',
        {
          products,
          total: totalAmount,
          shipping: shippingDetails,
          userId: user._id,
          storeId: cartItems[0]?.listingId?.storeId || null
        },
        {
          headers: { 
            'Authorization': `Bearer ${token}`,
            'Content-Type': 'application/json'
          }
        }
      );
      
      setLoading(false);
      return response.data;
    } catch (error) {
      console.error('Error creating PayPal order:', error);
      setError(error.message || 'Order creation failed');
      setLoading(false);
      throw error;
    }
  };

// In the createManualOrder function, add better error handling:
const createManualOrder = async (cartItems, totalAmount, shippingDetails, paymentMethod) => {
  setLoading(true);
  setError(null);
  
  try {
    // Get user info from localStorage
    const userString = localStorage.getItem('user');
    const user = userString ? JSON.parse(userString) : null;
    
    if (!user || !user._id) {
      throw new Error('User not logged in');
    }
    
    // Format products data correctly for the API
    const products = cartItems.map(item => {
      return {
        listingId: item.listingId._id,
        productId: item.listingId.productId._id,
        price: parseFloat(item.listingId.sellingPrice),
        quantity: item.quantity || 1
      };
    });
    
    console.log("Sending manual order data:", {
      products,
      total: totalAmount,
      shipping: shippingDetails,
      userId: user._id,
      paymentMethod,
      storeId: cartItems[0]?.listingId?.storeId || null
    });
    
    const token = localStorage.getItem('token');
    const response = await axios.post(
      'http://localhost:4000/api/payment/manual-payment',
      {
        products,
        total: totalAmount,
        shipping: shippingDetails,
        userId: user._id,
        paymentMethod,
        storeId: cartItems[0]?.listingId?.storeId || null
      },
      {
        headers: { 
          'Authorization': `Bearer ${token}`,
          'Content-Type': 'application/json'
        }
      }
    );
    
    setLoading(false);
    return response.data;
  } catch (error) {
    console.error('Error creating manual order:', error);
    let errorMessage = 'Order processing failed';
    
    if (error.response) {
      // The server responded with an error
      errorMessage = error.response.data?.message || errorMessage;
    } else if (error.request) {
      // The request was made but no response was received
      errorMessage = 'Server did not respond. Please try again.';
    }
    
    setError(errorMessage);
    setLoading(false);
    throw error;
  }
};

  return (
    <PaymentContext.Provider value={{ createOrder, createManualOrder, loading, error }}>
      {children}
    </PaymentContext.Provider>
  );
};

export const usePayment = () => useContext(PaymentContext);
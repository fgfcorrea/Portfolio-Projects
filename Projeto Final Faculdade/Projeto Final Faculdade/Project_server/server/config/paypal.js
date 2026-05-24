const axios = require('axios');

// PayPal API URLs
const PAYPAL_API = {
  sandbox: 'https://api-m.sandbox.paypal.com',
  production: 'https://api-m.paypal.com'
};

// Select the appropriate URL based on environment
const baseURL = process.env.NODE_ENV === 'production' 
  ? PAYPAL_API.production 
  : PAYPAL_API.sandbox;

// Function to get access token
const getAccessToken = async () => {
  try {
    const clientId = process.env.PAYPAL_CLIENT_ID;
    const clientSecret = process.env.PAYPAL_CLIENT_SECRET;
    
    const auth = Buffer.from(`${clientId}:${clientSecret}`).toString('base64');
    
    const response = await axios({
      method: 'post',
      url: `${baseURL}/v1/oauth2/token`,
      headers: {
        'Content-Type': 'application/x-www-form-urlencoded',
        'Authorization': `Basic ${auth}`
      },
      data: 'grant_type=client_credentials'
    });
    
    return response.data.access_token;
  } catch (error) {
    console.error('Error getting PayPal access token:', error);
    throw new Error('Failed to authenticate with PayPal');
  }
};

// Create PayPal order
const createOrder = async (orderData) => {
  try {
    const accessToken = await getAccessToken();
    
    const response = await axios({
      method: 'post',
      url: `${baseURL}/v2/checkout/orders`,
      headers: {
        'Content-Type': 'application/json',
        'Authorization': `Bearer ${accessToken}`
      },
      data: orderData
    });
    
    return response.data;
  } catch (error) {
    console.error('Error creating PayPal order:', error.response?.data || error.message);
    throw new Error('Failed to create PayPal order');
  }
};

// Capture payment for an order
const capturePayment = async (orderId) => {
  try {
    const accessToken = await getAccessToken();
    
    const response = await axios({
      method: 'post',
      url: `${baseURL}/v2/checkout/orders/${orderId}/capture`,
      headers: {
        'Content-Type': 'application/json',
        'Authorization': `Bearer ${accessToken}`
      }
    });
    
    return response.data;
  } catch (error) {
    console.error('Error capturing PayPal payment:', error.response?.data || error.message);
    throw new Error('Failed to capture PayPal payment');
  }
};

module.exports = {
  createOrder,
  capturePayment
};
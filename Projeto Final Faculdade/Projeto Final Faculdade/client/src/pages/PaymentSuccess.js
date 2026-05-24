import React, { useEffect, useState } from 'react';
import { useLocation, useNavigate, Link } from 'react-router-dom';
import axios from 'axios';

const PaymentSuccess = () => {
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const [invoiceId, setInvoiceId] = useState(null);
  const [isManualPayment, setIsManualPayment] = useState(false);
  const location = useLocation();
  const navigate = useNavigate();

  useEffect(() => {
    const finalizePayment = async () => {
      try {
        // Check if this is a manual payment
        const params = new URLSearchParams(location.search);
        const isManual = params.get('manual') === 'true';
        
        if (isManual) {
          // For manual payments, we already have the invoice ID
          setIsManualPayment(true);
          const manualInvoiceId = params.get('invoiceId');
          if (manualInvoiceId) {
            setInvoiceId(manualInvoiceId);
            setLoading(false);
            return;
          } else {
            throw new Error('Invoice ID missing from manual payment');
          }
        }
        
        // Handle PayPal payment
        const orderId = params.get('token');
        
        if (!orderId) {
          setError('Invalid payment session');
          setLoading(false);
          return;
        }

        // Send request to capture the payment
        const token = localStorage.getItem('token');
        const response = await axios.post(
          'http://localhost:4000/api/payment/capture-paypal-payment',
          { orderId },
          { headers: { Authorization: `Bearer ${token}` } }
        );

        if (response.data.success) {
          setInvoiceId(response.data.invoiceId);
        } else {
          setError('Failed to complete payment');
        }
      } catch (err) {
        console.error('Payment processing failed:', err);
        setError('An error occurred while completing your payment');
      } finally {
        setLoading(false);
      }
    };

    finalizePayment();
  }, [location]);

  if (loading) {
    return (
      <div className="container mt-5 text-center">
        <div className="spinner-border text-primary" role="status">
          <span className="visually-hidden">Loading...</span>
        </div>
        <p className="mt-3">Processing your payment...</p>
      </div>
    );
  }

  if (error) {
    return (
      <div className="container mt-5">
        <div className="alert alert-danger">
          <h4>Payment Error</h4>
          <p>{error}</p>
          <Link to="/checkout" className="btn btn-primary">Return to Checkout</Link>
        </div>
      </div>
    );
  }

  return (
    <div className="container mt-5">
      <div className="card border-success">
        <div className="card-header bg-success text-white">
          <h3>Payment {isManualPayment ? 'Confirmed' : 'Successful'}</h3>
        </div>
        <div className="card-body">
          <div className="text-center mb-4">
            <i className="bi bi-check-circle-fill text-success" style={{ fontSize: '4rem' }}></i>
          </div>
          
          <h4>Thank you for your order!</h4>
          
          {isManualPayment ? (
            <p>Your order has been confirmed. You selected <strong>Pay on Delivery</strong> as your payment method.</p>
          ) : (
            <p>Your payment has been processed successfully via PayPal.</p>
          )}
          
          {invoiceId && (
            <p>
              Invoice ID: <strong>{invoiceId}</strong>
            </p>
          )}
          
          <p>You will receive a confirmation email shortly with your order details.</p>
          
          <div className="mt-4">
            <Link to="/" className="btn btn-primary me-3">Continue Shopping</Link>
            <Link to="/my-orders" className="btn btn-outline-secondary">View My Orders</Link>
          </div>
        </div>
      </div>
    </div>
  );
};

export default PaymentSuccess;
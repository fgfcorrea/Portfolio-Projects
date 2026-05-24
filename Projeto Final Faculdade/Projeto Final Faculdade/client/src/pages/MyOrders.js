import React, { useState, useEffect } from 'react';
import { Link } from 'react-router-dom';
import axios from 'axios';

const MyOrders = () => {
  const [invoices, setInvoices] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');

  useEffect(() => {
    const fetchInvoices = async () => {
      try {
        const token = localStorage.getItem('token');
        
        if (!token) {
          setError('Authentication required. Please log in.');
          setLoading(false);
          return;
        }
        
        const response = await axios.get('http://localhost:4000/api/invoices/user', {
          headers: { Authorization: `Bearer ${token}` }
        });

        console.log('API response:', response.data);
        
        if (response.data.success) {
          setInvoices(response.data.invoices || []);
        } else {
          setError('Failed to load orders: ' + (response.data.message || 'Unknown error'));
        }
      } catch (err) {
        console.error('Error fetching orders:', err);
        setError('An error occurred while loading your orders: ' + 
                (err.response?.data?.message || err.message || 'Server error'));
      } finally {
        setLoading(false);
      }
    };

    fetchInvoices();
  }, []);

  if (loading) {
    return (
      <div className="container mt-5 text-center">
        <div className="spinner-border text-primary" role="status"></div>
        <p className="mt-3">Loading your orders...</p>
      </div>
    );
  }

  if (error) {
    return (
      <div className="container mt-5">
        <div className="alert alert-danger">
          <h4>Error</h4>
          <p>{error}</p>
          <Link to="/" className="btn btn-primary">Return to Home</Link>
        </div>
      </div>
    );
  }

  return (
    <div className="container mt-5">
      <h2 className="mb-4">My Orders</h2>
      
      {invoices.length === 0 ? (
        <div className="alert alert-info">
          You haven't placed any orders yet. <Link to="/">Start shopping</Link>
        </div>
      ) : (
        <div className="row">
          {invoices.map(invoice => (
            <div className="col-md-6 mb-4" key={invoice._id}>
              <div className="card shadow-sm">
                <div className="card-header d-flex justify-content-between align-items-center">
                  <h5 className="mb-0">Invoice #{invoice.invoiceNumber}</h5>
                  <span className={`badge ${invoice.status === 'paid' ? 'bg-success' : 
                                            invoice.status === 'pending' ? 'bg-warning' : 
                                            'bg-secondary'}`}>
                    {invoice.status.charAt(0).toUpperCase() + invoice.status.slice(1)}
                  </span>
                </div>
                <div className="card-body">
                  <p><strong>Date:</strong> {new Date(invoice.createdAt).toLocaleDateString()}</p>
                  <p><strong>Store:</strong> {invoice.storeId?.nome || 'Online Store'}</p>
                  <p><strong>Total:</strong> €{invoice.totalAmount.toFixed(2)}</p>
                  <p><strong>Payment Method:</strong> {invoice.paymentMethod || 'PayPal'}</p>
                  <p><strong>Items:</strong> {invoice.items.length}</p>
                </div>
                <div className="card-footer">
                  <Link to={`/invoice/${invoice._id}`} className="btn btn-primary">View Details</Link>
                </div>
              </div>
            </div>
          ))}
        </div>
      )}
    </div>
  );
};

export default MyOrders;
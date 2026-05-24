import React, { useState, useEffect } from 'react';
import { useParams, Link } from 'react-router-dom';
import axios from 'axios';

const InvoicePage = () => {
  const { invoiceId } = useParams();
  const [invoice, setInvoice] = useState(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');

  useEffect(() => {
    const fetchInvoice = async () => {
      try {
        const token = localStorage.getItem('token');
        const response = await axios.get(`http://localhost:4000/api/invoices/${invoiceId}`, {
          headers: { Authorization: `Bearer ${token}` }
        });

        if (response.data.success) {
          setInvoice(response.data.invoice);
        } else {
          setError('Failed to load invoice');
        }
      } catch (err) {
        console.error('Error fetching invoice:', err);
        setError('An error occurred while loading the invoice');
      } finally {
        setLoading(false);
      }
    };

    fetchInvoice();
  }, [invoiceId]);

  if (loading) {
    return <div className="container mt-5"><div className="spinner-border text-primary" role="status"></div></div>;
  }

  if (error) {
    return <div className="container mt-5 alert alert-danger">{error}</div>;
  }

  if (!invoice) {
    return <div className="container mt-5 alert alert-warning">Invoice not found</div>;
  }

  return (
    <div className="container mt-5">
      <div className="card shadow">
        <div className="card-header bg-primary text-white d-flex justify-content-between">
          <h3>Invoice #{invoice.invoiceNumber}</h3>
          <button className="btn btn-sm btn-light" onClick={() => window.print()}>Print Invoice</button>
        </div>
        <div className="card-body">
          <div className="row mb-4">
            <div className="col-md-6">
              <h5>Date:</h5>
              <p>{new Date(invoice.createdAt).toLocaleDateString()}</p>
            </div>
            <div className="col-md-6">
              <h5>Status:</h5>
              <p><span className="badge bg-success">{invoice.status}</span></p>
            </div>
          </div>

          <h5>Items:</h5>
          <table className="table table-striped">
            <thead>
              <tr>
                <th>Product</th>
                <th>Quantity</th>
                <th>Price</th>
                <th>Total</th>
              </tr>
            </thead>
            <tbody>
              {invoice.items.map((item, index) => (
                <tr key={index}>
                  <td>{item.productId?.name || 'Product'}</td>
                  <td>{item.quantity}</td>
                  <td>€{item.price.toFixed(2)}</td>
                  <td>€{(item.price * item.quantity).toFixed(2)}</td>
                </tr>
              ))}
            </tbody>
          </table>

          <div className="row mt-4">
            <div className="col-md-6 offset-md-6">
              <table className="table table-sm">
                <tbody>
                  <tr>
                    <td>Subtotal:</td>
                    <td>€{invoice.subtotal.toFixed(2)}</td>
                  </tr>
                  <tr>
                    <td>Shipping:</td>
                    <td>€{invoice.shippingCost.toFixed(2)}</td>
                  </tr>
                  <tr className="fw-bold">
                    <td>Total:</td>
                    <td>€{invoice.totalAmount.toFixed(2)}</td>
                  </tr>
                </tbody>
              </table>
            </div>
          </div>
        </div>
        <div className="card-footer">
          <Link to="/my-orders" className="btn btn-secondary">Back to Orders</Link>
        </div>
      </div>
    </div>
  );
};

export default InvoicePage;
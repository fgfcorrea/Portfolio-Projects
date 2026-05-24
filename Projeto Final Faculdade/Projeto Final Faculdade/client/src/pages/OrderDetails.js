import React, { useState, useEffect } from 'react';
import { useParams, Link } from 'react-router-dom';
import axios from 'axios';

const OrderDetails = () => {
  const { orderId } = useParams();
  const [order, setOrder] = useState(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');

  useEffect(() => {
    const fetchOrder = async () => {
      try {
        const token = localStorage.getItem('token');
        const response = await axios.get(`http://localhost:4000/api/orders/${orderId}`, {
          headers: { Authorization: `Bearer ${token}` }
        });

        if (response.data.success) {
          setOrder(response.data.order);
        } else {
          setError('Failed to load order details');
        }
      } catch (err) {
        console.error('Error fetching order:', err);
        setError('An error occurred while loading the order details');
      } finally {
        setLoading(false);
      }
    };

    fetchOrder();
  }, [orderId]);

  if (loading) {
    return <div className="container mt-5"><div className="spinner-border text-primary" role="status"></div></div>;
  }

  if (error) {
    return <div className="container mt-5 alert alert-danger">{error}</div>;
  }

  if (!order) {
    return <div className="container mt-5 alert alert-warning">Order not found</div>;
  }

  return (
    <div className="container mt-5">
      <div className="card shadow">
        <div className="card-header bg-primary text-white">
          <h3>Order #{order._id.substring(0, 8)}</h3>
        </div>
        <div className="card-body">
          <div className="row mb-4">
            <div className="col-md-4">
              <h5>Date:</h5>
              <p>{new Date(order.createdAt).toLocaleDateString()}</p>
            </div>
            <div className="col-md-4">
              <h5>Status:</h5>
              <p><span className="badge bg-primary">{order.status}</span></p>
            </div>
            <div className="col-md-4">
              <h5>Total:</h5>
              <p>€{order.total.toFixed(2)}</p>
            </div>
          </div>

          <h5>Items:</h5>
          <div className="table-responsive">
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
                {order.items.map((item, index) => (
                  <tr key={index}>
                    <td>{item.productId?.name || 'Product'}</td>
                    <td>{item.quantity}</td>
                    <td>€{item.price.toFixed(2)}</td>
                    <td>€{(item.price * item.quantity).toFixed(2)}</td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>

          <div className="mt-4">
            <h5>Shipping Information:</h5>
            <p><strong>Method:</strong> {order.shipping?.name || 'Standard Shipping'}</p>
            <p><strong>Cost:</strong> €{order.shipping?.cost.toFixed(2) || '0.00'}</p>
            <p><strong>Estimated Delivery:</strong> {order.shipping?.estimatedDelivery || 'N/A'}</p>
          </div>
        </div>
        <div className="card-footer">
          <Link to="/my-orders" className="btn btn-secondary">Back to Orders</Link>
          {order.status === 'pending' && (
            <button className="btn btn-danger ms-2">Cancel Order</button>
          )}
        </div>
      </div>
    </div>
  );
};

export default OrderDetails;
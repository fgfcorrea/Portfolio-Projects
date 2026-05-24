import React, { useEffect, useState } from 'react';
import { usePayment } from '../contexts/PaymentContext';
import { useNavigate } from 'react-router-dom';
import axios from 'axios';
import { useCart } from '../contexts/cartContext';

// Shipping selector component
const ShippingSelector = ({ cartTotal, onSelectShipping }) => {
  const [shippingMethods, setShippingMethods] = useState([]);
  const [selectedMethod, setSelectedMethod] = useState('');
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');

  useEffect(() => {
    const fetchShippingMethods = async () => {
      try {
        // Simulate shipping methods (replace with actual API call)
        const methods = [
          { _id: '1', name: 'Envio Normal', price: 4.99, estimatedDays: '3-5 business days', provider: 'CTT' },
          { _id: '2', name: 'Envio Expresso', price: 9.99, estimatedDays: '1-2 business days', provider: 'DHL' },
          { _id: '3', name: 'Envio Premium', price: 14.99, estimatedDays: 'Next day delivery', provider: 'UPS' }
        ];
        
        setShippingMethods(methods);
        if (methods.length > 0) {
          setSelectedMethod(methods[0]._id);
          calculateShipping(methods[0]._id, methods);
        }
      } catch (err) {
        setError('Failed to load shipping methods');
        console.error(err);
      } finally {
        setLoading(false);
      }
    };

    fetchShippingMethods();
  }, [cartTotal]);

  const calculateShipping = (methodId, methodsList) => {
    const methods = methodsList || shippingMethods;
    const method = methods.find(m => m._id === methodId);
    
    if (!method) return;
    
    let shippingCost = method.price;
    
    // Apply free shipping for orders over 50€
    if (method.name === 'Envio Normal' && cartTotal >= 50) {
      shippingCost = 0;
    }
    
    onSelectShipping({
      methodId,
      cost: shippingCost,
      name: method.name,
      estimatedDelivery: method.estimatedDays
    });
  };

  const handleMethodChange = (e) => {
    const methodId = e.target.value;
    setSelectedMethod(methodId);
    calculateShipping(methodId);
  };

  if (loading) return <div>Loading shipping options...</div>;
  if (error) return <div className="text-danger">{error}</div>;

  return (
    <div className="shipping-selector mb-3">
      <h5>Shipping Method</h5>
      <select 
        className="form-select" 
        value={selectedMethod} 
        onChange={handleMethodChange}
      >
        {shippingMethods.map(method => (
          <option key={method._id} value={method._id}>
            {method.name} - €{method.price.toFixed(2)} ({method.estimatedDays})
            {method.name === 'Envio Normal' && cartTotal >= 50 ? ' - FREE!' : ''}
          </option>
        ))}
      </select>
    </div>
  );
};

const Checkout = () => {
  const { cart, refreshCart } = useCart();
  const [total, setTotal] = useState(0);
  const [removeError, setRemoveError] = useState('');
  const [selectedShipping, setSelectedShipping] = useState(null);
  const { createOrder, createManualOrder, loading, error } = usePayment();
  const navigate = useNavigate();
  const [paymentMethod, setPaymentMethod] = useState('paypal'); // Default to PayPal

  useEffect(() => {
    const calculatedTotal = cart.reduce((sum, item) => {
      const price = item.listingId?.sellingPrice ?? 0;
      return sum + price * item.quantity;
    }, 0);
    setTotal(calculatedTotal);
  }, [cart]);

  const handleRemoveItem = async (listingId) => {
    setRemoveError('');
    try {
      const token = localStorage.getItem('token');
      if (!token) {
        setRemoveError('Autenticação necessária para remover itens.');
        return;
      }

      await axios.delete(`http://localhost:4000/api/remove?listingId=${listingId}`, {
        headers: { Authorization: `Bearer ${token}` },
      });

      await refreshCart();
    } catch (err) {
      setRemoveError(err.response?.data?.message || 'Falha ao remover item do carrinho.');
    }
  };

  const handleCheckout = async () => {
    try {
      if (!selectedShipping) {
        alert('Please select a shipping method');
        return;
      }
      
      // Calculate final total with shipping
      const finalTotal = total + (selectedShipping?.cost || 0);
      
      if (paymentMethod === 'paypal') {
        // Original PayPal checkout flow
        const result = await createOrder(cart, finalTotal, selectedShipping);
        
        if (result.success && result.orderID) {
          sessionStorage.setItem('pendingOrderId', result.orderID);
          
          const approvalLink = result.links?.find(link => link.rel === 'approve')?.href;
          
          if (approvalLink) {
            window.location.href = approvalLink;
          } else {
            throw new Error('Payment approval link not found');
          }
        } else {
          throw new Error(result.message || 'Failed to create order');
        }
      } else if (paymentMethod === 'manual') {
        // New manual payment flow
        const result = await createManualOrder(cart, finalTotal, selectedShipping, 'Pay on Delivery');
        
        if (result.success && result.invoiceId) {
          navigate(`/payment-success?manual=true&invoiceId=${result.invoiceId}`);
        } else {
          throw new Error(result.message || 'Failed to create order');
        }
      }
    } catch (err) {
      console.error('Checkout failed:', err);
      alert('Payment processing failed: ' + (err.message || 'Unknown error'));
    }
  };

  return (
    <div className="container mt-5">
      <div className="row">
        {/* Cart Items */}
        <div className="col-md-8">
          <div className="card">
            <div className="card-header">
              <h4>Shopping Cart</h4>
            </div>
            <div className="card-body">
              {removeError && <div className="alert alert-danger">{removeError}</div>}
              {cart.length === 0 ? (
                <p>Your cart is empty</p>
              ) : (
                <table className="table">
                  <thead>
                    <tr>
                      <th>Image</th>
                      <th>Product</th>
                      <th>Price</th>
                      <th>Quantity</th>
                      <th>Total</th>
                      <th>Remove</th>
                    </tr>
                  </thead>
                  <tbody>
                    {cart.map((item) => {
                      const listing = item.listingId || {};
                      const product = listing.productId || {};
                      const price = listing.sellingPrice ?? 0;

                      return (
                        <tr key={listing._id}>
                          <td>
                              {product.fotoProduto ? (
                                <img
                                  src={`http://localhost:4000/imagens/${product.fotoProduto}`}
                                  alt={product.marca + " " + product.modelo}
                                  style={{ width: '60px', height: '60px', objectFit: 'cover' }}
                                />
                              ) : (
                                <span>No image</span>
                              )}
                            </td>
                          <td>{product.marca + " " + product.modelo || 'Unnamed Product'}</td>
                          <td>€{price.toFixed(2)}</td>
                          <td>{item.quantity}</td>
                          <td>€{(price * item.quantity).toFixed(2)}</td>
                          <td>
                            <button
                              className="btn btn-danger btn-sm"
                              onClick={() => handleRemoveItem(listing._id)}
                            >
                              Remove
                            </button>
                          </td>
                        </tr>
                      );
                    })}
                  </tbody>
                </table>
              )}
            </div>
          </div>
        </div>

        {/* Order Summary */}
        <div className="col-md-4">
          <div className="card">
            <div className="card-header">
              <h4>Order Summary</h4>
            </div>
            <div className="card-body">
              <div className="d-flex justify-content-between mb-3">
                <span>Subtotal:</span>
                <span>€{total.toFixed(2)}</span>
              </div>
              
              {/* Add shipping selector */}
              {cart.length > 0 && (
                <ShippingSelector 
                  cartTotal={total} 
                  onSelectShipping={setSelectedShipping} 
                />
              )}
              
              <div className="d-flex justify-content-between mb-3">
                <span>Shipping:</span>
                <span>
                  {selectedShipping ? 
                    (selectedShipping.cost > 0 ? `€${selectedShipping.cost.toFixed(2)}` : 'Free') : 
                    'Select shipping method'}
                </span>
              </div>
              
              <div className="d-flex justify-content-between mb-3">
                <span><strong>Total:</strong></span>
                <span>
                  <strong>
                    €{(total + (selectedShipping?.cost || 0)).toFixed(2)}
                  </strong>
                </span>
              </div>

              {/* Payment Method Selection */}
              <div className="mb-3">
                <h5>Payment Method</h5>
                <div className="form-check">
                  <input 
                    className="form-check-input" 
                    type="radio" 
                    name="paymentMethod" 
                    id="paymentMethodPayPal" 
                    value="paypal"
                    checked={paymentMethod === 'paypal'}
                    onChange={(e) => setPaymentMethod(e.target.value)}
                  />
                  <label className="form-check-label" htmlFor="paymentMethodPayPal">
                    PayPal
                  </label>
                </div>
                <div className="form-check">
                  <input 
                    className="form-check-input" 
                    type="radio" 
                    name="paymentMethod" 
                    id="paymentMethodManual" 
                    value="manual"
                    checked={paymentMethod === 'manual'}
                    onChange={(e) => setPaymentMethod(e.target.value)}
                  />
                  <label className="form-check-label" htmlFor="paymentMethodManual">
                    Pay on Delivery
                  </label>
                </div>
              </div>

              {error && <div className="alert alert-danger">{error}</div>}

              <button
                className="btn btn-primary btn-block w-100"
                onClick={handleCheckout}
                disabled={loading || cart.length === 0}
              >
                {loading ? 'Processing...' : paymentMethod === 'paypal' ? 'Proceed to PayPal' : 'Complete Order'}
              </button>
            </div>
          </div>
        </div>
      </div>
    </div>
  );
};

export default Checkout;
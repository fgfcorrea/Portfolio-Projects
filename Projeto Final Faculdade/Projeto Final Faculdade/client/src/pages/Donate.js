import React, { useState, useEffect } from 'react';
import { useParams, useNavigate } from 'react-router-dom';
import axios from 'axios';
import './css/donate.css';

export default function Donate() {
  const { charityId } = useParams();
  const navigate = useNavigate();
  
  const [charity, setCharity] = useState(null);
  const [selectedProduct, setSelectedProduct] = useState('');
  const [quantity, setQuantity] = useState(1);
  const [loading, setLoading] = useState(true);
  const [submitting, setSubmitting] = useState(false);
  const [error, setError] = useState('');
  const [success, setSuccess] = useState('');
  
  useEffect(() => {
    const fetchCharity = async () => {
      try {
        setLoading(true);
        
        const response = await axios.get(`http://localhost:4000/api/charity/${charityId}`);
        setCharity(response.data.charity);
        
        // Select first product by default if available
        if (response.data.charity.equipmentList && response.data.charity.equipmentList.length > 0) {
          setSelectedProduct(response.data.charity.equipmentList[0].productId._id);
        }
        
        setLoading(false);
      } catch (err) {
        console.error('Error fetching charity:', err);
        setError('Failed to load charity event details');
        setLoading(false);
      }
    };
    
    fetchCharity();
  }, [charityId]);
  
  const handleDonate = async (e) => {
    e.preventDefault();
    
    if (!selectedProduct) {
      setError('Please select a product to donate');
      return;
    }
    
    try {
      setSubmitting(true);
      setError('');
      setSuccess('');
      
      const token = localStorage.getItem('token');
      if (!token) {
        navigate('/login', { state: { from: `/donate/${charityId}` } });
        return;
      }
      
      const response = await axios.post(
        'http://localhost:4000/api/donors/donate',
        {
          charityId,
          productId: selectedProduct,
          quantity: parseInt(quantity)
        },
        {
          headers: { Authorization: `Bearer ${token}` }
        }
      );
      
      setSuccess('Donation successful! Thank you for your contribution.');
      
      // If charity is now completed, update the charity state
      if (response.data.charityStatus === 'completed') {
        setCharity(prev => ({ ...prev, status: 'completed' }));
      }
      
      // Refresh charity data to show updated progress
      const charityResponse = await axios.get(`http://localhost:4000/api/charity/${charityId}`);
      setCharity(charityResponse.data.charity);
      
      // Reset form
      setQuantity(1);
      
    } catch (err) {
      console.error('Error making donation:', err);
      setError(err.response?.data?.message || 'Failed to make donation');
    } finally {
      setSubmitting(false);
    }
  };
  
  const getAvailableQuantity = (productId) => {
    if (!charity || !charity.equipmentList) return 0;
    
    const item = charity.equipmentList.find(item => 
      item.productId._id === productId
    );
    
    if (!item) return 0;
    
    return item.quantity - (item.receivedQuantity || 0);
  };
  
  if (loading) {
    return <div className="donate-container">Loading charity event details...</div>;
  }
  
  if (error && !charity) {
    return <div className="donate-container">Error: {error}</div>;
  }
  
  if (!charity) {
    return <div className="donate-container">Charity event not found</div>;
  }
  
  if (charity.status !== 'active') {
    return (
      <div className="donate-container">
        <h1>Donate to {charity.name}</h1>
        <div className="donation-closed-message">
          <p>This charity event is {charity.status} and is no longer accepting donations.</p>
          <button onClick={() => navigate('/charity-events')} className="button">
            Return to Charity Events
          </button>
        </div>
      </div>
    );
  }
  
  return (
    <div className="donate-container">
      <h1>Donate to {charity.name}</h1>
      
      <div className="charity-info">
        <p className="charity-entity">Organized by {charity.entity}</p>
        <p className="charity-description">{charity.description}</p>
        <p className="charity-deadline">
          Deadline: {new Date(charity.dateLimit).toLocaleDateString()}
        </p>
      </div>
      
      <form className="donation-form" onSubmit={handleDonate}>
        <div className="form-group">
          <label htmlFor="product">Select Product to Donate:</label>
          <select
            id="product"
            value={selectedProduct}
            onChange={(e) => setSelectedProduct(e.target.value)}
            required
          >
            <option value="">-- Select a Product --</option>
            {charity.equipmentList
              .filter(item => (item.quantity - (item.receivedQuantity || 0)) > 0)
              .map(item => (
                <option key={item.productId._id} value={item.productId._id}>
                  {item.productId.marca} {item.productId.modelo} ({item.quantity - (item.receivedQuantity || 0)} needed)
                </option>
              ))}
          </select>
        </div>
        
        <div className="form-group">
          <label htmlFor="quantity">Quantity:</label>
          <input
            type="number"
            id="quantity"
            min="1"
            max={getAvailableQuantity(selectedProduct)}
            value={quantity}
            onChange={(e) => setQuantity(e.target.value)}
            required
          />
          <p className="quantity-hint">
            Maximum: {getAvailableQuantity(selectedProduct)} available to donate
          </p>
        </div>
        
        {error && <div className="error-message">{error}</div>}
        {success && <div className="success-message">{success}</div>}
        
        <div className="form-actions">
          <button 
            type="button" 
            className="cancel-button"
            onClick={() => navigate(`/charity/${charityId}`)}
          >
            Cancel
          </button>
          <button 
            type="submit" 
            className="submit-button" 
            disabled={submitting || !selectedProduct}
          >
            {submitting ? 'Processing...' : 'Donate'}
          </button>
        </div>
      </form>
    </div>
  );
}
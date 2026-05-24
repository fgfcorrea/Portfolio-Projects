import React, { useState, useEffect } from 'react';
import { useNavigate } from 'react-router-dom';
import axios from 'axios';
import './css/create-charity.css';

export default function CreateCharity() {
  const navigate = useNavigate();
  
  const [formData, setFormData] = useState({
    name: '',
    description: '',
    entity: '',
    dateLimit: '',
  });
  
  const [equipmentList, setEquipmentList] = useState([
    { productId: '', quantity: 1 }
  ]);
  
  const [products, setProducts] = useState([]);
  const [loading, setLoading] = useState(true);
  const [submitting, setSubmitting] = useState(false);
  const [error, setError] = useState('');
  const [success, setSuccess] = useState('');
  
  useEffect(() => {
    const fetchProducts = async () => {
      try {
        setLoading(true);
        
        const token = localStorage.getItem('token');
        if (!token) {
          navigate('/login', { state: { from: '/create-charity' } });
          return;
        }
        
        const response = await axios.get('http://localhost:4000/api/getAllProductsInCatalogue');
        setProducts(response.data);
        
        setLoading(false);
      } catch (err) {
        console.error('Error fetching products:', err);
        setError('Failed to load products');
        setLoading(false);
      }
    };
    
    fetchProducts();
  }, [navigate]);
  
  const handleInputChange = (e) => {
    const { name, value } = e.target;
    setFormData(prev => ({ ...prev, [name]: value }));
  };
  
  const handleEquipmentChange = (index, field, value) => {
    const updatedList = [...equipmentList];
    updatedList[index][field] = value;
    setEquipmentList(updatedList);
  };
  
  const addEquipmentItem = () => {
    setEquipmentList(prev => [...prev, { productId: '', quantity: 1 }]);
  };
  
  const removeEquipmentItem = (index) => {
    if (equipmentList.length === 1) return;
    setEquipmentList(prev => prev.filter((_, i) => i !== index));
  };
  
  const handleSubmit = async (e) => {
    e.preventDefault();
    
    // Validate equipment list
    if (equipmentList.some(item => !item.productId)) {
      setError('Please select a product for each equipment item');
      return;
    }
    
    try {
      setSubmitting(true);
      setError('');
      setSuccess('');
      
      const token = localStorage.getItem('token');
      if (!token) {
        navigate('/login', { state: { from: '/create-charity' } });
        return;
      }
      
      const response = await axios.post(
        'http://localhost:4000/api/organizers/charity',
        {
          ...formData,
          equipmentList
        },
        {
          headers: { Authorization: `Bearer ${token}` }
        }
      );
      
      setSuccess('Charity event created successfully!');
      
      // Reset form after successful submission
      setFormData({
        name: '',
        description: '',
        entity: '',
        dateLimit: '',
      });
      
      setEquipmentList([{ productId: '', quantity: 1 }]);
      
      // Navigate to the new charity event after a delay
      setTimeout(() => {
        navigate(`/charity/${response.data.charity._id}`);
      }, 2000);
      
    } catch (err) {
      console.error('Error creating charity event:', err);
      setError(err.response?.data?.message || 'Failed to create charity event');
    } finally {
      setSubmitting(false);
    }
  };
  
  if (loading) {
    return <div className="create-charity-container">Loading...</div>;
  }
  
  return (
    <div className="create-charity-container">
      <h1>Create Charity Event</h1>
      
      <form className="charity-form" onSubmit={handleSubmit}>
        <div className="form-group">
          <label htmlFor="name">Event Name:</label>
          <input
            type="text"
            id="name"
            name="name"
            value={formData.name}
            onChange={handleInputChange}
            required
          />
        </div>
        
        <div className="form-group">
          <label htmlFor="entity">Organization/Entity:</label>
          <input
            type="text"
            id="entity"
            name="entity"
            value={formData.entity}
            onChange={handleInputChange}
            required
          />
        </div>
        
        <div className="form-group">
          <label htmlFor="description">Description:</label>
          <textarea
            id="description"
            name="description"
            value={formData.description}
            onChange={handleInputChange}
            rows="4"
            required
          ></textarea>
        </div>
        
        <div className="form-group">
          <label htmlFor="dateLimit">Deadline:</label>
          <input
            type="date"
            id="dateLimit"
            name="dateLimit"
            value={formData.dateLimit}
            onChange={handleInputChange}
            min={new Date().toISOString().split('T')[0]} // Set min to today
            required
          />
        </div>
        
        <div className="equipment-list-section">
          <h3>Equipment Needed</h3>
          
          {equipmentList.map((item, index) => (
            <div key={index} className="equipment-item">
              <div className="equipment-item-inputs">
                <div className="form-group">
                  <label htmlFor={`product-${index}`}>Product:</label>
                  <select
                    id={`product-${index}`}
                    value={item.productId}
                    onChange={(e) => handleEquipmentChange(index, 'productId', e.target.value)}
                    required
                  >
                    <option value="">-- Select a Product --</option>
                    {products.map(product => (
                      <option key={product._id} value={product._id}>
                        {product.marca} {product.modelo} ({product.tipo})
                      </option>
                    ))}
                  </select>
                </div>
                
                <div className="form-group quantity-group">
                  <label htmlFor={`quantity-${index}`}>Quantity:</label>
                  <input
                    type="number"
                    id={`quantity-${index}`}
                    value={item.quantity}
                    onChange={(e) => handleEquipmentChange(index, 'quantity', parseInt(e.target.value))}
                    min="1"
                    required
                  />
                </div>
              </div>
              
              <button
                type="button"
                className="remove-item-button"
                onClick={() => removeEquipmentItem(index)}
                disabled={equipmentList.length === 1}
              >
                Remove
              </button>
            </div>
          ))}
          
          <button
            type="button"
            className="add-item-button"
            onClick={addEquipmentItem}
          >
            + Add Another Item
          </button>
        </div>
        
        {error && <div className="error-message">{error}</div>}
        {success && <div className="success-message">{success}</div>}
        
        <div className="form-actions">
          <button 
            type="button" 
            className="cancel-button"
            onClick={() => navigate('/charity-events')}
          >
            Cancel
          </button>
          <button 
            type="submit" 
            className="submit-button" 
            disabled={submitting}
          >
            {submitting ? 'Creating...' : 'Create Charity Event'}
          </button>
        </div>
      </form>
    </div>
  );
}
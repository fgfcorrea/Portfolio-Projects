import React, { useState, useEffect } from 'react';
import axios from 'axios';

const ShippingMethodsAdmin = () => {
  const [methods, setMethods] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const [formData, setFormData] = useState({
    name: '',
    description: '',
    price: '',
    estimatedDays: '',
    provider: '',
    active: true
  });
  const [editMode, setEditMode] = useState(false);
  const [currentId, setCurrentId] = useState(null);

  useEffect(() => {
    fetchShippingMethods();
  }, []);

  const fetchShippingMethods = async () => {
    try {
      const token = localStorage.getItem('token');
      const response = await axios.get('http://localhost:4000/api/shipping/methods', {
        headers: { Authorization: `Bearer ${token}` }
      });

      if (response.data.success) {
        setMethods(response.data.methods);
      } else {
        setError('Failed to load shipping methods');
      }
    } catch (err) {
      console.error('Error fetching shipping methods:', err);
      setError('An error occurred while loading shipping methods');
    } finally {
      setLoading(false);
    }
  };

  const handleInputChange = (e) => {
    const { name, value, type, checked } = e.target;
    setFormData({
      ...formData,
      [name]: type === 'checkbox' ? checked : value
    });
  };

  const handleSubmit = async (e) => {
    e.preventDefault();
    try {
      const token = localStorage.getItem('token');
      
      if (editMode) {
        await axios.put(`http://localhost:4000/api/shipping/methods/${currentId}`, formData, {
          headers: { Authorization: `Bearer ${token}` }
        });
      } else {
        await axios.post('http://localhost:4000/api/shipping/methods', formData, {
          headers: { Authorization: `Bearer ${token}` }
        });
      }
      
      resetForm();
      fetchShippingMethods();
    } catch (err) {
      console.error('Error saving shipping method:', err);
      setError('Failed to save shipping method');
    }
  };

  const handleEdit = (method) => {
    setFormData({
      name: method.name,
      description: method.description,
      price: method.price.toString(),
      estimatedDays: method.estimatedDays,
      provider: method.provider,
      active: method.active
    });
    setEditMode(true);
    setCurrentId(method._id);
  };

  const handleDelete = async (id) => {
    if (!window.confirm('Are you sure you want to delete this shipping method?')) {
      return;
    }
    
    try {
      const token = localStorage.getItem('token');
      await axios.delete(`http://localhost:4000/api/shipping/methods/${id}`, {
        headers: { Authorization: `Bearer ${token}` }
      });
      fetchShippingMethods();
    } catch (err) {
      console.error('Error deleting shipping method:', err);
      setError('Failed to delete shipping method');
    }
  };

  const resetForm = () => {
    setFormData({
      name: '',
      description: '',
      price: '',
      estimatedDays: '',
      provider: '',
      active: true
    });
    setEditMode(false);
    setCurrentId(null);
  };

  if (loading) {
    return <div className="container mt-5"><div className="spinner-border text-primary" role="status"></div></div>;
  }

  return (
    <div className="container mt-5">
      <h2 className="mb-4">Manage Shipping Methods</h2>
      
      {error && <div className="alert alert-danger">{error}</div>}
      
      <div className="row">
        <div className="col-md-4">
          <div className="card shadow-sm">
            <div className="card-header bg-primary text-white">
              <h4 className="mb-0">{editMode ? 'Edit Shipping Method' : 'Add Shipping Method'}</h4>
            </div>
            <div className="card-body">
              <form onSubmit={handleSubmit}>
                <div className="mb-3">
                  <label htmlFor="name" className="form-label">Name</label>
                  <input 
                    type="text" 
                    className="form-control" 
                    id="name" 
                    name="name"
                    value={formData.name}
                    onChange={handleInputChange}
                    required
                  />
                </div>
                
                <div className="mb-3">
                  <label htmlFor="description" className="form-label">Description</label>
                  <textarea 
                    className="form-control" 
                    id="description" 
                    name="description"
                    value={formData.description}
                    onChange={handleInputChange}
                    required
                  ></textarea>
                </div>
                
                <div className="mb-3">
                  <label htmlFor="price" className="form-label">Price (€)</label>
                  <input 
                    type="number" 
                    step="0.01" 
                    className="form-control" 
                    id="price" 
                    name="price"
                    value={formData.price}
                    onChange={handleInputChange}
                    required
                  />
                </div>
                
                <div className="mb-3">
                  <label htmlFor="estimatedDays" className="form-label">Estimated Delivery</label>
                  <input 
                    type="text" 
                    className="form-control" 
                    id="estimatedDays" 
                    name="estimatedDays"
                    value={formData.estimatedDays}
                    onChange={handleInputChange}
                    placeholder="e.g., 3-5 days"
                    required
                  />
                </div>
                
                <div className="mb-3">
                  <label htmlFor="provider" className="form-label">Provider</label>
                  <input 
                    type="text" 
                    className="form-control" 
                    id="provider" 
                    name="provider"
                    value={formData.provider}
                    onChange={handleInputChange}
                    required
                  />
                </div>
                
                <div className="mb-3 form-check">
                  <input 
                    type="checkbox" 
                    className="form-check-input" 
                    id="active" 
                    name="active"
                    checked={formData.active}
                    onChange={handleInputChange}
                  />
                  <label className="form-check-label" htmlFor="active">Active</label>
                </div>
                
                <div className="d-flex justify-content-between">
                  <button type="submit" className="btn btn-primary">
                    {editMode ? 'Update' : 'Add'} Method
                  </button>
                  {editMode && (
                    <button type="button" className="btn btn-secondary" onClick={resetForm}>
                      Cancel
                    </button>
                  )}
                </div>
              </form>
            </div>
          </div>
        </div>
        
        <div className="col-md-8">
          <div className="card shadow-sm">
            <div className="card-header bg-primary text-white">
              <h4 className="mb-0">Shipping Methods</h4>
            </div>
            <div className="card-body">
              {methods.length === 0 ? (
                <p>No shipping methods found</p>
              ) : (
                <div className="table-responsive">
                  <table className="table table-striped">
                    <thead>
                      <tr>
                        <th>Name</th>
                        <th>Price</th>
                        <th>Delivery Time</th>
                        <th>Status</th>
                        <th>Actions</th>
                      </tr>
                    </thead>
                    <tbody>
                      {methods.map(method => (
                        <tr key={method._id}>
                          <td>{method.name}</td>
                          <td>€{method.price.toFixed(2)}</td>
                          <td>{method.estimatedDays}</td>
                          <td>
                            <span className={`badge ${method.active ? 'bg-success' : 'bg-danger'}`}>
                              {method.active ? 'Active' : 'Inactive'}
                            </span>
                          </td>
                          <td>
                            <button 
                              className="btn btn-sm btn-primary me-2"
                              onClick={() => handleEdit(method)}
                            >
                              Edit
                            </button>
                            <button 
                              className="btn btn-sm btn-danger"
                              onClick={() => handleDelete(method._id)}
                            >
                              Delete
                            </button>
                          </td>
                        </tr>
                      ))}
                    </tbody>
                  </table>
                </div>
              )}
            </div>
          </div>
        </div>
      </div>
    </div>
  );
};

export default ShippingMethodsAdmin;
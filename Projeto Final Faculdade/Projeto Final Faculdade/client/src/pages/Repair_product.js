import React, { useState, useEffect } from 'react';
import axios from 'axios';
import './css/add_product.css';
import './css/global.css';

export default function RepairProduct() {
  // State
  const [products, setProducts] = useState([]);
  const [stores, setStores] = useState([]);

  const [selectedProduct, setSelectedProduct] = useState('');
  const [selectedStore, setSelectedStore] = useState('');
  const [email, setEmail] = useState('');
  const [productIssue, setProductIssue] = useState('');

  const [errorMessage, setErrorMessage] = useState('');
  const [successMessage, setSuccessMessage] = useState('');

  // Load products and stores
  useEffect(() => {
    const fetchData = async () => {
      const token = localStorage.getItem('token');
      try {
        const [productsRes, storesRes] = await Promise.all([
          axios.get('http://localhost:4000/api/getAllProductsInCatalogue', {
            headers: { Authorization: `Bearer ${token}` }
          }),
          axios.get('http://localhost:4000/api/getAllStores', {  // <--- fixed URL
            headers: { Authorization: `Bearer ${token}` }
          })
        ]);
        setProducts(productsRes.data);
        setStores(storesRes.data.stores);  // <--- fixed access to stores array
      } catch (err) {
        console.error('Error fetching data:', err);
        setErrorMessage('Failed to load products or stores.');
      }
    };

    fetchData();
  }, []);

  const handleSubmit = async (e) => {
    e.preventDefault();
    setErrorMessage('');
    setSuccessMessage('');

    if (!selectedProduct || !selectedStore || !email || !productIssue) {
      setErrorMessage('Please fill in all required fields.');
      return;
    }

    try {
      const token = localStorage.getItem('token');
      if (!token) {
        setErrorMessage('Authentication required. Please log in.');
        return;
      }

      const repairData = {
        productId: selectedProduct,
        storeId: selectedStore,
        email,
        productIssue
      };

      const response = await axios.post('http://localhost:4000/api/addProductRepair', repairData, {
        headers: {
          Authorization: `Bearer ${token}`,
          'Content-Type': 'application/json'
        }
      });

      setSuccessMessage('Product registered for repair successfully!');
      console.log('Repair registered:', response.data);

      // Reset form
      setSelectedProduct('');
      setSelectedStore('');
      setEmail('');
      setProductIssue('');
    } catch (err) {
      console.error('Error registering product for repair:', err);
      setErrorMessage(err.response?.data?.message || 'Failed to register product for repair');
    }
  };

  return (
    <div className="product-container">
      <h2>Register Product for Repair</h2>
      <form onSubmit={handleSubmit}>
        <div className="form-group">
          <label>Select Product:</label>
          <select
            className="input-large"
            value={selectedProduct}
            onChange={(e) => setSelectedProduct(e.target.value)}
            required
          >
            <option value="">-- Select a product --</option>
            {products.map(product => (
              <option key={product._id} value={product._id}>
                {product.marca} {product.modelo} - {product.tipo}
              </option>
            ))}
          </select>
        </div>

        <div className="form-group">
          <label>Select Store:</label>
          <select
            className="input-large"
            value={selectedStore}
            onChange={(e) => setSelectedStore(e.target.value)}
            required
          >
            <option value="">-- Select a store --</option>
            {stores.map(store => (
              <option key={store._id} value={store._id}>
                {store.nome} ({store.morada})
              </option>
            ))}
          </select>
        </div>

        <div className="form-group">
          <label>Customer Email:</label>
          <input
            className="input-large"
            type="email"
            value={email}
            onChange={(e) => setEmail(e.target.value)}
            required
          />
        </div>

        <div className="form-group">
          <label>Product Issue:</label>
          <textarea
            className="input-large"
            value={productIssue}
            onChange={(e) => setProductIssue(e.target.value)}
            rows="4"
            placeholder="Describe the issue with the product"
            required
          />
        </div>

        <div className="button-container">
          <button type="submit" className="submit-button">Register for Repair</button>
        </div>

        <div className="server-message-container">
          {errorMessage && <div style={{ color: 'red' }}>{errorMessage}</div>}
          {successMessage && <div style={{ color: 'green' }}>{successMessage}</div>}
        </div>
      </form>
    </div>
  );
}
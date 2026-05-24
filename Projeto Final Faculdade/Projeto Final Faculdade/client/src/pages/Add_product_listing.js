/* import React, { useState, useEffect } from 'react';
import { useNavigate } from 'react-router-dom';
import axios from 'axios';
import './css/add_product.css';
import './css/global.css';

export default function AddProductListing() {
  const navigate = useNavigate();
  
  // State for product selection
  const [products, setProducts] = useState([]);
  const [selectedProduct, setSelectedProduct] = useState('');
  
  // State for form fields
  const [sellingPrice, setSellingPrice] = useState('');
  const [condition, setCondition] = useState('New');
  const [notes, setNotes] = useState('');
  const [isRetailStock, setIsRetailStock] = useState(true);
  
  // State for messages
  const [errorMessage, setErrorMessage] = useState('');
  const [successMessage, setSuccessMessage] = useState('');
  
  // Load products from catalogue when component mounts
  useEffect(() => {
    const fetchProducts = async () => {
      try {
        const token = localStorage.getItem('token');
        // 'http://localhost:4000/api/getAllProductsInCatalogue'
        // https://techcycle.me/api/getAllProductsInCatalogue
        const response = await axios.get('http://localhost:4000/api/getAllProductsInCatalogue', {
          headers: { Authorization: `Bearer ${token}` }
        });
        setProducts(response.data);
      } catch (err) {
        console.error('Error fetching products:', err);
        setErrorMessage('Failed to load products from catalogue');
      }
    };
    
    fetchProducts();
  }, []);
  
  const handleSubmit = async (e) => {
    e.preventDefault();
    
    // Clear previous messages
    setErrorMessage('');
    setSuccessMessage('');
    
    // Validate form inputs
    if (!selectedProduct || !sellingPrice) {
      setErrorMessage('Product and selling price are required');
      return;
    }
    
    try {
      const token = localStorage.getItem('token');
      if (!token) {
        setErrorMessage('Authentication required. Please log in.');
        return;
      }
      
      const listingData = {
        productId: selectedProduct,
        sellingPrice: parseFloat(sellingPrice),
        condition,
        notes,
        isRetailStock
      };
      //http://localhost:4000/api/addProduct
      const response = await axios.post('http://localhost:4000/api/addProduct', listingData, {
        headers: {
          Authorization: `Bearer ${token}`,
          'Content-Type': 'application/json'
        }
      });
      
      setSuccessMessage('Product listing added successfully!');
      console.log('Listing added:', response.data);
      
      // Reset form
      setSelectedProduct('');
      setSellingPrice('');
      setCondition('New');
      setNotes('');
      
    } catch (err) {
      console.error('Error adding product listing:', err);
      setErrorMessage(err.response?.data?.message || 'Failed to add product listing');
    }
  };
  
  return (
    <div className="product-container">
      <h2>Add Product Listing</h2>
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
          <label>Selling Price (€):</label>
          <input
            type="number"
            step="0.01"
            min="0"
            className="input-large"
            value={sellingPrice}
            onChange={(e) => setSellingPrice(e.target.value)}
            required
          />
        </div>
        
        <div className="form-group">
          <label>Condition:</label>
          <select
            className="input-large"
            value={condition}
            onChange={(e) => setCondition(e.target.value)}
            required
          >
            <option value="New">New</option>
            <option value="Used - Like New">Used - Like New</option>
            <option value="Used - Very Good">Used - Very Good</option>
            <option value="Used - Good">Used - Good</option>
            <option value="Used - Fair">Used - Fair</option>
          </select>
        </div>
        
        <div className="form-group">
          <label>Notes:</label>
          <textarea
            className="input-large"
            value={notes}
            onChange={(e) => setNotes(e.target.value)}
            rows="3"
            placeholder="Optional: Describe any defects or additional information"
          />
        </div>
        
        <div className="form-group">
          <label className="checkbox-label">
            <input
              type="checkbox"
              checked={isRetailStock}
              onChange={(e) => setIsRetailStock(e.target.checked)}
            />
            <span style={{ marginLeft: '10px' }}>Is Retail Stock</span>
          </label>
        </div>
        
        <div className="button-container">
          <button type="submit" className="submit-button">Add Listing</button>
        </div>
        
        <div className="server-message-container">
          {errorMessage && <div style={{ color: 'red' }}>{errorMessage}</div>}
          {successMessage && <div style={{ color: 'green' }}>{successMessage}</div>}
        </div>
      </form>
    </div>
  );
} */

  import React, { useState, useEffect } from 'react';
import { useNavigate } from 'react-router-dom';
import axios from 'axios';
import './css/add_product.css';
import './css/global.css';

export default function AddProductListing() {
  const navigate = useNavigate();
  
  // State for product selection
  const [products, setProducts] = useState([]);
  const [selectedProduct, setSelectedProduct] = useState('');
  
  // State for form fields
  const [sellingPrice, setSellingPrice] = useState('');
  const [condition, setCondition] = useState('New');
  const [notes, setNotes] = useState('');
  const [isRetailStock, setIsRetailStock] = useState(true);
  
  // Add state for stores
  const [stores, setStores] = useState([]);
  const [selectedStore, setSelectedStore] = useState('');
  
  // State for messages
  const [errorMessage, setErrorMessage] = useState('');
  const [successMessage, setSuccessMessage] = useState('');
  
  // Load products and stores when component mounts
  useEffect(() => {
    const fetchData = async () => {
      try {
        const token = localStorage.getItem('token');
        const [productsRes, storesRes] = await Promise.all([
          axios.get('http://localhost:4000/api/getAllProductsInCatalogue', {
            headers: { Authorization: `Bearer ${token}` }
          }),
          axios.get('http://localhost:4000/api/getAllStores', {
            headers: { Authorization: `Bearer ${token}` }
          })
        ]);
        
        setProducts(productsRes.data);
        setStores(storesRes.data.stores || []);
      } catch (err) {
        console.error('Error fetching data:', err);
        setErrorMessage('Failed to load products or stores');
      }
    };
    
    fetchData();
  }, []);
  
  const handleSubmit = async (e) => {
    e.preventDefault();
    
    // Clear previous messages
    setErrorMessage('');
    setSuccessMessage('');
    
    // Validate form inputs
    if (!selectedProduct || !sellingPrice || !selectedStore) {
      setErrorMessage('Product, selling price, and store are required');
      return;
    }
    
    try {
      const token = localStorage.getItem('token');
      if (!token) {
        setErrorMessage('Authentication required. Please log in.');
        return;
      }
      
      const listingData = {
        productId: selectedProduct,
        sellingPrice: parseFloat(sellingPrice),
        condition,
        notes,
        isRetailStock,
        storeId: selectedStore
      };
      
      const response = await axios.post('http://localhost:4000/api/addProduct', listingData, {
        headers: {
          Authorization: `Bearer ${token}`,
          'Content-Type': 'application/json'
        }
      });
      
      setSuccessMessage('Product listing added successfully!');
      console.log('Listing added:', response.data);
      
      // Reset form
      setSelectedProduct('');
      setSellingPrice('');
      setCondition('New');
      setNotes('');
      setSelectedStore('');
      
    } catch (err) {
      console.error('Error adding product listing:', err);
      setErrorMessage(err.response?.data?.message || 'Failed to add product listing');
    }
  };
  
  return (
    <div className="product-container">
      <h2>Add Product Listing</h2>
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
                {store.nome} - {store.morada}
              </option>
            ))}
          </select>
        </div>
        
        <div className="form-group">
          <label>Selling Price (€):</label>
          <input
            type="number"
            step="0.01"
            min="0"
            className="input-large"
            value={sellingPrice}
            onChange={(e) => setSellingPrice(e.target.value)}
            required
          />
        </div>
        
        <div className="form-group">
          <label>Condition:</label>
          <select
            className="input-large"
            value={condition}
            onChange={(e) => setCondition(e.target.value)}
            required
          >
            <option value="New">New</option>
            <option value="Used - Like New">Used - Like New</option>
            <option value="Used - Very Good">Used - Very Good</option>
            <option value="Used - Good">Used - Good</option>
            <option value="Used - Fair">Used - Fair</option>
          </select>
        </div>
        
        <div className="form-group">
          <label>Notes:</label>
          <textarea
            className="input-large"
            value={notes}
            onChange={(e) => setNotes(e.target.value)}
            rows="3"
            placeholder="Optional: Describe any defects or additional information"
          />
        </div>
        
        <div className="form-group">
          <label className="checkbox-label">
            <input
              type="checkbox"
              checked={isRetailStock}
              onChange={(e) => setIsRetailStock(e.target.checked)}
            />
            <span style={{ marginLeft: '10px' }}>Is Retail Stock</span>
          </label>
        </div>
        
        <div className="button-container">
          <button type="submit" className="submit-button">Add Listing</button>
        </div>
        
        <div className="server-message-container">
          {errorMessage && <div style={{ color: 'red' }}>{errorMessage}</div>}
          {successMessage && <div style={{ color: 'green' }}>{successMessage}</div>}
        </div>
      </form>
    </div>
  );
}
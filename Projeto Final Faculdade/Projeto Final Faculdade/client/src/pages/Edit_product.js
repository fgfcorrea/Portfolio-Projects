import React, { useState, useEffect } from 'react';
import { useParams, useNavigate } from 'react-router-dom';
import axios from 'axios';
import './css/add_product.css';
import './css/global.css';

export default function EditProduct() {
  const { id } = useParams();
  const navigate = useNavigate();

  const [productData, setProductData] = useState({
    ean13: '',
    tipo: '',
    marca: '',
    modelo: '',
    preco: '',
    anoLancamento: '',
    fotoProduto: null
  });
  const [repairList, setRepairList] = useState([]);
  const [currentImage, setCurrentImage] = useState('');
  const [errorMessage, setErrorMessage] = useState('');
  const [successMessage, setSuccessMessage] = useState('');

  useEffect(() => {
    const fetchProduct = async () => {
      try {
        const token = localStorage.getItem('token');
        const response = await axios.get(`http://localhost:4000/api/getProductById`, {
          params: { productId: id },
          headers: {
            Authorization: `Bearer ${token}`
          }
        });

        const product = response.data;
        setProductData({
          ean13: product.ean13,
          tipo: product.tipo,
          marca: product.marca,
          modelo: product.modelo,
          preco: product.preco,
          anoLancamento: product.anoLancamento
        });
        setRepairList(product.partesReparacao || []);
        setCurrentImage(product.fotoProduto);
      } catch (err) {
        console.error('Error fetching product:', err);
        setErrorMessage('Failed to load product data');
      }
    };

    fetchProduct();
  }, [id]);

  const handleInputChange = (e) => {
    const { name, value } = e.target;
    setProductData({
      ...productData,
      [name]: value
    });
  };

  const handleFileChange = (e) => {
    setProductData({
      ...productData,
      fotoProduto: e.target.files[0]
    });
  };

  const handleSubmit = async (e) => {
    e.preventDefault();

    try {
      const token = localStorage.getItem('token');
      if (!token) {
        setErrorMessage('Authentication required');
        return;
      }

      const formData = new FormData();
      Object.keys(productData).forEach(key => {
        if (key === 'fotoProduto' && productData[key]) {
          formData.append(key, productData[key]);
        } else if (key !== 'fotoProduto') {
          formData.append(key, productData[key]);
        }
      });

      const validRepairs = repairList
        ?.filter((part) => part.nome && part.preco)
        .map((part) => ({ nome: part.nome, preco: part.preco }));

      if (validRepairs && validRepairs.length > 0) {
        formData.append('repairList', JSON.stringify(validRepairs));
      }

      formData.append('productId', id);

      const response = await axios.put(
        'http://localhost:4000/api/updateProductInCatalogue',
        formData,
        {
          headers: {
            Authorization: `Bearer ${token}`,
            'Content-Type': 'multipart/form-data'
          }
        }
      );

      setSuccessMessage('Product updated successfully!');
      setTimeout(() => navigate('/products_list'), 2000);
    } catch (err) {
      console.error('Error updating product:', err);
      setErrorMessage(err.response?.data?.message || 'Failed to update product');
    }
  };

  return (
    <div className="product-container">
      <h2>Edit Product</h2>
      <form onSubmit={handleSubmit}>
        <div className="form-group">
          <label>EAN13:</label>
          <input
            type="text"
            name="ean13"
            className="input-large"
            value={productData.ean13}
            onChange={handleInputChange}
            required
          />
        </div>

        <div className="form-group">
          <label>Type:</label>
          <input
            type="text"
            name="tipo"
            className="input-large"
            value={productData.tipo}
            onChange={handleInputChange}
            required
          />
        </div>

        <div className="form-group">
          <label>Brand:</label>
          <input
            type="text"
            name="marca"
            className="input-large"
            value={productData.marca}
            onChange={handleInputChange}
            required
          />
        </div>

        <div className="form-group">
          <label>Model:</label>
          <input
            type="text"
            name="modelo"
            className="input-large"
            value={productData.modelo}
            onChange={handleInputChange}
            required
          />
        </div>

        <div className="form-group">
          <label>Price:</label>
          <input
            type="number"
            name="preco"
            className="input-large"
            value={productData.preco}
            onChange={handleInputChange}
            required
          />
        </div>

        <div className="form-group">
          <label>Launch Year:</label>
          <input
            type="number"
            name="anoLancamento"
            className="input-large"
            min="1900"
            max="9999"
            value={productData.anoLancamento}
            onChange={handleInputChange}
            required
          />
        </div>

        <div className="form-group">
          <label>Repair Parts (optional):</label>
          {repairList.map((item, index) => (
            <div key={index} className="repair-item">
              <input
                type="text"
                placeholder="Part name"
                value={item.nome}
                onChange={(e) => {
                  const updated = [...repairList];
                  updated[index].nome = e.target.value;
                  setRepairList(updated);
                }}
                className="input-medium"
              />
              <input
                type="number"
                placeholder="Price"
                value={item.preco}
                onChange={(e) => {
                  const updated = [...repairList];
                  updated[index].preco = e.target.value;
                  setRepairList(updated);
                }}
                className="input-small"
              />
              <button type="button" onClick={() => {
                const updated = repairList.filter((_, i) => i !== index);
                setRepairList(updated);
              }}>X</button>
            </div>
          ))}
          {repairList.length < 5 && (
            <button type="button" onClick={() => setRepairList([...repairList, { nome: '', preco: '' }])}>
              + Add Part
            </button>
          )}
        </div>

        <div className="form-group">
          <label>Current Image:</label>
          {currentImage && (
            <img 
              src={`http://localhost:4000/imagens/${currentImage}`} 
              alt="Current product" 
              style={{ width: '100px', marginLeft: '10px' }}
            />
          )}
        </div>

        <div className="form-group">
          <label>New Image (optional):</label>
          <input
            type="file"
            name="fotoProduto"
            accept="image/*"
            onChange={handleFileChange}
          />
        </div>

        <div className="button-container">
          <button type="submit" className="submit-button">Update Product</button>
        </div>

        <div className="server-message-container">
          {errorMessage && <div style={{ color: 'red' }}>{errorMessage}</div>}
          {successMessage && <div style={{ color: 'green' }}>{successMessage}</div>}
        </div>
      </form>
    </div>
  );
}

import React, { useEffect, useState } from 'react';
import axios from 'axios';
import { useNavigate } from 'react-router-dom';
import './css/add_product.css';
import './css/global.css';

export default function RepairsListWithStoreSelector() {
  const [stores, setStores] = useState([]);
  const [selectedStore, setSelectedStore] = useState('');
  const [repairs, setRepairs] = useState([]);
  const [loading, setLoading] = useState(false);
  const [errorMessage, setErrorMessage] = useState('');
  const navigate = useNavigate();

  // Load stores on mount
  useEffect(() => {
    const fetchStores = async () => {
      const token = localStorage.getItem('token');
      try {
        const res = await axios.get('http://localhost:4000/api/getAllStores', {
          headers: { Authorization: `Bearer ${token}` },
        });
        setStores(res.data.stores || res.data); // adjust based on your API response
      } catch (err) {
        console.error(err);
        setErrorMessage('Falha ao carregar lojas');
      }
    };
    fetchStores();
  }, []);

  // Load repairs when store changes
  useEffect(() => {
    if (!selectedStore) {
      setRepairs([]);
      return;
    }

    const fetchRepairs = async () => {
      setLoading(true);
      setErrorMessage('');
      const token = localStorage.getItem('token');
      try {
        const res = await axios.get('http://localhost:4000/api/getRepairsByStore', {
          params: { storeId: selectedStore },
          headers: { Authorization: `Bearer ${token}` },
        });
        setRepairs(res.data);
      } catch (err) {
        console.error(err);
        setErrorMessage('Falha ao carregar reparações');
      } finally {
        setLoading(false);
      }
    };
    fetchRepairs();
  }, [selectedStore]);

  // Inline style for the hover effect injected as CSS
  const hoverStyles = `
    .product-card {
      background-color: #f9f9f9;
      color: #333;
      transition: background-color 0.3s ease, color 0.3s ease;
    }
    .product-card:hover {
      background-color: #007bff;
      color: #000;
    }
  `;

  return (
    <>
      <style>{hoverStyles}</style>
      <div className="product-container">
        <div className="add-product-form">
          <h2>Pedidos de Reparação por Loja</h2>
          <div className="form-group">
            <label htmlFor="store-select">Selecionar Loja:</label>
            <select
              id="store-select"
              className="input-large"
              value={selectedStore}
              onChange={(e) => setSelectedStore(e.target.value)}
              required
            >
              <option value="">-- Selecione uma loja --</option>
              {stores.map((store) => (
                <option key={store._id} value={store._id}>
                  {store.nome || store.name}
                </option>
              ))}
            </select>
          </div>
          <div className="server-message-container">
            {loading && <div>Carregando pedidos de reparação...</div>}
            {errorMessage && <div style={{ color: 'red' }}>{errorMessage}</div>}
            {!loading && repairs.length === 0 && selectedStore && (
              <div>Nenhum pedido de reparação encontrado.</div>
            )}
          </div>
          <ul style={{ listStyleType: 'none', padding: 0, marginTop: 20 }}>
            {repairs.map((repair) => (
              <li
                key={repair._id}
                style={{
                  marginBottom: '1rem',
                  padding: '1rem',
                  border: '1px solid #ccc',
                  borderRadius: '5px',
                  cursor: 'pointer',
                  // backgroundColor and transition removed because CSS handles it
                }}
                onClick={() => navigate(`/repair/${repair._id}`)}
                tabIndex={0}
                onKeyDown={(e) => {
                  if (e.key === 'Enter') navigate(`/repair/${repair._id}`);
                }}
                className="product-card"
              >
                <div>
                  <strong>ID do Produto:</strong> {repair.productId}
                </div>
                <div>
                  <strong>Problema:</strong> {repair.productIssue}
                </div>
                <div>
                  <strong>Data de Entrega:</strong>{' '}
                  {repair.dateDelivered
                    ? new Date(repair.dateDelivered).toLocaleDateString()
                    : 'N/A'}
                </div>
                <div>
                  <strong>Status:</strong> {repair.status}
                </div>
                <div>
                  <strong>Cliente:</strong>{' '}
                  {typeof repair.userId === 'string'
                    ? repair.userId
                    : repair.userId?._id || 'N/A'}
                </div>
                <div>
                  <strong>ID do funcionário:</strong> {repair.employeeId}
                </div>
              </li>
            ))}
          </ul>
        </div>
      </div>
    </>
  );
}

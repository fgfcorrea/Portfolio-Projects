import React, { useState, useEffect } from 'react';
import axios from 'axios';
import './css/add_product.css';
import './css/global.css';

const AddStore = () => {
  const [formData, setFormData] = useState({
    nipc: '',
    nome: '',
    telemovel: '',
    email: '',
    morada: '',
  });
  const [stores, setStores] = useState([]);
  const [errorMessage, setErrorMessage] = useState('');
  const [successMessage, setSuccessMessage] = useState('');
  const [isEditing, setIsEditing] = useState(false);
  const [editingNipc, setEditingNipc] = useState(null);

  const token = localStorage.getItem('token');

  const fetchStores = async () => {
    try {
      const response = await axios.get('http://localhost:4000/api/getAllStores');
      setStores(response.data.stores);
    } catch (error) {
      console.error('Erro ao buscar lojas:', error);
      setErrorMessage('Erro ao carregar lojas.');
    }
  };

  useEffect(() => {
    fetchStores();
  }, []);

  const handleChange = (e) => {
    const { name, value } = e.target;
    setFormData(prev => ({ ...prev, [name]: value }));
  };

  const validateFormData = () => {
    const { nipc, nome, telemovel, email, morada } = formData;
    if (!nipc || !nome || !telemovel || !email || !morada) {
      setErrorMessage('Todos os campos são obrigatórios.');
      return false;
    }
    if (!/^\d{9}$/.test(nipc)) {
      setErrorMessage('O NIPC deve conter exatamente 9 números.');
      return false;
    }
    return true;
  };

  const handleSubmit = async (e) => {
    e.preventDefault();
    if (!validateFormData()) return;

    try {
      if (isEditing) {
        const response = await axios.put('http://localhost:4000/api/editStore', formData, {
          headers: {
            Authorization: `Bearer ${token}`,
            'Content-Type': 'application/json',
          },
        });
        setSuccessMessage(response.data.message);
      } else {
        const response = await axios.post('http://localhost:4000/api/addStore', formData, {
          headers: {
            Authorization: `Bearer ${token}`,
            'Content-Type': 'application/json',
          },
        });
        setSuccessMessage(response.data.message);
      }

      setErrorMessage('');
      setFormData({ nipc: '', nome: '', telemovel: '', email: '', morada: '' });
      setIsEditing(false);
      setEditingNipc(null);
      fetchStores();
    } catch (error) {
      setErrorMessage(error.response?.data?.message || 'Erro ao processar loja.');
      setSuccessMessage('');
    }
  };

  const handleDelete = async (nipc) => {
    try {
      await axios.delete('http://localhost:4000/api/deleteStore', {
        headers: { Authorization: `Bearer ${token}` },
        data: { nipc },
      });
      setSuccessMessage('Loja removida com sucesso!');
      setErrorMessage('');
      fetchStores();
    } catch (error) {
      setErrorMessage(error.response?.data?.message || 'Erro ao remover loja.');
      setSuccessMessage('');
    }
  };

  const handleEdit = (store) => {
    setFormData({ ...store });
    setIsEditing(true);
    setEditingNipc(store.nipc);
    setErrorMessage('');
    setSuccessMessage('');
  };

  const handleCancelEdit = () => {
    setFormData({ nipc: '', nome: '', telemovel: '', email: '', morada: '' });
    setIsEditing(false);
    setEditingNipc(null);
    setErrorMessage('');
    setSuccessMessage('');
  };

  return (
    <div className="product-container">
      <div className="add-product-form">
        <h2>{isEditing ? 'Editar Loja' : 'Adicionar Loja'}</h2>
        <form onSubmit={handleSubmit}>
          {['nipc', 'nome', 'telemovel', 'email', 'morada'].map((field) => (
            <div className="form-group" key={field}>
              <label htmlFor={field}>{field.charAt(0).toUpperCase() + field.slice(1)}:</label>
              <input
                type={field === 'email' ? 'email' : 'text'}
                className="input-large"
                id={field}
                name={field}
                value={formData[field]}
                onChange={handleChange}
                placeholder={`${field.charAt(0).toUpperCase() + field.slice(1)} da Loja`}
                required
                disabled={isEditing && field === 'nipc'} // Prevent changing NIPC during edit
              />
            </div>
          ))}

          <div className="button-container">
            <button type="submit" className="submit-button">
              {isEditing ? 'Atualizar Loja' : 'Adicionar Loja'}
            </button>
            {isEditing && (
              <button
                type="button"
                className="submit-button"
                style={{ backgroundColor: 'gray', marginLeft: '10px' }}
                onClick={handleCancelEdit}
              >
                Cancelar Edição
              </button>
            )}
          </div>
        </form>

        <div className="server-message-container">
          {errorMessage && <div style={{ color: 'red' }}>{errorMessage}</div>}
          {successMessage && <div style={{ color: 'green' }}>{successMessage}</div>}
        </div>
      </div>

      <h3 style={{ textAlign: 'center', margin: '30px 0 10px' }}>Lista de Lojas</h3>
      <ul>
        {stores.map((store) => (
          <li key={store.nipc} style={{ marginBottom: '10px' }}>
            <strong>{store.nome}</strong> ({store.nipc}) - {store.email}, {store.telemovel}, {store.morada}
            <button
              onClick={() => handleDelete(store.nipc)}
              className="remove-button"
              style={{ marginLeft: '10px', padding: '5px 10px', fontSize: '14px' }}
            >
              Remover
            </button>
            <button
              onClick={() => handleEdit(store)}
              className="submit-button"
              style={{
                marginLeft: '10px',
                padding: '5px 10px',
                fontSize: '14px',
                backgroundColor: '#007bff',
              }}
            >
              Editar
            </button>
          </li>
        ))}
      </ul>
    </div>
  );
};

export default AddStore;
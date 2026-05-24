import React, { useState } from 'react';
import { useNavigate } from 'react-router-dom';
import axios from 'axios';
import './css/add_product.css';
import './css/global.css';

export default function AddWorker() { 
  const navigate = useNavigate();

  // State for form inputs
  const [email, setEmail] = useState('');
  const [numFuncionario, setNumFuncionario] = useState('');

  // State for messages
  const [errorMessage, setErrorMessage] = useState('');
  const [successMessage, setSuccessMessage] = useState('');

  const handleAddWorker = async (e) => {
    e.preventDefault();

    // Clear previous messages
    setErrorMessage('');
    setSuccessMessage('');

    // Validate required fields
    if (!email || !numFuncionario) {
      setErrorMessage('Email e Número de Funcionário são obrigatórios');
      return;
    }

    try {
      const token = localStorage.getItem('token');
      if (!token) {
        setErrorMessage('Autenticação necessária. Por favor, faça login.');
        return;
      }

      // Step 1: Get the user ID by email
      const getUserByEmailResponse = await axios.get(`http://localhost:4000/api/getUserByEmail?email=${email}`, {
        headers: {
          Authorization: `Bearer ${token}`,
        },
      });

      const userId = getUserByEmailResponse.data.userId;
      console.log('User ID found:', userId);

      // Step 2: Call the addWorker endpoint with the user ID and employee number
      const addWorkerResponse = await axios.put('http://localhost:4000/api/addWorker', { userId, numFuncionario }, {
        headers: {
          Authorization: `Bearer ${token}`,
          'Content-Type': 'application/json',
        },
      });

      setSuccessMessage('Funcionário adicionado com sucesso!');
      console.log('Worker added:', addWorkerResponse.data);
      // Optional: Navigate after successful addition
      // navigate('/some-worker-list-page');

    } catch (err) {
      console.error('Erro ao adicionar funcionário:', err);
      setErrorMessage(err.response?.data?.message || 'Falha ao adicionar funcionário');
    }
  };

  return (
    <div className="product-container">
      <div className="add-product-form">
        <h2>Adicionar Funcionário</h2>
        <form onSubmit={handleAddWorker}>
          <div className="form-group">
            <label>Email do Usuário:</label>
            <input
              type="email"
              className="input-large"
              value={email}
              onChange={(e) => setEmail(e.target.value)}
              required
            />
          </div>

          <div className="form-group">
            <label>Número de Funcionário:</label>
            <input
              type="number"
              className="input-large"
              value={numFuncionario}
              onChange={(e) => setNumFuncionario(e.target.value)}
              required
            />
          </div>

          <div className="button-container">
            <button type="submit" className="submit-button">Adicionar Funcionário</button>
          </div>

          <div className="server-message-container">
            {errorMessage && <div style={{ color: 'red' }}>{errorMessage}</div>}
            {successMessage && <div style={{ color: 'green' }}>{successMessage}</div>}
          </div>
        </form>
      </div>
    </div>
  );
}
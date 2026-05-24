import React, { useState } from 'react';
import { useNavigate } from 'react-router-dom';
import axios from 'axios';
import './css/add_product.css';
import './css/global.css';

export default function Workerpage() {
  const navigate = useNavigate();

  const [activeTab, setActiveTab] = useState("addProduct");

  const [id, setid] = useState('');
  const [ean13, setEan13] = useState('');
  const [tipo, setTipo] = useState('');
  const [marca, setMarca] = useState('');
  const [modelo, setModelo] = useState('');
  const [preco, setPreco] = useState('');
  const [anoLancamento, setAnoLancamento] = useState('');
  const [repairList, setRepairList] = useState([{ nome: '', preco: '' }]);
  const [fotoProduto, setFotoProduto] = useState('');
  const [errorMessage, setErrorMessage] = useState('');
  const [successMessage, setSuccessMessage] = useState('');

const handleAddProduct = async (e) => {
  e.preventDefault();

  // Validate required fields
  if (!ean13 || !tipo || !marca || !modelo || !preco || !anoLancamento || !fotoProduto) {
    setErrorMessage('Todos os campos são obrigatórios');
    setSuccessMessage('');
    return;
  }

  try {
    const token = localStorage.getItem('token');
    const formData = new FormData();


    formData.append('ean13', ean13);
    formData.append('tipo', tipo);
    formData.append('marca', marca);
    formData.append('modelo', modelo);
    formData.append('preco', preco);
    formData.append('anoLancamento', anoLancamento);
    formData.append('fotoProduto', fotoProduto);

    

    // Only include valid repair parts if provided
    const validRepairs = repairList
      ?.filter((part) => part.nome && part.preco)
      .map((part) => ({ nome: part.nome, preco: part.preco }));

    console.log('Valid repairs being sent:', validRepairs);

    if (validRepairs && validRepairs.length > 0) {
      formData.append('repairList', JSON.stringify(validRepairs));
    }

    const response = await axios.post('http://localhost:4000/api/addProductToCatalogue', formData, {
      headers: {
        Authorization: `Bearer ${token}`,
        'Content-Type': 'multipart/form-data',
      },
    });

    setSuccessMessage('Produto adicionado com sucesso!');
    setErrorMessage('');
    console.log('Product added:', response.data);
  } catch (err) {
    console.error('Erro ao adicionar produto:', err);
    setErrorMessage(err.response?.data?.message || 'Falha ao adicionar produto');
    setSuccessMessage('');
  }
};

  const handleRemoveProduct = async (e) => {
    e.preventDefault();

    if (!id) {
      setErrorMessage('ID do produto é obrigatório para remover');
      setSuccessMessage('');
      return;
    }

    try {
      const token = localStorage.getItem('token');
      //'http://localhost:4000/api/removeProductToCatalogue'
      const response = await axios.delete('http://localhost:4000/api/removeProductToCatalogue', {
        headers: {
          Authorization: `Bearer ${token}`,
        },
        data: { id: id },
      });

      setSuccessMessage('Produto removido com sucesso!');
      setErrorMessage('');
      console.log('Product removed:', response.data);
    } catch (err) {
      console.error('Erro ao remover produto:', err);
      setErrorMessage(err.response?.data?.message || 'Falha ao remover produto');
      setSuccessMessage('');
    }
  };

  return (

  <div className="product-container">
    <div className="tabs">
      <button
        className={activeTab === "addProduct" ? "tab active" : "tab"}
        onClick={() => setActiveTab("addProduct")}
      >
        Adicionar Produto
      </button>
      <button
        className={activeTab === "removeProduct" ? "tab active" : "tab"}
        onClick={() => setActiveTab("removeProduct")}
      >
        Remover Produto
      </button>
  </div>

  {activeTab === "addProduct" && (
    <div className="add-product-form">
      <h2>Adicionar Produto</h2>
      <form onSubmit={handleAddProduct}>
        <div className="form-group">
          <label>EAN13:</label>
          <input
            type="text"
            className="input-large"
            value={ean13}
            onChange={(e) => setEan13(e.target.value)}
            required
          />
        </div>

        <div className="form-group">
          <label>Tipo:</label>
          <input
            type="text"
            className="input-large"
            value={tipo}
            onChange={(e) => setTipo(e.target.value)}
            required
          />
        </div>

        <div className="form-group">
          <label>Marca:</label>
          <input
            type="text"
            className="input-large"
            value={marca}
            onChange={(e) => setMarca(e.target.value)}
            required
          />
        </div>

        <div className="form-group">
          <label>Modelo:</label>
          <input
            type="text"
            className="input-large"
            value={modelo}
            onChange={(e) => setModelo(e.target.value)}
            required
          />
        </div>

        <div className="form-group">
          <label>Preço:</label>
          <input
            type="number"
            className="input-large"
            value={preco}
            onChange={(e) => setPreco(e.target.value)}
            required
          />
        </div>

        <div className="form-group">
          <label>Ano de Lançamento:</label>
          <input
            type="number"
            className="input-large"
            min="1900"
            max="9999"
            value={anoLancamento}
            onChange={(e) => setAnoLancamento(e.target.value)}
            required
          />
        </div>
        <div className="form-group">
  <label>Peças de Reparação (opcional):</label>
  {repairList.map((item, index) => (
    <div key={index} className="repair-item">
      <input
        type="text"
        placeholder="Nome da peça"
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
        placeholder="Preço"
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
      + Adicionar Peça
    </button>
  )}
</div>

        <div className="form-group">
          <label>Foto (URL):</label>
          <input
            type="file"
            accept="image/*"
            onChange={(e) => setFotoProduto(e.target.files[0])}
            required
/>
        </div>

        <div className="button-container">
          <button type="submit" className="submit-button">Submeter</button>
        </div>

        <div className="server-message-container">
          {errorMessage && <div style={{ color: 'red' }}>{errorMessage}</div>}
          {successMessage && <div style={{ color: 'green' }}>{successMessage}</div>}
        </div>
      </form>
    </div>
  )}
  {activeTab === "removeProduct" && (
  <div className="remove-product-form">
    <h2>Remover Produto</h2>
    <form onSubmit={handleRemoveProduct}>
      <div className="form-group">
        <label>ID do Produto:</label>
        <input
          type="text"
          className="input-large"
          value={id}
          onChange={(e) => setid(e.target.value)}
          required
        />
      </div>

      <div className="button-container">
        <button type="submit" className="remove-button">Remover</button>
      </div>

      <div className="server-message-container">
        {errorMessage && <div style={{ color: 'red' }}>{errorMessage}</div>}
        {successMessage && <div style={{ color: 'green' }}>{successMessage}</div>}
      </div>
    </form>
  </div>

  )}
</div>
  )};
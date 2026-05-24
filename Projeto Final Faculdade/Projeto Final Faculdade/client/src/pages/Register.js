import React, { useState } from 'react';
import { BrowserRouter as Router, Route, Routes, Link } from 'react-router-dom';
import  './css/register.css';
import axios from "axios";


const Register = () => {
  // State to manage form fields and error/success messages
  const [formData, setFormData] = useState({
    name: '',
    email: '',
    password: '',
    nif: '',
    nic: '',
    sexo: '',
    telemovel: '',
    dataNascimento: '',
    morada: ''
  });

  const [errorMessage, setErrorMessage] = useState('');
  const [successMessage, setSuccessMessage] = useState('');

  const handleChange = (e) => {
    const { name, value } = e.target;
    setFormData(prevData => ({ ...prevData, [name]: value }));
  };

  // Function to validate form data before sending it
  const validateFormData = () => {
    if (!formData.name || !formData.email || !formData.password || !formData.nif || 
        !formData.nic || !formData.sexo || !formData.telemovel || !formData.dataNascimento || !formData.morada) {
      setErrorMessage('Todos os campos são obrigatórios');
      return false;
    }
    if (formData.password !== formData.confirmarPassword) {
      setErrorMessage('As senhas não coincidem');
      return false;
    }
    // Additional validations can go here (e.g., regex for phone number, email format)
    return true;
  };

  const handleSubmit = async (e) => {
    e.preventDefault();

    // Validate the form data before sending the request
    if (!validateFormData()) {
      return;
    }

    try {
      // Log the data being sent for debugging
      console.log('Sending the following data to the backend:', formData);
      // https://techcycle.me/api/register <----- TO SEND TO LOADBALANCER
      const response = await axios.post('http://localhost:4000/api/register', formData);
      
      // Log the response for debugging
      console.log('Response from the backend:', response);

      if (response.data?.message) {
        setSuccessMessage(response.data.message);
        setErrorMessage('');  // Clear any previous error
      } else {
        // Handle unexpected response format
        setErrorMessage('Resposta inesperada do servidor');
        setSuccessMessage('');
      }

    } catch (error) {
      console.error('Error during registration:', error);

      // Detailed error handling
      if (error.response) {
        // Handle response errors
        console.log('Response error:', error.response);
        setErrorMessage(error.response?.data?.message || 'Erro ao registrar. Tente novamente!');
      } else if (error.request) {
        // Handle cases where no response was received
        console.log('No response received:', error.request);
        setErrorMessage('Erro ao conectar com o servidor. Tente novamente!');
      } else {
        // Handle other types of errors
        console.log('Error setting up request:', error.message);
        setErrorMessage('Erro ao configurar a requisição. Tente novamente!');
      }

      setSuccessMessage('');  // Clear any previous success message
    }
  };

    return (


    <>


            {/* Registration Page */}
            <div className="register-container">
                <h2>Registo</h2>

                <form onSubmit={handleSubmit}>
                    <div className="form-group">
                        <label htmlFor="nif">NIF:</label>
                        <input
                            type="number"
                            className="input-box"
                            id="nif"
                            name="nif"
                            value={formData.nif}
                            onChange={handleChange}
                            placeholder="Numero de Identificação Fiscal"
                            minLength="9"
                            maxLength="9"
                            pattern="\d{9}"
                            required
                            title="O NIF deve conter exatamente 9 números"
                        />
                    </div>

                    <div className="form-group">
                        <label htmlFor="nic">NIC:</label>
                        <input
                            type="number"
                            className="input-box"
                            id="nic"
                            name="nic"
                            value={formData.nic}
                            onChange={handleChange}
                            placeholder="Numero de Identificação Civil"
                            minLength="8"
                            maxLength="8"
                            pattern="\d{8}"
                            required
                            title="O NIC deve conter exatamente 8 números"
                        />
                    </div>

                    <div className="form-group">
                        <label htmlFor="nome">Nome:</label>
                        <input
                            type="text"
                            className="input-box"
                            id="nome"
                            name="name"
                            value={formData.name}
                            onChange={handleChange}
                            placeholder="Nome"
                            required
                        />
                    </div>

                    <div className="form-group">
                        <label htmlFor="sexo">Sexo:</label>
                        <select
                            id="sexo"
                            name="sexo"
                            className="input-box"
                            value={formData.sexo}
                            onChange={handleChange}
                        >
                            <option value="" disabled>Selecionar</option>
                            <option value="masculino">Masculino</option>
                            <option value="feminino">Feminino</option>
                            <option value="Outro">Outro</option>
                        </select>
                    </div>

                    <div className="form-group">
                        <label htmlFor="telemovel">Telemóvel:</label>
                        <input
                            type="tel"
                            className="input-box"
                            id="telemovel"
                            name="telemovel"
                            value={formData.telemovel}
                            onChange={handleChange}
                            placeholder="Numero de Telemovel"
                            required
                        />
                    </div>

                    <div className="form-group">
                        <label htmlFor="email">Email:</label>
                        <input
                            type="email"
                            className="input-box"
                            id="email"
                            name="email"
                            value={formData.email}
                            onChange={handleChange}
                            placeholder="Endereço de Email"
                            required
                        />
                    </div>

                    <div className="form-group">
                        <label htmlFor="dataNascimento">Data de Nascimento:</label>
                        <input
                            type="date"
                            className="input-box"
                            id="dataNascimento"
                            name="dataNascimento"
                            value={formData.dataNascimento}
                            onChange={handleChange}
                            required
                        />
                    </div>

                    <div className="form-group">
                        <label htmlFor="morada">Morada:</label>
                        <input
                            type="text"
                            className="input-box"
                            id="morada"
                            name="morada"
                            value={formData.morada}
                            onChange={handleChange}
                            placeholder="Morada"
                            required
                        />
                    </div>

                    <div className="form-group">
                        <label htmlFor="password">Password:</label>
                        <input
                            type="password"
                            className="input-box"
                            id="password"
                            name="password"
                            value={formData.password}
                            onChange={handleChange}
                            placeholder="Password"
                            required
                        />
                    </div>

                    <div className="form-group">
                        <label htmlFor="confirmarPassword">Confirmar Password:</label>
                        <input
                            type="password"
                            className="input-box"
                            id="confirmarPassword"
                            name="confirmarPassword"
                            value={formData.confirmarPassword}
                            onChange={handleChange}
                            placeholder="Confirmar Password"
                            required
                        />
                    </div>

                    <div className="button-container">
                        <button type="submit" className="register-btn">Registar</button>
                    </div>
                    <div className="server-message-container">
                        {errorMessage && <div style={{ color: 'red' }}>{errorMessage}</div>}
                        {successMessage && <div style={{ color: 'green' }}>{successMessage}</div>}
                    </div>
                </form>
            </div>
        </>
    );
};

export default Register;
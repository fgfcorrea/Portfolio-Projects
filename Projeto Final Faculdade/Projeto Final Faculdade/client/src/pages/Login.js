import React, { useState } from 'react';
import Header from "./header";
import { BrowserRouter as Router, Route, Routes, Link } from 'react-router-dom';
import { useNavigate} from 'react-router-dom';
import axios from 'axios';
import  './css/login.css';

function Login({ setUser }) {
  const [email, setEmail] = useState('');
  const [password, setPassword] = useState('');
  const [error, setError] = useState('');
  const navigate = useNavigate();

  const handleLogin = async (e) => {
    e.preventDefault();

    try { 
      // https://techcycle.me/api/login  <----- TO SEND TO LOADBALANCER
      //'http://localhost:4000/api/login'
      const response = await axios.post('http://localhost:4000/api/login', {
        email,
        password,
      });

      const { token, user } = response.data; 
      localStorage.setItem('token', token); // Save token
      localStorage.setItem('user', JSON.stringify(user));

      setUser(user);

      navigate('/'); // Redirect on successful login
    } catch (err) {
      if (err.response) {
        setError(err.response.data.message || 'Erro ao fazer login');
      } else {
        setError('Erro no servidor. Tente novamente.');
      }
    }
  };

  return (
    <>
    {/* Login Form */}
    <div className="login-container p-4 mt-4 text-center">
      <h2>Login</h2>
      <form onSubmit={handleLogin} className="mb-3">
        <input
          type="email"
          className="login-input-box form-control mb-2"
          value={email}
          onChange={(e) => setEmail(e.target.value)}
          placeholder="Email"
          required
        />
        <input
          type="password"
          className="login-input-box form-control mb-2"
          value={password}
          onChange={(e) => setPassword(e.target.value)}
          placeholder="Senha"
          required
        />
        <button type="submit" className="login-btn btn btn-primary w-100 mb-2">Entrar</button>
        {error && <p className="error-message text-danger">{error}</p>}
      </form>
      <Link className="register-link d-block" to="/register">
        Não tem conta? Registe-se aqui!
      </Link>
    </div>
  </>
);
};



export default Login;
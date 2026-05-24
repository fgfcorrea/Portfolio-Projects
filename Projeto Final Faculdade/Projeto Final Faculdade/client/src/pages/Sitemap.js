import React from 'react';
import { Link } from 'react-router-dom';
import '../App.css';

function Sitemap() {
  return (
    <div className="page-container">
      <h1>Mapa do Site</h1>
      <div className="page-content">
        <div className="sitemap-section">
          <h2>Páginas Principais</h2>
          <ul className="sitemap-list">
            <li><Link to="/">Página Inicial</Link></li>
            <li><Link to="/about">Sobre Nós</Link></li>
            <li><Link to="/products">Produtos</Link></li>
            <li><Link to="/contact">Contacto</Link></li>
          </ul>
        </div>
        
        <div className="sitemap-section">
          <h2>Categorias de Produtos</h2>
          <ul className="sitemap-list">
            <li><Link to="/category1">Categoria 1</Link></li>
            <li><Link to="/category2">Categoria 2</Link></li>
            <li><Link to="/category3">Categoria 3</Link></li>
          </ul>
        </div>
        
        <div className="sitemap-section">
          <h2>Informações para o Cliente</h2>
          <ul className="sitemap-list">
            <li><Link to="/customer-service">Apoio ao Cliente</Link></li>
            <li><Link to="/terms">Termos e Condições</Link></li>
            <li><Link to="/privacy">Política de Privacidade</Link></li>
            <li><Link to="/delivery">Informações de Entrega</Link></li>
          </ul>
        </div>
        
        <div className="sitemap-section">
          <h2>Conta</h2>
          <ul className="sitemap-list">
            <li><Link to="/login">Iniciar Sessão</Link></li>
            <li><Link to="/register">Registar</Link></li>
            <li><Link to="/account">A Minha Conta</Link></li>
            <li><Link to="/orders">Histórico de Encomendas</Link></li>
          </ul>
        </div>
      </div>
    </div>
  );
}

export default Sitemap;
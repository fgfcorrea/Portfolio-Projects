import React, { useEffect, useState } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import SideCart from './sidecart';
import { useCart } from '../contexts/cartContext';  // Import the cart context hook

export default function Header({ user, setUser }) {
  const navigate = useNavigate();
  const [cartOpen, setCartOpen] = useState(false);

  // Get cart and setCart from CartContext
  const { cart, setCart } = useCart();

  useEffect(() => {
    const storedUser = localStorage.getItem('user');
    if (storedUser) {
      setUser(JSON.parse(storedUser));
    }
  }, [setUser]);

  const handleLogout = () => {
    localStorage.removeItem('user');
    localStorage.removeItem('token');
    setUser(null);
    navigate('/');
  };

  return (
    <>
      {/* Start Main Top */}
      <div className="main-top">
        <div className="container-fluid">
          <div className="row">
            <div className="col-lg-6 col-md-6 col-sm-12 col-xs-12"></div>
            <div className="col-lg-6 col-md-6 col-sm-12 col-xs-12">
              {user ? (
                <div className="d-flex justify-content-end align-items-center gap-3">
                  <span className="text-white">Olá, {user.nome}</span>
                  <Link className="btn hvr-hover text-white" to="/profile">Perfil</Link>
                  {user.numFuncionario && (
                    <Link className="btn hvr-hover text-white" to="/worker_page">Trabalhador</Link>
                  )}
                  <button onClick={handleLogout} className="btn btn-danger btn-sm">Logout</button>
                </div>
              ) : (
                <div className="custom-select-box">
                  <Link id="basic" className="btn hvr-hover text-white" to="/login">Login</Link>
                </div>
              )}
              <div className="our-link">
                <ul>
                  <li><Link to="/worker_page">Minha Conta</Link></li>
                  <li><a href="/location">Onde Estamos</a></li>
                  <li><a href="/contact">Contacta-nos</a></li>
                </ul>
              </div>
            </div>
          </div>
        </div>
      </div>

      {/* Start Navigation */}
      <header className="main-header">
        <nav className="navbar navbar-expand-lg navbar-light bg-light navbar-default bootsnav">
          <div className="container">
            <div className="navbar-header">
              <button className="navbar-toggler" type="button" data-toggle="collapse" data-target="#navbar-menu">
                <i className="fa fa-bars"></i>
              </button>
              <Link className="navbar-brand" to="/"><img src="images/logo.png" className="logo" alt="Logo" /></Link>
            </div>

            <div className="collapse navbar-collapse" id="navbar-menu">
              <ul className="nav navbar-nav ml-auto" data-in="fadeInDown" data-out="fadeOutUp">
                <li className="nav-item active"><Link className="nav-link" to="/">Home</Link></li>
                <li className="nav-item"><Link className="nav-link" to="/about">Sobre nós</Link></li>
                <li className="nav-item"><Link className="nav-link" to="/products_list">Produtos</Link></li>
              </ul>
            </div>

            <div className="attr-nav">
              <ul>
                <li className="search"><a href="#"><i className="fa fa-search"></i></a></li>
                <li className="side-menu">
                  <a onClick={() => setCartOpen(true)} style={{ cursor: 'pointer' }}>
                    <i className="fa fa-shopping-bag"></i>
                    <span className="badge">{cart.length}</span>
                  </a>
                </li>
              </ul>
            </div>
          </div>
        </nav>
      </header>

      {/* Top Search */}
      <div className="top-search">
        <div className="container">
          <div className="input-group">
            <span className="input-group-addon"><i className="fa fa-search"></i></span>
            <input type="text" className="form-control" placeholder="Search" />
            <span className="input-group-addon close-search"><i className="fa fa-times"></i></span>
          </div>
        </div>
      </div>

      {/* Side Cart */}
      <SideCart
        cartItems={cart}
        isOpen={cartOpen}
        onClose={() => setCartOpen(false)}
        setCart={setCart} // Allow SideCart to update cart if needed
      />
    </>
  );
}

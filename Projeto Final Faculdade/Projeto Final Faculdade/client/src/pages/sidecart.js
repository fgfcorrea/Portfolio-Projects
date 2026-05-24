import React, { useEffect, useRef, useState } from 'react';
import { Link } from 'react-router-dom';
import './css/sidecart.css';
import { useCart } from '../contexts/cartContext'; // import your cart context hook

const SideCart = ({ isOpen, onClose }) => {
  const { cart } = useCart(); // get cart from context
  const total = cart.reduce((sum, item) => {
    const price = item.listingId?.sellingPrice ?? 0;
    return sum + price * item.quantity;
  }, 0);

  const cartRef = useRef();
  const [shouldRender, setShouldRender] = useState(false);
  const [isVisible, setIsVisible] = useState(false);

  useEffect(() => {
    if (isOpen) {
      setShouldRender(true);
      setTimeout(() => setIsVisible(true), 10);
    } else {
      setIsVisible(false);
      const timeoutId = setTimeout(() => setShouldRender(false), 300);
      return () => clearTimeout(timeoutId);
    }
  }, [isOpen]);

  useEffect(() => {
    if (!shouldRender) return;

    const handleClickOutside = (event) => {
      if (cartRef.current && !cartRef.current.contains(event.target)) {
        onClose();
      }
    };

    document.addEventListener('mousedown', handleClickOutside);
    return () => document.removeEventListener('mousedown', handleClickOutside);
  }, [shouldRender, onClose]);

  if (!shouldRender) return null;

return (
  <div className={`side-cart-backdrop ${isVisible ? 'visible' : ''}`}>
    <div className={`side-cart ${isVisible ? 'open' : ''}`} ref={cartRef}>
      <button className="close-btn" onClick={onClose} aria-label="Close">&times;</button>
      <h4>Your Cart</h4>
      <ul className="cart-items">
        {cart.length === 0 && <li>Your cart is empty</li>}
        {cart.map((item) => {
          const listing = item.listingId || {};
          const product = listing.productId || {};
          const price = listing.sellingPrice ?? 0;
          return (
            <li key={listing._id}>
              {product.fotoProduto ? (
                <img
                  src={`http://localhost:4000/imagens/${product.fotoProduto}`}
                  alt={product.marca + ' ' + product.modelo}
                  style={{ width: 50, height: 50, objectFit: 'cover' }}
                />
              ) : (
                <div style={{ width: 50, height: 50, backgroundColor: '#ccc' }} />
              )}
              <div className="item-info">
                <h5>{product.marca} {product.modelo}</h5>
                <span>{item.quantity}x – €{price.toFixed(2)}</span>
              </div>
            </li>
          );
        })}
      </ul>
      <div className="cart-footer">
        <span className="total">Total: €{total.toFixed(2)}</span>
        <Link to="/checkout" className="view-cart-btn" onClick={onClose}>View Cart</Link>
      </div>
    </div>
  </div>
);

};

export default SideCart;

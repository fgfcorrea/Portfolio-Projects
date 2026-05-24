import React, { useEffect, useState } from 'react';
import { useParams,useNavigate } from 'react-router-dom';
import { useCart } from '../contexts/cartContext';
import Slider from 'react-slick';
import axios from 'axios';
import 'bootstrap/dist/css/bootstrap.min.css';
import 'slick-carousel/slick/slick.css';
import 'slick-carousel/slick/slick-theme.css';

const ProductDetails = () => {
  const { id } = useParams();
  const { refreshCart } = useCart();
  const navigate = useNavigate();

  const [product, setProduct] = useState(null);
  const [featuredProducts, setFeaturedProducts] = useState([]);
  const [secondHandUnits, setSecondHandUnits] = useState([]);
  const [isInterested, setIsInterested] = useState(false);
  const [dropdownOpen, setDropdownOpen] = useState(false);
  const [error, setError] = useState('');
  const [loading, setLoading] = useState(true);

  const toggleDropdown = () => setDropdownOpen(!dropdownOpen);




  const featuredSliderSettings = {
    dots: false,
    infinite: true,
    speed: 500,
    slidesToShow: 4,
    slidesToScroll: 1,
    arrows: true,
    responsive: [
      { breakpoint: 992, settings: { slidesToShow: 2 } },
      { breakpoint: 576, settings: { slidesToShow: 1 } },
    ],
  };

useEffect(() => {
  //http://localhost:4000/ -> para todos (local)
  const fetchProduct = async () => {
    try {
      const response = await axios.get('http://localhost:4000/api/getProductById', {
        params: { productId: id },
      });
      setProduct(response.data);
    } catch (err) {
      console.error('Erro ao carregar detalhes do produto:', err);
      setError('Erro ao carregar detalhes do produto.');
    } finally {
      setLoading(false);
    }
  };

  const fetchFeaturedProducts = async () => {
    try {
      const response = await axios.get('http://localhost:4000/api/getAllProductsInCatalogue');
      const filtered = response.data.filter((p) => p._id !== id);
      setFeaturedProducts(filtered);
    } catch (err) {
      console.error('Erro ao buscar produtos em destaque:', err);
    }
  };

  const fetchSecondHandUnits = async () => {
    try {
      const response = await axios.get('http://localhost:4000/api/getProductListingsByProductId', {
        params: { productId: id },
      });
      setSecondHandUnits(response.data);
    } catch (err) {
      console.warn('Nenhuma unidade disponível ou erro ao buscar:', err);
    }
  };

  fetchProduct();
  fetchFeaturedProducts();
  fetchSecondHandUnits();
}, [id]); // Depend on `id`

const handleInterested = async () => {
  try {
    const token = localStorage.getItem('token');
    if (!token) {
      alert('Você precisa estar logado para adicionar aos favoritos.');
      return;
    }
    //'http://localhost:4000/api/interested'
    const response = await axios.put(
      'http://localhost:4000/api/interested',
      null,
      {
        params: { productId: id },
        headers: {
          Authorization: `Bearer ${token}`,
        }
      }
    );

    if (response.data.success) {
      setIsInterested(true);
      alert(response.data.message);

      // Atualiza o localStorage com o novo objeto de usuário retornado
      if (response.data.updatedUser) {
        localStorage.setItem('user', JSON.stringify(response.data.updatedUser));
      }
    } else {
      alert(response.data.message);
    }
  } catch (err) {
    console.error('Erro ao adicionar produto aos favoritos:', err);
    alert('Ocorreu um erro ao adicionar o produto aos favoritos.');
  }

};

const handleBuyProduct = async (listingId) => {
  try {
    const token = localStorage.getItem('token');
    if (!token) {
      alert('Você precisa estar logado para adicionar ao carrinho.');
      return;
    }
    const response = await axios.post(
      'http://localhost:4000/api/buyProduct',
      null,
      {
        params: { listingId },
        headers: {
          Authorization: `Bearer ${token}`
        }
      }
    );

    if (response.data.success) {
      alert('Produto adicionado ao carrinho!');

  

      // <-- HERE: refresh cart state globally
      refreshCart();
    } else {
      alert(response.data.message);
    }
  } catch (err) {
    console.error('Erro ao adicionar produto ao carrinho:', err);
    alert('Erro ao adicionar ao carrinho.');
  }
};
  if (loading) return <div className="text-center my-5">Carregando...</div>;
  if (error) return <div className="text-danger text-center my-5">{error}</div>;
  if (!product) return <div className="text-center my-5">Produto não encontrado.</div>;

  const productImages = [`${product.marca.trim()}${product.modelo.trim()}.jpg`];

  return (
    <div className="shop-detail-box-main">
      <div className="container">
        <div className="row">
          {/* Product Images */}
          <div className="col-xl-5 col-lg-5 col-md-6">
            <img
              className="d-block w-100"
              src={`http://localhost:4000/imagens/${product.fotoProduto}`} // Assuming the image is named based on marca and modelo
              alt={`${product.marca} ${product.modelo}`}
              onError={(e) => e.target.src = '/images/default.jpg'} // Fallback image in case of error
            />
          </div>

          {/* Product Info */}
          <div className="col-xl-7 col-lg-7 col-md-6">
            <h1>{product.tipo}</h1>
            <div className="single-product-details">
              <h2>{product.marca} {product.modelo}</h2>
              <h4>Ano: {product.anoLancamento}</h4>
              <h5>Preço do mercado: {product.preco}€</h5>
              <h4>Descrição curta:</h4>
              <p>{product.descricao || 'Sem descrição disponível.'}</p>
              <div className="price-box-bar">
                <div className="cart-and-bay-btn">
              
                </div>
              </div>
              <div className="add-to-btn">
                <div className="add-comp">
                  <button
  className={`btn hvr-hover ${isInterested ? 'btn-secondary' : 'btn-primary'}`}
  onClick={handleInterested}
  disabled={isInterested}
>
  <i className="fas fa-heart"></i>
  {isInterested ? ' Adicionado aos Favoritos' : ' Adicionar aos Favoritos'}
</button>
                </div>
                <div className="share-bar">
                  {['facebook', 'google-plus', 'twitter', 'pinterest-p', 'whatsapp'].map(platform => (
                    <a key={platform} className="btn hvr-hover" href="#"><i className={`fab fa-${platform}`}></i></a>
                  ))}
                </div>
              </div>
            </div>
          </div>
        </div>

        {/* Second-hand units */}
        <div className="row my-4">
          <div className="col-lg-12">
            <div
              className="available-units-bar d-flex justify-content-between align-items-center"
              style={{
                cursor: 'pointer',
                backgroundColor: '#f1f1f1',
                padding: '10px 20px',
                borderRadius: '5px',
                border: '1px solid #ddd',
              }}
              onClick={toggleDropdown}
            >
              <span className="font-weight-bold">Unidades ({secondHandUnits.length})</span>
              <i className={`fas fa-chevron-${dropdownOpen ? 'up' : 'down'}`}></i>
            </div>
            {dropdownOpen && (
              <div className="available-units-info mt-3">
                {secondHandUnits.length > 0 ? (
                  secondHandUnits.map((unit) => (
                    <div key={unit._id} className="mb-3 p-3 border rounded">
                      <p><strong>Preço:</strong> {unit.sellingPrice}€</p>
                      <p><strong>Condição:</strong> {unit.condition}</p>
                      <p><strong>Estado:</strong> {unit.status}</p>
                      <p><strong>Defeitos:</strong> {unit.notes || 'Nenhum defeito descrito'}</p>
                      <p><strong>Data listada:</strong> {unit.dateListed}</p>
                      <button
  className="btn btn-success"
  onClick={() => handleBuyProduct(unit._id)}
  disabled={unit.status !== 'available'}
>
  {unit.status === 'available' ? 'Adicionar ao Carrinho' : 'Indisponível'}
</button>
                    </div>
                  ))
                ) : (
                  <p className="text-muted">Nenhuma unidade disponível.</p>
                )}
              </div>
            )}
          </div>
        </div>

{/* Featured products */}
<div className="row my-5">
  <div className="col-lg-12">
    <div className="title-all text-center">
      <h1>Produtos em Destaque</h1>
      <p>Veja também outros produtos disponíveis no catálogo</p>
    </div>
    <Slider {...featuredSliderSettings}>
      {featuredProducts.map((fp) => (
        <div key={fp._id} style={{ margin: '0 10px' }}>
          <div
            className="card h-100 shadow product-card"
            onClick={() => navigate(`/product_page/${fp._id}`)}
            style={{ cursor: 'pointer' }}
          >
            <img
              src={`http://localhost:4000/imagens/${fp.fotoProduto}`}
              className="card-img-top"
              alt={fp.modelo}
              style={{ objectFit: 'cover', height: '200px' }}
            />
            <div className="card-body">
              <h5 className="card-title">{fp.tipo}</h5>
              <h6 className="card-subtitle mb-2 text-muted">{fp.marca} {fp.modelo}</h6>
              <p className="card-text">
                <strong>Preço:</strong> {fp.preco}€<br />
                <strong>Ano:</strong> {fp.anoLancamento || 'N/A'}
              </p>
            </div>
          </div>
        </div>
      ))}
    </Slider>
  </div>
</div>
      </div>
    </div>
  );
};

export default ProductDetails;
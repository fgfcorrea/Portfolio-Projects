import React, { useState, useEffect } from "react";
import Slider from "react-slick";
import { useNavigate } from "react-router-dom";
import Isotope from "isotope-layout";
import axios from 'axios';
import RangeSlider from "react-range-slider-input";
import "react-range-slider-input/dist/style.css";
import "slick-carousel/slick/slick.css";
import "slick-carousel/slick/slick-theme.css";

export default function HomePage() {
  return (
    <>
      <MainSlider />
      <Categories />
      <Products />
      <InstagramFeed />
    </>
  );
}

// MainSlider Component
function MainSlider() {
  const slides = [
    { src: "images/banner-01.jpg", align: "text-left" },
    { src: "images/banner-02.jpg", align: "text-center" },
    { src: "images/banner-03.jpg", align: "text-right" },
  ];

  const settings = {
    dots: true,
    infinite: true,
    speed: 500,
    slidesToShow: 1,
    slidesToScroll: 1,
    arrows: true,
    autoplay: true,
    autoplaySpeed: 3000,
  };

  return (
    <div className="cover-slides" style={{ position: "relative" }}>
      <Slider {...settings}>
        {slides.map((slide, idx) => (
          <div key={idx} className={slide.align}>
            <img src={slide.src} alt="" className="w-100" />
          </div>
        ))}
      </Slider>

      {/* Fixed content in front of the slider */}
      <div className="slider-content" style={sliderContentStyle}>
        <h1 className="m-b-20" ><strong>TechCycle</strong></h1>
        <p className="m-b-40">Reciclar, Reparar, Reutilizar</p>
        <p><a className="btn hvr-hover" href="#">Começar</a></p>
        
      </div>
    </div>
  );
}

// Add custom styles to position the content in front of the slider
const sliderContentStyle = {
  position: "absolute",
  top: "50%",
  left: "50%",
  transform: "translate(-50%, -50%)",
  textAlign: "center",
  color: "#007bff !important" , // Ensures text is visible on top of images
};
function Categories() {
  const categories = [
    ["images/t-shirts-img.jpg", "Telemovies"],
    ["images/shirt-img.jpg", "Computadores"],
    ["images/wallet-img.jpg", "Eletrodomesticos"],
    ["images/women-bag-img.jpg", "Fotografia"],
    ["images/shoes-img.jpg", "Gaming"],
    ["images/women-shoes-img.jpg", "Acessorios"],
  ];

  return (
    <div className="categories-shop">
      <div className="container">
        <div className="row">
          {categories.map(([img, label], i) => (
            <div key={i} className="col-lg-4 col-md-4 col-sm-12 col-xs-12">
              <div className="shop-cat-box">
                <img className="img-fluid" src={img} alt={label} />
                <a className="btn hvr-hover" href="#">{label}</a>
              </div>
            </div>
          ))}
        </div>
      </div>
    </div>
  );
}

function Products() {
  const [items, setItems] = useState([]);
  const [filterKey, setFilterKey] = useState("*");

  useEffect(() => {
    // Fetch products from backend API
    const fetchProducts = async () => {
      try {
        const response = await axios.get(
          "http://localhost:4000/api/getAllProductsInCatalogue"
        );
        setItems(response.data);
      } catch (err) {
        console.error("Erro ao carregar produtos:", err);
      }
    };

    fetchProducts();
  }, []);

  useEffect(() => {
    if (items.length === 0) return; // wait for items

    const iso = new Isotope(".special-list", {
      itemSelector: ".special-grid",
    });
    filterKey === "*" ? iso.arrange({ filter: "*" }) : iso.arrange({ filter: `.${filterKey}` });
    return () => iso.destroy();
  }, [filterKey, items]);

  return (
    <div className="products-box" style={{ marginBottom: "50px" }}>
      <div className="container">
        <div className="row">
          <div className="col-lg-12 text-center">
            <h1>Produtos em Destaque</h1>
            <div className="special-menu mb-4">
              <div className="button-group filter-button-group">
                <button
                  className={filterKey === "*" ? "active" : ""}
                  onClick={() => setFilterKey("*")}
                >
                  All
                </button>
                <button
                  className={filterKey === "top-featured" ? "active" : ""}
                  onClick={() => setFilterKey("top-featured")}
                >
                  Novos
                </button>
                <button
                  className={filterKey === "best-seller" ? "active" : ""}
                  onClick={() => setFilterKey("best-seller")}
                >
                  Populares
                </button>
              </div>
            </div>
          </div>
        </div>

        <div className="row special-list">
          {items
            .slice(0, 4)
            .map((product) => (
              <div
                key={product._id}
                className={`col-6 col-md-4 col-lg-3 mb-4 special-grid ${
                  product.type || ""
                }`}
              >
                <div
                  className="card h-100 shadow product-card"
                  style={{ cursor: "pointer" }}
                >
                  <img
                    src={`http://localhost:4000/imagens/${product.fotoProduto}`}
                    className="card-img-top"
                    alt={product.modelo}
                  />
                  <div className="card-body">
                    <h5 className="card-title">{product.tipo}</h5>
                    <h6 className="card-subtitle mb-2 text-muted">
                      {product.marca} {product.modelo}
                    </h6>
                    <p className="card-text">
                      <strong>Preço:</strong> {product.preco}€
                      <br />
                      <strong>Ano:</strong> {product.anoLancamento}
                    </p>
                  </div>
                </div>
              </div>
            ))}
        </div>
      </div>
    </div>
  );
}



function InstagramFeed() {
  const imgs = Array.from({ length: 10 }, (_, i) => `images/instagram-img-0${(i % 9) + 1}.jpg`);

  const settings = {
    infinite: true,
    slidesToShow: 6,
    slidesToScroll: 1,
    autoplay: true,
    autoplaySpeed: 2500,
    arrows: false,
    responsive: [
      {
        breakpoint: 1024,
        settings: { slidesToShow: 4 },
      },
      {
        breakpoint: 768,
        settings: { slidesToShow: 3 },
      },
      {
        breakpoint: 480,
        settings: { slidesToShow: 2 },
      },
    ],
  };

  return (
    <div className="instagram-box">
      <Slider className="main-instagram" {...settings}>
        {imgs.map((img, i) => (
          <div key={i} className="item">
            <div className="ins-inner-box">
              <img src={img} alt={`instagram-${i}`} />
              <div className="hov-in">
                <a href="#"><i className="fab fa-instagram" /></a>
              </div>
            </div>
          </div>
        ))}
      </Slider>
    </div>
  );
}
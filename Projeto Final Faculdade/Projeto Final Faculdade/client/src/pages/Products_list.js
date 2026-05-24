import React, { useEffect, useState } from 'react';
import { useNavigate } from 'react-router-dom';
import axios from 'axios';
import Slider from 'rc-slider';
import 'rc-slider/assets/index.css';
import './css/catalogue.css';

const Catalogue = () => {
  const [products, setProducts] = useState([]);
  const [allProducts, setAllProducts] = useState([]);
  const [filters, setFilters] = useState({ 
    categorias: [], 
    subcategorias: [],
    tipos: [], 
    marcas: [] 
  });
  const [selectedCategories, setSelectedCategories] = useState([]);
  const [selectedSubcategories, setSelectedSubcategories] = useState([]);
  const [selectedTypes, setSelectedTypes] = useState([]);
  const [selectedBrands, setSelectedBrands] = useState([]);
  const [selectedStores, setSelectedStores] = useState([]);
  const [query, setQuery] = useState('');
  const [error, setError] = useState('');
  const [user, setUser] = useState(null);
  const [minPrice, setMinPrice] = useState(0);
  const [maxPrice, setMaxPrice] = useState(1000);
  const [priceRange, setPriceRange] = useState([0, 1000]);
  const [sortOption, setSortOption] = useState('');
  const [stores, setStores] = useState([]);

  const navigate = useNavigate();

  useEffect(() => {
    const storedUser = localStorage.getItem('user');
    if (storedUser) {
      setUser(JSON.parse(storedUser));
    }
    fetchAllProducts();
    fetchStores();
  }, []);

  useEffect(() => {
    applyFilters();
  }, [selectedCategories, selectedSubcategories, selectedTypes, selectedBrands, selectedStores, priceRange, allProducts, sortOption]);

  const fetchAllProducts = async () => {
    try {
      const response = await axios.get('http://localhost:4000/api/getAllProductsInCatalogue');
      const products = response.data;

      setAllProducts(products);

      if (products.length > 0) {
        const prices = products.map(p => p.preco);
        const minP = Math.min(...prices);
        const maxP = Math.max(...prices);
        setMinPrice(minP);
        setMaxPrice(maxP);
        setPriceRange([minP, maxP]);
      } else {
        setMinPrice(0);
        setMaxPrice(1000);
        setPriceRange([0, 1000]);
      }

      // Extract hierarchical categories
      setFilters({
        categorias: Array.from(new Set(products.filter(p => p.categoria).map(p => p.categoria))),
        subcategorias: Array.from(new Set(products.filter(p => p.subcategoria).map(p => p.subcategoria))),
        tipos: Array.from(new Set(products.map(p => p.tipo))),
        marcas: Array.from(new Set(products.map(p => p.marca))),
      });

      setProducts(products);
      setError('');
    } catch (err) {
      console.error(err);
      setError('Failed to load products');
    }
  };

  const fetchStores = async () => {
    try {
      const response = await axios.get('http://localhost:4000/api/getAllStores');
      setStores(response.data.stores || []);
    } catch (err) {
      console.error('Error fetching stores:', err);
    }
  };

  const handleSearch = async (e) => {
    e.preventDefault();
    if (!query.trim()) {
      fetchAllProducts();
      return;
    }

    try {
      const response = await axios.get(`http://localhost:4000/search?query=${encodeURIComponent(query)}`);
      setAllProducts(response.data);
      setError('');
    } catch (err) {
      console.error('Search error:', err);
      setAllProducts([]);
      setError(err.response?.data?.message || 'Search failed');
    }
  };

  const toggleCategory = (category) => {
    setSelectedCategories(prev =>
      prev.includes(category) ? prev.filter(t => t !== category) : [...prev, category]
    );
    // Reset subcategories when main categories change
    setSelectedSubcategories([]);
  };

  const toggleSubcategory = (subcategory) => {
    setSelectedSubcategories(prev =>
      prev.includes(subcategory) ? prev.filter(t => t !== subcategory) : [...prev, subcategory]
    );
  };

  const toggleType = (tipo) => {
    setSelectedTypes(prev =>
      prev.includes(tipo) ? prev.filter(t => t !== tipo) : [...prev, tipo]
    );
  };

  const toggleBrand = (marca) => {
    setSelectedBrands(prev =>
      prev.includes(marca) ? prev.filter(m => m !== marca) : [...prev, marca]
    );
  };

  const toggleStore = (storeId) => {
    setSelectedStores(prev =>
      prev.includes(storeId) ? prev.filter(s => s !== storeId) : [...prev, storeId]
    );
  };

  // Filter subcategories based on selected categories
  const filteredSubcategories = selectedCategories.length === 0
    ? filters.subcategorias
    : Array.from(new Set(
        allProducts
          .filter(p => selectedCategories.includes(p.categoria))
          .map(p => p.subcategoria)
          .filter(Boolean)
      ));

  // Filter types based on selected subcategories or categories
  const filteredTypes = selectedSubcategories.length === 0
    ? (selectedCategories.length === 0 
        ? filters.tipos 
        : Array.from(new Set(
            allProducts
              .filter(p => selectedCategories.includes(p.categoria))
              .map(p => p.tipo)
          )))
    : Array.from(new Set(
        allProducts
          .filter(p => selectedSubcategories.includes(p.subcategoria))
          .map(p => p.tipo)
      ));

  // Filter brands based on selected types, subcategories, or categories
  const filteredBrands = selectedTypes.length === 0
    ? (selectedSubcategories.length === 0 
        ? (selectedCategories.length === 0
            ? filters.marcas
            : Array.from(new Set(
                allProducts
                  .filter(p => selectedCategories.includes(p.categoria))
                  .map(p => p.marca)
              )))
        : Array.from(new Set(
            allProducts
              .filter(p => selectedSubcategories.includes(p.subcategoria))
              .map(p => p.marca)
          )))
    : Array.from(new Set(
        allProducts
          .filter(p => selectedTypes.includes(p.tipo))
          .map(p => p.marca)
      ));

  const applyFilters = async () => {
    const [min, max] = priceRange;

    // Start with price filter
    let filtered = allProducts.filter(p => p.preco >= min && p.preco <= max);

    // Apply hierarchical category filters
    if (selectedCategories.length > 0) {
      filtered = filtered.filter(p => selectedCategories.includes(p.categoria));
    }

    if (selectedSubcategories.length > 0) {
      filtered = filtered.filter(p => p.subcategoria && selectedSubcategories.includes(p.subcategoria));
    }

    if (selectedTypes.length > 0) {
      filtered = filtered.filter(p => selectedTypes.includes(p.tipo));
    }

    if (selectedBrands.length > 0) {
      filtered = filtered.filter(p => selectedBrands.includes(p.marca));
    }

    // For store filtering, we need to fetch the product listings
    if (selectedStores.length > 0) {
      try {
        // Get product listings for the selected stores
        const listingsResponse = await axios.get('http://localhost:4000/api/getProductListingsByStores', {
          params: { storeIds: selectedStores.join(',') }
        });
        
        const storeListings = listingsResponse.data;
        
        // Extract product IDs from listings
        const productIdsInStores = Array.from(new Set(storeListings.map(listing => listing.productId)));
        
        // Filter products that exist in the selected stores
        filtered = filtered.filter(product => 
          productIdsInStores.includes(product._id)
        );
      } catch (err) {
        console.error('Error fetching store listings:', err);
      }
    }

    // Sorting
    if (sortOption === 'highToLow') {
      filtered.sort((a, b) => b.preco - a.preco);
    } else if (sortOption === 'lowToHigh') {
      filtered.sort((a, b) => a.preco - b.preco);
    }

    setProducts(filtered);
  };

  const handleProductClick = (id) => {
    navigate(`/product_page/${id}`);
  };

  return (
    <div className="container my-5">
      <div className="row">
        {/* Sidebar */}
        <div className="col-xl-3 col-lg-4 col-md-4 col-sm-12 mb-4">
          <div className="sidebar-shop-left">
            <div className="product-categori">
              {/* Search */}
              <div className="search-product">
                <form onSubmit={handleSearch}>
                  <input
                    className="form-control"
                    placeholder="Search here..."
                    type="text"
                    value={query}
                    onChange={(e) => setQuery(e.target.value)}
                  />
                  <button type="submit"><i className="fa fa-search"></i></button>
                </form>
              </div>

              {/* Main Categories */}
              <div className="filter-sidebar-left mt-4">
                <div className="title-left">
                  <h3>Categorias</h3>
                </div>
                <div className="list-group list-group-collapse list-group-sm list-group-tree">
                  {filters.categorias.map((categoria, index) => (
                    <button
                      key={index}
                      className={`list-group-item list-group-item-action ${selectedCategories.includes(categoria) ? 'active' : ''}`}
                      onClick={() => toggleCategory(categoria)}
                    >
                      {categoria}
                    </button>
                  ))}
                </div>
              </div>

              {/* Subcategories */}
              {selectedCategories.length > 0 && filteredSubcategories.length > 0 && (
                <div className="filter-sidebar-left mt-4">
                  <div className="title-left">
                    <h3>Subcategorias</h3>
                  </div>
                  <div className="list-group list-group-collapse list-group-sm list-group-tree">
                    {filteredSubcategories.map((subcategoria, index) => (
                      <button
                        key={index}
                        className={`list-group-item list-group-item-action ${selectedSubcategories.includes(subcategoria) ? 'active' : ''}`}
                        onClick={() => toggleSubcategory(subcategoria)}
                      >
                        {subcategoria}
                      </button>
                    ))}
                  </div>
                </div>
              )}

              {/* Types */}
              <div className="filter-sidebar-left mt-4">
                <div className="title-left">
                  <h3>Tipos</h3>
                </div>
                <div className="list-group list-group-collapse list-group-sm list-group-tree">
                  {filteredTypes.map((tipo, index) => (
                    <button
                      key={index}
                      className={`list-group-item list-group-item-action ${selectedTypes.includes(tipo) ? 'active' : ''}`}
                      onClick={() => toggleType(tipo)}
                    >
                      {tipo}
                    </button>
                  ))}
                </div>
              </div>

              {/* Price Filter */}
              <div className="filter-price-left mt-4">
                <div className="title-left">
                  <h3>Preço de mercado</h3>
                </div>
                <div className="price-box-slider">
                  <Slider
                    range
                    min={minPrice}
                    max={maxPrice}
                    step={10}
                    value={priceRange}
                    onChange={(value) => setPriceRange(value)}
                    onAfterChange={applyFilters}
                    trackStyle={[{ backgroundColor: '#007bff' }]}
                    handleStyle={[{ borderColor: '#007bff' }, { borderColor: '#007bff' }]}
                  />
                  <input
                    type="text"
                    readOnly
                    value={`€${priceRange[0]} - €${priceRange[1]}`}
                    style={{ border: 0, color: '#007bff', fontWeight: 'bold', marginTop: '10px' }}
                  />
                </div>
              </div>

              {/* Brand Filter */}
              <div className="filter-brand-left mt-4">
                <div className="title-left">
                  <h3>Marcas</h3>
                </div>
                <ul className="brand-box">
                  {filteredBrands.map((marca, index) => (
                    <li key={index}>
                      <div className="checkbox checkbox-danger">
                        <input
                          type="checkbox"
                          id={`brand-${index}`}
                          checked={selectedBrands.includes(marca)}
                          onChange={() => toggleBrand(marca)}
                        />
                        <label htmlFor={`brand-${index}`}>{marca}</label>
                      </div>
                    </li>
                  ))}
                </ul>
              </div>
            </div>
          </div>
        </div>

        {/* Product Catalogue */}
        <div className="col-xl-9 col-lg-8 col-md-8 col-sm-12">
          <h1 className="text-center mb-4">Product Catalogue</h1>
          <div className="product-item-filter row mb-4 align-items-center">
            <div className="col-12 col-sm-8 text-center text-sm-start">
              <div className="toolbar-sorter-right d-inline-block me-3">
                <span className="me-2">Organizar</span>
                <select
                  className="form-select d-inline-block w-auto"
                  value={sortOption}
                  onChange={e => setSortOption(e.target.value)}
                >
                  <option value="">Nada</option>
                  <option value="highToLow">Maior Preço → Menor Preço</option>
                  <option value="lowToHigh">Menor Preço → Maior Preço</option>
                </select>
              </div>
              <p className="d-inline-block mb-0">Mostrar {products.length} resultados</p>
            </div>
            <div className="col-12 col-sm-4 text-center text-sm-end">
              <ul className="nav nav-tabs justify-content-end">
                <li className="nav-item">
                  <a className="nav-link active" href="#grid-view">
                    <i className="fa fa-th"></i>
                  </a>
                </li>
              </ul>
            </div>
          </div>

          {error && <p className="text-danger text-center">{error}</p>}

          <div className="row">
            {products.map((product) => (
              <div key={product._id} className="col-md-6 col-lg-4 mb-4">
                <div
                  className="card h-100 shadow product-card"
                  onClick={() => handleProductClick(product._id)}
                  style={{ cursor: 'pointer' }}
                >
                  <img
                    src={`http://localhost:4000/imagens/${product.fotoProduto}`}
                    className="card-img-top"
                    alt={product.modelo}
                  />
                  <div className="card-body">
                    <h5 className="card-title">{product.tipo}</h5>
                    <h6 className="card-subtitle mb-2 text-muted">{product.marca} {product.modelo}</h6>
                    <p className="card-text">
                      <strong>Preço:</strong> {product.preco}€<br />
                      <strong>Ano:</strong> {product.anoLancamento}<br />
                      {product.categoria && <><strong>Categoria:</strong> {product.categoria}<br /></>}
                      {product.subcategoria && <><strong>Subcategoria:</strong> {product.subcategoria}<br /></>}
                    </p>
                    {user?.numFuncionario && (
                      <button
                        className="btn btn-sm btn-primary"
                        onClick={(e) => {
                          e.stopPropagation();
                          navigate(`/edit_product/${product._id}`);
                        }}
                      >
                        Edit
                      </button>
                    )}
                  </div>
                </div>
              </div>
            ))}
            {products.length === 0 && !error && (
              <div className="col-12 text-center">
                <p>No products found.</p>
              </div>
            )}
          </div>
        </div>
      </div>
    </div>
  );
};

export default Catalogue;
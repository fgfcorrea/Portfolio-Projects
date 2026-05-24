import React from 'react';
import { Link } from 'react-router-dom';

export default function Workerpage() {
    const categories = [
        ["images/workerpage_adicionarProduto.jpg", "Adicionar/Remover Produto","/add_product"],
        ["images/workerpage_adicionarTrabalhador.jpg", "Adicionar Trabalhador","/add_worker"],
        ["images/workerpage_adicionarLoja.jpg", "Adicionar Loja","/add_store"],
        ["images/women-bag-img.jpg", "Adicionar Listagem","/add_product_listing"],
        ["images/shoes-img.jpg", "Reparar Produto", "/repair_product"],
        ["images/workerpage_repair.jpg", "Lista Reparações", "/repairList"], // Added View Reports option
        ["images/workerpage_Relatorio.jpg", "Fazer Relatório", "/create_report"],
        ["images/workerpage_Relatorio.jpg", "Ver Relatórios", "/view_reports"], // Added View Reports option
        ["images/workerpage_estatisticas.png", "Ver Estatísticas", "/statistics"],
        ["images/workerpage_encomendas.jpg", "Ver Encomendas", "/my-orders"],
        ["images/workerpage_doacoes.jpg", "Minhas Doações", "/profile"], // Added My Donations option
        ["images/workerpage_caridade.jpg", "Eventos de Caridade", "/charity-events"], // Added Charity Events option
    ];
    
  return (
    <>
    <div className="categories-shop">
      <div className="container">
        <div className="row">
          {categories.map(([img, label, path], i) => (
            <div key={i} className="col-lg-4 col-md-4 col-sm-12 col-xs-12">
              <div className="shop-cat-box">
                <img className="img-fluid" src={img} alt={label} />
                <Link className="btn hvr-hover" to={path}>{label}</Link>
              </div>
            </div>
          ))}
        </div>
      </div>
    </div>
  </>
  );
}
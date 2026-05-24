import React from 'react';
import '../App.css';

function Delivery() {
  return (
    <div className="page-container">
      <h1>Informações de Entrega</h1>
      <div className="page-content">
        <section className="delivery-section">
          <h2>Métodos de Envio</h2>
          <p>Oferecemos várias opções de envio para satisfazer as suas necessidades:</p>
          <ul>
            <li><strong>Envio Normal:</strong> 3-5 dias úteis (5,99€)</li>
            <li><strong>Envio Expresso:</strong> 1-2 dias úteis (9,99€)</li>
            <li><strong>Entrega no Dia Seguinte:</strong> Encomende até às 14h para entrega no dia útil seguinte (14,99€)</li>
          </ul>
          <p>Envio normal gratuito em todas as encomendas acima de 50€!</p>
        </section>
        
        <section className="delivery-section">
          <h2>Áreas de Entrega</h2>
          <p>Atualmente, enviamos para todas as áreas de Portugal e da União Europeia. Para envios internacionais fora da UE, por favor contacte a nossa equipa de apoio ao cliente.</p>
        </section>
        
        <section className="delivery-section">
          <h2>Acompanhamento da Sua Encomenda</h2>
          <p>Após o envio da sua encomenda, receberá um email de confirmação com informações de rastreio. Também pode acompanhar a sua encomenda iniciando sessão na sua conta e consultando o histórico de encomendas.</p>
        </section>
        
        <section className="delivery-section">
          <h2>Problemas com a Entrega</h2>
          <p>Se tiver algum problema com a sua entrega, contacte a nossa equipa de apoio ao cliente com o número da sua encomenda e detalhes do problema. Trabalharemos para resolver o problema o mais rapidamente possível.</p>
        </section>
      </div>
    </div>
  );
}

export default Delivery;
import React from 'react';
import '../App.css';

function CustomerService() {
  return (
    <div className="page-container">
      <h1>Apoio ao Cliente</h1>
      <div className="page-content">
        <section className="contact-info">
          <h2>Contacte-nos</h2>
          <p>A nossa equipa de apoio ao cliente está disponível para o ajudar:</p>
          <ul>
            <li><strong>Telefone:</strong> +351 123 456 789</li>
            <li><strong>Email:</strong> techcycle@me.com</li>
            <li><strong>Horário:</strong> Segunda a Sexta, das 9:00 às 18:00</li>
          </ul>
        </section>

        <section className="faq-section">
          <h2>Perguntas Frequentes</h2>
          <div className="faq-item">
            <h3>Como posso seguir a minha encomenda?</h3>
            <p>Pode seguir a sua encomenda iniciando sessão na sua conta e consultando o histórico de encomendas ou utilizando o número de rastreio fornecido no email de confirmação de envio.</p>
          </div>
          <div className="faq-item">
            <h3>Qual é a política de devoluções?</h3>
            <p>Aceitamos devoluções no prazo de 30 dias após a compra. Os artigos devem estar no estado original com as etiquetas anexadas.</p>
          </div>
          <div className="faq-item">
            <h3>Quanto tempo demora a entrega?</h3>
            <p>A entrega normal demora geralmente 3 a 5 dias úteis. Opções de entrega expresso estão disponíveis no checkout.</p>
          </div>
        </section>
      </div>
    </div>
  );
}

export default CustomerService;
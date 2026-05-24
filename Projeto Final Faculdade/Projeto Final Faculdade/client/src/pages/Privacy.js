import React from 'react';
import '../App.css';

function Privacy() {
  return (
    <div className="page-container">
      <h1>Política de Privacidade</h1>
      <div className="page-content">
        <p className="last-updated">Última Atualização: 23 de junho de 2025</p>
        
        <section className="privacy-section">
          <h2>1. Informações que Recolhemos</h2>
          <p>Recolhemos informações que nos fornece diretamente quando cria uma conta, faz uma compra ou contacta o apoio ao cliente. Estas informações podem incluir o seu nome, endereço de email, morada postal, número de telefone e informações de pagamento.</p>
        </section>
        
        <section className="privacy-section">
          <h2>2. Como Utilizamos as Suas Informações</h2>
          <p>Utilizamos as suas informações para:</p>
          <ul>
            <li>Processar transações e enviar informações relacionadas</li>
            <li>Responder aos seus comentários, perguntas e pedidos</li>
            <li>Enviar-lhe avisos técnicos, atualizações, alertas de segurança e mensagens de suporte</li>
            <li>Comunicar consigo sobre produtos, serviços, ofertas e eventos</li>
            <li>Monitorizar e analisar tendências, utilizações e atividades relacionadas com os nossos serviços</li>
          </ul>
        </section>
        
        <section className="privacy-section">
          <h2>3. Partilha de Informações</h2>
          <p>Podemos partilhar as suas informações com:</p>
          <ul>
            <li>Fornecedores, consultores e outros prestadores de serviços que precisam de acesso a tais informações para realizar trabalho em nosso nome</li>
            <li>Em resposta a um pedido de informações se acreditarmos que a divulgação está de acordo com a lei aplicável</li>
            <li>Se acreditarmos que as suas ações são inconsistentes com os nossos acordos de utilizador ou políticas</li>
          </ul>
        </section>
        
        <section className="privacy-section">
          <h2>4. As Suas Escolhas</h2>
          <p>Pode atualizar, corrigir ou eliminar as informações da sua conta a qualquer momento, iniciando sessão na sua conta online. Também pode contactar-nos para solicitar acesso, correção ou eliminação de informações pessoais que nos tenha fornecido.</p>
        </section>
      </div>
    </div>
  );
}

export default Privacy;
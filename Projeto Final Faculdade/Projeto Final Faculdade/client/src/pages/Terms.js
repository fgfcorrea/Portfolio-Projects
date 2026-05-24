import React from 'react';
import '../App.css';

function Terms() {
  return (
    <div className="page-container">
      <h1>Termos e Condições</h1>
      <div className="page-content">
        <p className="last-updated">Última Atualização: 23 de junho de 2025</p>
        
        <section className="terms-section">
          <h2>1. Introdução</h2>
          <p>Bem-vindo ao nosso site. Ao aceder e utilizar este site, aceita e concorda em ficar vinculado aos termos e disposições deste acordo.</p>
        </section>
        
        <section className="terms-section">
          <h2>2. Licença de Utilização</h2>
          <p>É concedida permissão para descarregar temporariamente uma cópia dos materiais no nosso site apenas para visualização transitória pessoal e não comercial.</p>
          <p>Esta é a concessão de uma licença, não uma transferência de título, e sob esta licença não pode:</p>
          <ul>
            <li>Modificar ou copiar os materiais</li>
            <li>Utilizar os materiais para qualquer finalidade comercial</li>
            <li>Tentar descompilar ou fazer engenharia reversa a qualquer software contido no site</li>
            <li>Remover quaisquer direitos de autor ou outras anotações proprietárias dos materiais</li>
            <li>Transferir os materiais para outra pessoa ou "espelhar" os materiais em qualquer outro servidor</li>
          </ul>
        </section>
        
        <section className="terms-section">
          <h2>3. Isenção de Responsabilidade</h2>
          <p>Os materiais no nosso site são fornecidos "como estão". Não oferecemos garantias, expressas ou implícitas, e rejeitamos todas as outras garantias, incluindo, sem limitação, garantias implícitas ou condições de comercialização, adequação a um propósito específico, ou não violação de propriedade intelectual ou outra violação de direitos.</p>
        </section>
        
        <section className="terms-section">
          <h2>4. Limitações</h2>
          <p>Em nenhuma circunstância a nossa empresa ou os seus fornecedores serão responsáveis por quaisquer danos (incluindo, sem limitação, danos por perda de dados ou lucro, ou devido a interrupção de negócios) decorrentes do uso ou incapacidade de usar os materiais no nosso site, mesmo que nós ou um representante autorizado tenha sido notificado oralmente ou por escrito da possibilidade de tais danos.</p>
        </section>
      </div>
    </div>
  );
}

export default Terms;
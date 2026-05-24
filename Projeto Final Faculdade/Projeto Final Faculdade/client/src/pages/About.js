import React from 'react';
import '../App.css';

function About() {
  return (
    <div className="about-container">
      <h1>Sobre Nós</h1>
      <div className="about-content">
        <p>
          Bem-vindo à nossa página! Somos uma equipa dedicada a fornecer os melhores produtos e serviços.
        </p>
        <p>
          A nossa missão é oferecer soluções inovadoras e sustentáveis que atendam às necessidades dos nossos clientes.
        </p>
        <p>
          Fundada em 2025, a nossa empresa tem se esforçado para criar um impacto positivo na comunidade e no meio ambiente. Acreditamos que a tecnologia pode ser uma força para o bem, e estamos comprometidos em fazer a diferença através de nossos produtos e serviços.
        </p>
        <div className="team-section">
          <h2>A nossa Equipa</h2>
          <p>
            Conheça os membros da nossa equipa:
          </p>
          <ul>
            <li>Diogo Nunes</li>
            <li>João Almeida</li>
            <li>Filipe Corrêa</li>
            <li>José Lopes</li>
            <li>Diogo Mimoso</li>
          </ul>
        </div>
      </div>
    </div>
  );
}

export default About;
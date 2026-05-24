import React, { useEffect, useState } from 'react';
import axios from 'axios';
import { useParams } from 'react-router-dom';
import './css/add_product.css';
import './css/global.css';
import './css/repair_detail.css';

export default function RepairDetail() {
  const { repairId } = useParams();
  const [repair, setRepair] = useState(null);
  const [product, setProduct] = useState(null);
  const [user, setUser] = useState(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const [selectedParts, setSelectedParts] = useState([]);
  const [selectedStatus, setSelectedStatus] = useState('');
  const [emailStatus, setEmailStatus] = useState('');

  useEffect(() => {
    if (!repairId) return;

    async function fetchRepairDetails() {
      try {
        setLoading(true);
        setError('');
        setEmailStatus('');

        const repairRes = await axios.get(`http://localhost:4000/api/getRepairById`, {
          params: { repairId }
        });
        const repairData = repairRes.data;
        setRepair(repairData);
        setSelectedStatus(repairData.status || 'Pending');

        if (repairData.productId) {
          const productRes = await axios.get(`http://localhost:4000/api/getProductById`, {
            params: { productId: repairData.productId }
          });
          setProduct(productRes.data);
          setSelectedParts([]);
        }

        if (repairData.userId) {
          const isObjectId = /^[a-fA-F0-9]{24}$/.test(repairData.userId);
          if (isObjectId) {
            const profileRes = await axios.get(`http://localhost:4000/api/getProfileById`, {
              params: { userId: repairData.userId }
            });
            setUser(profileRes.data || null);
          } else {
            try {
              const userIdRes = await axios.get(`http://localhost:4000/api/getUserByEmail`, {
                params: { email: repairData.userId }
              });
              const fetchedUserId = userIdRes.data.userId;
              if (fetchedUserId) {
                const profileRes = await axios.get(`http://localhost:4000/api/getProfileById`, {
                  params: { userId: fetchedUserId }
                });
                setUser(profileRes.data || null);
              } else {
                setUser(null);
              }
            } catch (err) {
              setUser(null);
            }
          }
        }
      } catch (err) {
        console.error(err);
        setError('Falha ao carregar os detalhes da reparação');
      } finally {
        setLoading(false);
      }
    }

    fetchRepairDetails();
  }, [repairId]);

  const handlePartToggle = (partName) => {
    setSelectedParts((prevSelected) =>
      prevSelected.includes(partName)
        ? prevSelected.filter(name => name !== partName)
        : [...prevSelected, partName]
    );
  };

  const totalPrice = product?.partesReparação
    ?.filter(part => selectedParts.includes(part.nome))
    .reduce((sum, part) => sum + (part.preço || 0), 0) || 0;

  function handleStatusChange(e) {
    setSelectedStatus(e.target.value);
  }

  async function updateStatus() {
    if (!repair) return;
    setEmailStatus('');
    try {
      const token = localStorage.getItem('token');
      await axios.put(`http://localhost:4000/api/updateRepairStatus`, {
        repairId: repair._id,
        status: selectedStatus
      }, {
        headers: { Authorization: `Bearer ${token}` }
      });
      setRepair(prev => ({ ...prev, status: selectedStatus }));
      setEmailStatus('Status atualizado com sucesso.');
    } catch (err) {
      console.error('Update status error:', err.response?.data || err.message);
      setEmailStatus('Falha ao atualizar status.');
    }
  }

  async function sendEmailNotification() {
    if (!repair || !user?.email) {
      setEmailStatus('Sem email de utilizador disponível para notificação.');
      return;
    }
    setEmailStatus('A enviar email...');
    try {
      const token = localStorage.getItem('token');
      await axios.post(`http://localhost:4000/api/sendRepairStatusEmail`, {
        repairId: repair._id,
        userEmail: user.email,
        status: selectedStatus,
        totalPartsPrice: totalPrice,
      }, {
        headers: { Authorization: `Bearer ${token}` }
      });
      setEmailStatus('Email enviado com sucesso!');
    } catch (err) {
      console.error('Send email error:', err.response?.data || err.message);
      setEmailStatus('Falha ao enviar email.');
    }
  }

  if (loading)
    return (
      <div className="repair-detail-container">
        <div className="repair-detail-card">
          <p>Carregando detalhes da reparação...</p>
        </div>
      </div>
    );
  if (error)
    return (
      <div className="repair-detail-container">
        <div className="repair-detail-card">
          <p style={{ color: 'red' }}>{error}</p>
        </div>
      </div>
    );
  if (!repair)
    return (
      <div className="repair-detail-container">
        <div className="repair-detail-card">
          <p>Reparação não encontrada.</p>
        </div>
      </div>
    );

  return (
    <div className="repair-detail-container">
      <div className="repair-detail-card">
        <h2 className="repair-detail-title">Detalhes da Reparação</h2>
        <div className="repair-detail-grid">
          <div className="label">Problema:</div>
          <div>{repair.productIssue}</div>

          <div className="label">Informação do Produto:</div>
          <div>
            <strong>Modelo:</strong> {product?.modelo} <br />
            <strong>Marca:</strong> {product?.marca} <br />
            <strong>Tipo:</strong> {product?.tipo} <br />
            <strong>Preço:</strong> €{product?.preco}
          </div>

          <div className="label">Informação do Cliente:</div>
          <div>
            <strong>Email:</strong> {user?.email || repair.userId}
          </div>

          <div className="label">Detalhes da Reparação:</div>
          <div className="repair-detail-row">
            <strong>Data de Entrega:</strong> {repair.dateDelivered ? new Date(repair.dateDelivered).toLocaleDateString() : 'N/A'},
            {repair.dateDelivered ? " " + new Date(repair.dateDelivered).toLocaleTimeString() : ''}
            <br />
            <strong>Status:</strong> {repair.status || 'N/A'}<br />
            <strong>ID Funcionário:</strong> {repair.employeeId || 'N/A'}<br />
            <strong>Número da Loja:</strong> {repair.storeNumber || 'N/A'}
          </div>
        </div>

        {/* Peças de Reposição */}
        {product && (
          <div className="repair-detail-parts">
            <h3>Peças de Reposição</h3>
            {product.partesReparação?.length > 0 ? (
              <>
                <ul style={{ listStyle: 'none', paddingLeft: 0 }}>
                  {product.partesReparação.map((part, index) => (
                    <li key={index}>
                      <label>
                        <input
                          type="checkbox"
                          checked={selectedParts.includes(part.nome)}
                          onChange={() => handlePartToggle(part.nome)}
                        />{' '}
                        {part.nome} - €{part.preço?.toFixed(2) || '0.00'}
                      </label>
                    </li>
                  ))}
                </ul>
                <p><strong>Total das Peças Selecionadas:</strong> €{totalPrice.toFixed(2)}</p>
              </>
            ) : (
              <p>Este produto não tem peças de substituição disponíveis.</p>
            )}
          </div>
        )}

        <hr />
        <div className="repair-detail-actions">
          <div className="repair-detail-status">
            <span className="label">Atualizar Status da Reparação</span>
            {['Not repairable', 'Semi-repairable', 'Repairable'].map(status => (
              <label key={status}>
                <input
                  type="radio"
                  name="status"
                  value={status}
                  checked={selectedStatus === status}
                  onChange={handleStatusChange}
                />
                {status === 'Not repairable'
                  ? 'Não reparável'
                  : status === 'Semi-repairable'
                  ? 'Semi-reparável'
                  : 'Reparável'}
              </label>
            ))}
          </div>
          <div className="repair-detail-buttons">
            <button className="blue-btn" onClick={updateStatus}>Atualizar Status</button>
            <button className="blue-btn" onClick={sendEmailNotification}>Enviar Notificação por Email</button>
          </div>
          <div className="server-message-container">
            {emailStatus && (
              <p style={{ marginTop: '1rem', color: emailStatus.toLowerCase().includes('falha') ? 'red' : 'green' }}>
                {emailStatus}
              </p>
            )}
          </div>
        </div>
      </div>
    </div>
  );
}
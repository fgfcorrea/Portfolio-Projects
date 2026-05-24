import React, { useState, useEffect } from 'react';
import axios from 'axios';
import { useNavigate } from 'react-router-dom';
import './css/charity.css';

export default function CharityEvents() {
  const [charities, setCharities] = useState([]);
  const [activeCharities, setActiveCharities] = useState([]);
  const [completedCharities, setCompletedCharities] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const [user, setUser] = useState(null);
  const [userRoles, setUserRoles] = useState([]);
  
  const navigate = useNavigate();
  
  useEffect(() => {
    // Define fetchData inside useEffect
    const fetchData = async () => {
      try {
        setLoading(true);
        
        // Get user info
        const token = localStorage.getItem('token');
        if (token) {
          try {
            const userRes = await axios.get('http://localhost:4000/api/profile', {
              headers: { Authorization: `Bearer ${token}` }
            });
            setUser(userRes.data);
            setUserRoles(userRes.data.roles || []);
            
            // If user has numFuncionario, add employee role for UI purposes
            if (userRes.data.numFuncionario && !userRes.data.roles?.includes('employee')) {
              setUserRoles(prev => [...prev, 'employee']);
            }
          } catch (userErr) {
            console.error('Error fetching user profile:', userErr);
            // Continue even if user fetch fails
          }
        }
        
        // Get all charity events
        try {
          const charitiesRes = await axios.get('http://localhost:4000/api/charity/all');
          const charityData = charitiesRes.data || [];
          setCharities(charityData);
          
          // Separate active and completed charities
          setActiveCharities(charityData.filter(c => c.status === 'active'));
          setCompletedCharities(charityData.filter(c => c.status !== 'active'));
        } catch (charityErr) {
          console.error('Error fetching charity events:', charityErr);
          setError('Failed to load charity events: ' + 
                 (charityErr.response?.data?.message || charityErr.message));
          setCharities([]);
          setActiveCharities([]);
          setCompletedCharities([]);
        }
        
        setLoading(false);
      } catch (err) {
        console.error('Error in fetch data function:', err);
        setError('Failed to load data');
        setLoading(false);
      }
    };
    
    fetchData();
  }, []);
  
  const handleCreateCharity = () => {
    navigate('/create-charity');
  };
  
  // Rest of your component code remains the same
  
  const handleDonate = (charityId) => {
    navigate(`/donate/${charityId}`);
  };
  
  const handleViewDetails = (charityId) => {
    navigate(`/charity/${charityId}`);
  };
  
  const calculateProgress = (charity) => {
    if (!charity.equipmentList || charity.equipmentList.length === 0) return 0;
    
    let totalNeeded = 0;
    let totalReceived = 0;
    
    charity.equipmentList.forEach(item => {
      totalNeeded += item.quantity;
      totalReceived += item.receivedQuantity;
    });
    
    return totalNeeded === 0 ? 0 : Math.min(100, (totalReceived / totalNeeded) * 100);
  };
  
  if (loading) {
    return <div className="charity-container">Loading charity events...</div>;
  }
  
  if (error) {
    return <div className="charity-container">Error: {error}</div>;
  }
  
  return (
    <div className="charity-container">
      <div className="charity-header">
        <h1>Charity Events</h1>
        <p>Join our mission to make technology accessible to everyone</p>
        
        {(userRoles.includes('organizer') || userRoles.includes('employee') || userRoles.includes('admin')) && (
          <button 
            className="create-charity-button" 
            onClick={handleCreateCharity}
          >
            Create New Charity Event
          </button>
        )}
      </div>
      
      <div className="charity-section">
        <h2>Active Charity Events</h2>
        {activeCharities.length === 0 ? (
          <p className="no-charities">No active charity events available</p>
        ) : (
          <div className="charity-grid">
            {activeCharities.map(charity => (
              <div key={charity._id} className="charity-card">
                <h3>{charity.name}</h3>
                <p className="charity-entity">{charity.entity}</p>
                <p className="charity-description">{charity.description}</p>
                
                <div className="charity-progress">
                  <div className="progress-bar">
                    <div 
                      className="progress-fill" 
                      style={{ width: `${calculateProgress(charity)}%` }}
                    ></div>
                  </div>
                  <p>{calculateProgress(charity).toFixed(0)}% Complete</p>
                </div>
                
                <p className="charity-deadline">
                  Deadline: {new Date(charity.dateLimit).toLocaleDateString()}
                </p>
                
                <div className="charity-actions">
                  <button 
                    className="view-details-button" 
                    onClick={() => handleViewDetails(charity._id)}
                  >
                    View Details
                  </button>
                  
                  {user && (
                    <button 
                      className="donate-button" 
                      onClick={() => handleDonate(charity._id)}
                    >
                      Donate
                    </button>
                  )}
                </div>
              </div>
            ))}
          </div>
        )}
      </div>
      
      <div className="charity-section">
        <h2>Completed Charity Events</h2>
        {completedCharities.length === 0 ? (
          <p className="no-charities">No completed charity events</p>
        ) : (
          <div className="charity-grid">
            {completedCharities.map(charity => (
              <div key={charity._id} className="charity-card completed">
                <div className="completion-badge">
                  {charity.status === 'completed' ? 'Completed' : 'Expired'}
                </div>
                
                <h3>{charity.name}</h3>
                <p className="charity-entity">{charity.entity}</p>
                <p className="charity-description">{charity.description}</p>
                
                <div className="charity-progress">
                  <div className="progress-bar">
                    <div 
                      className="progress-fill" 
                      style={{ width: `${calculateProgress(charity)}%` }}
                    ></div>
                  </div>
                  <p>{calculateProgress(charity).toFixed(0)}% Complete</p>
                </div>
                
                <div className="charity-actions">
                  <button 
                    className="view-details-button" 
                    onClick={() => handleViewDetails(charity._id)}
                  >
                    View Details
                  </button>
                </div>
              </div>
            ))}
          </div>
        )}
      </div>
    </div>
  );
}
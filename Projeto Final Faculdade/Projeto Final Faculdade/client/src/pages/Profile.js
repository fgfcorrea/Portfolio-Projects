import React, { useState, useEffect } from 'react';
import { useNavigate } from 'react-router-dom';
import './css/profile.css';
import axios from 'axios';

function Profile({ user, setUser }) {
  const [showConfirmation, setShowConfirmation] = useState(false);
  const [error, setError] = useState('');
  const [success, setSuccess] = useState('');
  const [isEditing, setIsEditing] = useState(false);
  const [donationHistory, setDonationHistory] = useState([]);
  const [organizedEvents, setOrganizedEvents] = useState([]);
  const [activeTab, setActiveTab] = useState('profile');
  const [formData, setFormData] = useState({
    nome: '',
    email: '',
    telemovel: '',
    morada: ''
  });
  const navigate = useNavigate();

  // Redirect to login if not authenticated
  useEffect(() => {
    if (!user) {
      const storedUser = localStorage.getItem('user');
      if (storedUser) {
        setUser(JSON.parse(storedUser));
      } else {
        navigate('/login');
      }
    } else {
      // Initialize form data with user details
      setFormData({
        nome: user.nome || '',
        email: user.email || '',
        telemovel: user.telemovel || '',
        morada: user.morada || ''
      });
      
      // If user has roles that include donor or organizer, fetch relevant data
      if (hasRole('donor')) {
        fetchDonationHistory();
      }
      
      if (hasRole('organizer')) {
        fetchOrganizedEvents();
      }
    }
  }, [user, setUser, navigate]);
  
  // Fetch user's donation history
  const fetchDonationHistory = async () => {
    try {
      const token = localStorage.getItem('token');
      if (!token) return;
      
      const response = await axios.get('http://localhost:4000/api/donors/history', {
        headers: { Authorization: `Bearer ${token}` }
      });
      
      setDonationHistory(response.data.donations || []);
    } catch (err) {
      console.error('Error fetching donation history:', err);
      // Don't set error state to avoid disrupting the main profile view
    }
  };
  
// Update the fetchOrganizedEvents function with better error handling
const fetchOrganizedEvents = async () => {
  try {
    const token = localStorage.getItem('token');
    if (!token) return;
    
    console.log('Fetching organized events...');
    
    const response = await axios.get('http://localhost:4000/api/organizers/events', {
      headers: { Authorization: `Bearer ${token}` }
    });
    
    console.log('Organized events response:', response.data);
    
    // Check if the response has the expected format
    if (response.data && Array.isArray(response.data.events)) {
      setOrganizedEvents(response.data.events);
    } else if (response.data && Array.isArray(response.data)) {
      // Handle case where API returns direct array instead of {events: [...]}
      setOrganizedEvents(response.data);
    } else {
      console.error('Unexpected response format:', response.data);
      setOrganizedEvents([]);
    }
  } catch (err) {
    console.error('Error fetching organized events:', err);
    // Add more detailed error logging
    if (err.response) {
      console.error('Response error data:', err.response.data);
      console.error('Response error status:', err.response.status);
    }
  }
};

// Also make sure the hasRole function correctly identifies organizer role
const hasRole = (roleName) => {
  if (!user) return false;
  
  // Check for employee via numFuncionario for backward compatibility
  if (roleName === 'employee' && user.numFuncionario) return true;
  
  // More comprehensive role checking
  return (
    user.roles?.includes(roleName) || 
    user.role === roleName || // Check if using role (singular) instead of roles (plural)
    (user.organizedEvents && user.organizedEvents.length > 0 && roleName === 'organizer') // Infer role from data
  );
};

  const handleDeleteAccount = async () => {
    try {
      const token = localStorage.getItem('token');

      await axios.delete('http://localhost:4000/api/deleteUser', {
        headers: {
          Authorization: `Bearer ${token}`
        }
      });

      localStorage.removeItem('token');
      localStorage.removeItem('user');
      setUser(null);
      navigate('/');
    } catch (err) {
      console.error('Error deleting account:', err);
      setError(err.response?.data?.message || 'Failed to delete account');
    }
  };

  const handleInputChange = (e) => {
    const { name, value } = e.target;
    setFormData(prev => ({
      ...prev,
      [name]: value
    }));
  };

  const handleSubmit = async (e) => {
    e.preventDefault();
    setError('');
    setSuccess('');

    try {
      const token = localStorage.getItem('token');
      const response = await axios.put('http://localhost:4000/api/updateProfile', formData, {
        headers: {
          Authorization: `Bearer ${token}`
        }
      });

      // Update the user in context and localStorage
      setUser(response.data.user);
      localStorage.setItem('user', JSON.stringify(response.data.user));
      
      setSuccess('Profile updated successfully!');
      setIsEditing(false);
    } catch (err) {
      console.error('Error updating profile:', err);
      setError(err.response?.data?.message || 'Failed to update profile');
    }
  };
  
  // Render role badges
  const renderRoleBadges = () => {
    const roles = [];
    
    // Add roles from the roles array
    if (user.roles && Array.isArray(user.roles)) {
      roles.push(...user.roles);
    }
    
    // Add employee role if numFuncionario exists (for backward compatibility)
    if (user.numFuncionario && !roles.includes('employee')) {
      roles.push('employee');
    }
    
    // Always ensure 'user' role is present
    if (!roles.includes('user')) {
      roles.push('user');
    }
    
    return (
      <div className="role-badges">
        {roles.map(role => (
          <span key={role} className={`role-badge ${role}`}>
            {role.charAt(0).toUpperCase() + role.slice(1)}
          </span>
        ))}
      </div>
    );
  };

  if (!user) {
    return <div className="profile-container"><p>Loading profile...</p></div>;
  }

  return (
    <div className="profile-container">
      <h2>My Profile</h2>
      
      {/* Tab Navigation */}
      <div className="profile-tabs">
        <button 
          className={`tab-button ${activeTab === 'profile' ? 'active' : ''}`}
          onClick={() => setActiveTab('profile')}
        >
          Profile
        </button>
        
        {(hasRole('donor') || hasRole('employee') || hasRole('admin')) && (
          <button 
            className={`tab-button ${activeTab === 'donations' ? 'active' : ''}`}
            onClick={() => setActiveTab('donations')}
          >
            My Donations
          </button>
        )}
        
        {(hasRole('organizer') || hasRole('employee') || hasRole('admin')) && (
          <button 
            className={`tab-button ${activeTab === 'events' ? 'active' : ''}`}
            onClick={() => setActiveTab('events')}
          >
            My Charity Events
          </button>
        )}
      </div>

      {/* Profile Tab Content */}
      {activeTab === 'profile' && (
        <>
          {!isEditing ? (
            <>
              <div className="profile-details">
                {renderRoleBadges()}
                
                <div className="detail-row">
                  <span className="label">Name:</span>
                  <span className="value">{user.nome}</span>
                </div>
                <div className="detail-row">
                  <span className="label">Email:</span>
                  <span className="value">{user.email}</span>
                </div>
                <div className="detail-row">
                  <span className="label">Phone:</span>
                  <span className="value">{user.telemovel}</span>
                </div>
                <div className="detail-row">
                  <span className="label">Address:</span>
                  <span className="value">{user.morada}</span>
                </div>
                {user.numFuncionario && (
                  <div className="detail-row">
                    <span className="label">Employee ID:</span>
                    <span className="value">{user.numFuncionario}</span>
                  </div>
                )}
              </div>

              <div className="profile-actions">
                <button 
                  className="edit-button" 
                  onClick={() => setIsEditing(true)}
                >
                  Edit Profile
                </button>
                
                {!showConfirmation ? (
                  <button 
                    className="delete-button" 
                    onClick={() => setShowConfirmation(true)}
                  >
                    Delete Account
                  </button>
                ) : (
                  <div className="confirmation-dialog">
                    <p>Are you sure you want to delete your account? This action cannot be undone.</p>
                    <div className="confirmation-buttons">
                      <button 
                        className="confirm-button" 
                        onClick={handleDeleteAccount}
                      >
                        Yes, Delete My Account
                      </button>
                      <button 
                        className="cancel-button" 
                        onClick={() => setShowConfirmation(false)}
                      >
                        Cancel
                      </button>
                    </div>
                  </div>
                )}
              </div>
            </>
          ) : (
            <form onSubmit={handleSubmit} className="edit-profile-form">
              <div className="form-group">
                <label htmlFor="nome">Name:</label>
                <input
                  type="text"
                  id="nome"
                  name="nome"
                  value={formData.nome}
                  onChange={handleInputChange}
                  className="input-box"
                  required
                />
              </div>
              
              <div className="form-group">
                <label htmlFor="email">Email:</label>
                <input
                  type="email"
                  id="email"
                  name="email"
                  value={formData.email}
                  onChange={handleInputChange}
                  className="input-box"
                  required
                />
              </div>
              
              <div className="form-group">
                <label htmlFor="telemovel">Phone:</label>
                <input
                  type="tel"
                  id="telemovel"
                  name="telemovel"
                  value={formData.telemovel}
                  onChange={handleInputChange}
                  className="input-box"
                  required
                />
              </div>
              
              <div className="form-group">
                <label htmlFor="morada">Address:</label>
                <input
                  type="text"
                  id="morada"
                  name="morada"
                  value={formData.morada}
                  onChange={handleInputChange}
                  className="input-box"
                  required
                />
              </div>
              
              <div className="button-container">
                <button type="submit" className="save-button">Save Changes</button>
                <button 
                  type="button" 
                  className="cancel-button"
                  onClick={() => {
                    setIsEditing(false);
                    // Reset form data to original user data
                    setFormData({
                      nome: user.nome || '',
                      email: user.email || '',
                      telemovel: user.telemovel || '',
                      morada: user.morada || ''
                    });
                  }}
                >
                  Cancel
                </button>
              </div>
            </form>
          )}
        </>
      )}
      
      {/* Donations Tab Content */}
      {activeTab === 'donations' && (
        <div className="donations-container">
          <h3>My Donations</h3>
          
          {donationHistory.length === 0 ? (
            <div className="no-items">
              <p>You haven't made any donations yet.</p>
              <button 
                className="action-button" 
                onClick={() => navigate('/charity-events')}
              >
                Browse Charity Events
              </button>
            </div>
          ) : (
            <div className="donations-list">
              {donationHistory.map((donation, index) => (
                <div key={index} className="donation-card">
                  <div className="donation-header">
                    <h4>{donation.charityId?.name || 'Charity Event'}</h4>
                    <span className="donation-date">
                      {new Date(donation.donationDate).toLocaleDateString()}
                    </span>
                  </div>
                  
                  <div className="donation-content">
                    <p><strong>Recipient:</strong> {donation.charityId?.entity || 'Unknown'}</p>
                    <p><strong>Status:</strong> {donation.charityId?.status || 'Unknown'}</p>
                    
                    <div className="donated-items">
                      <h5>Donated Items:</h5>
                      <ul>
                        {donation.equipmentIds.map((item, idx) => (
                          <li key={idx}>
                            {item?.marca} {item?.modelo} ({item?.tipo})
                          </li>
                        ))}
                      </ul>
                    </div>
                    
                    {donation.charityId?._id && (
                      <button 
                        className="view-charity-button"
                        onClick={() => navigate(`/charity/${donation.charityId._id}`)}
                      >
                        View Charity
                      </button>
                    )}
                  </div>
                </div>
              ))}
            </div>
          )}
        </div>
      )}
      
      {/* Charity Events Tab Content */}
      {activeTab === 'events' && (
        <div className="events-container">
          <h3>My Charity Events</h3>
          
          <div className="events-actions">
            <button 
              onClick={() => navigate('/create-charity')} 
              className="create-event-button"
            >
              Create New Event
            </button>
          </div>
          
          {organizedEvents.length === 0 ? (
            <div className="no-items">
              <p>You haven't organized any charity events yet.</p>
            </div>
          ) : (
            <div className="events-list">
              {organizedEvents.map(event => (
                <div key={event._id} className="event-card">
                  <div className="event-header">
                    <h4>{event.name}</h4>
                    <span className={`event-status ${event.status}`}>
                      {event.status}
                    </span>
                  </div>
                  
                  <div className="event-content">
                    <p><strong>Recipient:</strong> {event.entity}</p>
                    <p><strong>Deadline:</strong> {new Date(event.dateLimit).toLocaleDateString()}</p>
                    <p><strong>Description:</strong> {event.description}</p>
                    
                    {/* Progress section */}
                    {event.equipmentList && (
                      <div className="event-progress">
                        <h5>Progress:</h5>
                        <div className="progress-stats">
                          {event.equipmentList.map((item, idx) => (
                            <div key={idx} className="equipment-progress">
                              <span>{item.productId?.marca} {item.productId?.modelo}:</span>
                              <div className="progress-bar">
                                <div 
                                  className="progress-fill" 
                                  style={{ 
                                    width: `${Math.min(100, (item.receivedQuantity / item.quantity) * 100)}%` 
                                  }}
                                ></div>
                              </div>
                              <span>{item.receivedQuantity}/{item.quantity}</span>
                            </div>
                          ))}
                        </div>
                      </div>
                    )}
                    
                    <div className="event-actions">
                      <button 
                        onClick={() => navigate(`/charity/${event._id}`)}
                        className="view-event-button"
                      >
                        View Details
                      </button>
                      
                      {event.status === 'active' && (
                        <button 
                          onClick={() => navigate(`/edit-charity/${event._id}`)}
                          className="edit-event-button"
                        >
                          Edit Event
                        </button>
                      )}
                    </div>
                  </div>
                </div>
              ))}
            </div>
          )}
        </div>
      )}

      {/* Error and success messages */}
      {error && <p className="error-message">{error}</p>}
      {success && <p className="success-message">{success}</p>}
    </div>
  );
}

export default Profile;
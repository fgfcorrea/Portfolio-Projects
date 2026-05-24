import React, { useState } from 'react';
import axios from 'axios';
import './css/add_product.css';
import './css/global.css';

export default function CreateReport() {
  // State for form fields
  const [dateFrom, setDateFrom] = useState('');
  const [dateTill, setDateTill] = useState('');
  const [reportText, setReportText] = useState('');
  
  // State for messages
  const [errorMessage, setErrorMessage] = useState('');
  const [successMessage, setSuccessMessage] = useState('');
  
  const handleSubmit = async (e) => {
    e.preventDefault();
    
    // Clear previous messages
    setErrorMessage('');
    setSuccessMessage('');
    
    // Validate form inputs
    if (!dateFrom || !dateTill || !reportText) {
      setErrorMessage('All fields are required');
      return;
    }
    
    // Validate dates
    const fromDate = new Date(dateFrom);
    const tillDate = new Date(dateTill);
    
    if (tillDate < fromDate) {
      setErrorMessage('End date cannot be before start date');
      return;
    }
    
    try {
      const token = localStorage.getItem('token');
      if (!token) {
        setErrorMessage('Authentication required. Please log in.');
        return;
      }
      
      const reportData = {
        dateFrom: fromDate.toISOString(),
        dateTill: tillDate.toISOString(),
        reportText
      };
      //'http://localhost:4000/api/createReport'
      const response = await axios.post('http://localhost:4000/api/createReport', reportData, {
        headers: {
          Authorization: `Bearer ${token}`,
          'Content-Type': 'application/json'
        }
      });
      
      setSuccessMessage('Report created successfully!');
      console.log('Report created:', response.data);
      
      // Reset form
      setDateFrom('');
      setDateTill('');
      setReportText('');
      
    } catch (err) {
      console.error('Error creating report:', err);
      setErrorMessage(err.response?.data?.message || 'Failed to create report');
    }
  };
  
  return (
    <div className="product-container">
      <h2>Create Report</h2>
      <form onSubmit={handleSubmit}>
        <div className="form-group">
          <label>Start Date:</label>
          <input
            type="date"
            className="input-large"
            value={dateFrom}
            onChange={(e) => setDateFrom(e.target.value)}
            required
          />
        </div>
        
        <div className="form-group">
          <label>End Date:</label>
          <input
            type="date"
            className="input-large"
            value={dateTill}
            onChange={(e) => setDateTill(e.target.value)}
            required
          />
        </div>
        
        <div className="form-group">
          <label>Report Content:</label>
          <textarea
            className="input-large"
            value={reportText}
            onChange={(e) => setReportText(e.target.value)}
            rows="10"
            placeholder="Enter your report details here..."
            required
          />
        </div>
        
        <div className="button-container">
          <button type="submit" className="submit-button">Create Report</button>
        </div>
        
        <div className="server-message-container">
          {errorMessage && <div style={{ color: 'red' }}>{errorMessage}</div>}
          {successMessage && <div style={{ color: 'green' }}>{successMessage}</div>}
        </div>
      </form>
    </div>
  );
}
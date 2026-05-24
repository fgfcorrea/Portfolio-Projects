import React, { useState, useEffect } from 'react';
import axios from 'axios';
import { Link } from 'react-router-dom';
import './css/add_product.css';
import './css/global.css';
import './css/reports.css';

export default function ViewReports() {
  const [reports, setReports] = useState([]);
  const [filteredReports, setFilteredReports] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  
  // Filter states
  const [startDate, setStartDate] = useState('');
  const [endDate, setEndDate] = useState('');
  const [isFiltered, setIsFiltered] = useState(false);
  
  useEffect(() => {
    const fetchReports = async () => {
      try {
        const token = localStorage.getItem('token');
        if (!token) {
          setError('Authentication required');
          setLoading(false);
          return;
        }
        
        const response = await axios.get('http://localhost:4000/api/getReports', {
          headers: { Authorization: `Bearer ${token}` }
        });
        
        // Sort reports by date (newest first)
        const sortedReports = response.data.sort((a, b) => 
          new Date(b.createdAt) - new Date(a.createdAt)
        );
        
        setReports(sortedReports);
        setFilteredReports(sortedReports);
        setLoading(false);
      } catch (err) {
        console.error('Error fetching reports:', err);
        setError('Failed to load reports: ' + (err.response?.data?.message || err.message));
        setLoading(false);
      }
    };
    
    fetchReports();
  }, []);
  
  const formatDate = (dateString) => {
    const options = { year: 'numeric', month: 'long', day: 'numeric' };
    return new Date(dateString).toLocaleDateString(undefined, options);
  };
  
  const handleFilter = () => {
    if (!startDate && !endDate) {
      setIsFiltered(false);
      setFilteredReports(reports);
      return;
    }
    
    const filtered = reports.filter(report => {
      const reportDate = new Date(report.createdAt);
      
      if (startDate && endDate) {
        return reportDate >= new Date(startDate) && reportDate <= new Date(endDate);
      }
      
      if (startDate) {
        return reportDate >= new Date(startDate);
      }
      
      if (endDate) {
        return reportDate <= new Date(endDate);
      }
      
      return true;
    });
    
    setFilteredReports(filtered);
    setIsFiltered(true);
  };
  
  const resetFilter = () => {
    setStartDate('');
    setEndDate('');
    setFilteredReports(reports);
    setIsFiltered(false);
  };
  
  if (loading) {
    return <div className="product-container">Loading reports...</div>;
  }
  
  if (error) {
    return (
      <div className="product-container">
        <div style={{ color: 'red', marginBottom: '20px' }}>Error: {error}</div>
        <Link to="/worker_page" className="btn hvr-hover">Back to Worker Page</Link>
      </div>
    );
  }
  
  return (
    <div className="product-container">
      <h2>Reports History</h2>
      
      <div className="filter-controls">
        <div className="date-filter">
          <label>From:</label>
          <input 
            type="date" 
            value={startDate} 
            onChange={(e) => setStartDate(e.target.value)}
          />
        </div>
        
        <div className="date-filter">
          <label>To:</label>
          <input 
            type="date" 
            value={endDate} 
            onChange={(e) => setEndDate(e.target.value)}
          />
        </div>
        
        <button className="filter-button" onClick={handleFilter}>Filter</button>
        {isFiltered && (
          <button className="filter-button reset-button" onClick={resetFilter}>Reset</button>
        )}
      </div>
      
      {filteredReports.length === 0 ? (
        <div>
          <p>No reports found.</p>
          <Link to="/create_report" className="btn hvr-hover">Create New Report</Link>
        </div>
      ) : (
        <div className="reports-list">
          {filteredReports.map(report => (
            <div key={report._id} className="report-card">
              <div className="report-header">
                <h4>Report: {formatDate(report.dateFrom)} to {formatDate(report.dateTill)}</h4>
                <p className="report-date">Created: {new Date(report.createdAt).toLocaleString()}</p>
              </div>
              <div className="report-content">
                <p>{report.reportText}</p>
              </div>
            </div>
          ))}
          
          <div style={{ marginTop: '30px', textAlign: 'center' }}>
            <Link to="/create_report" className="btn hvr-hover">Create New Report</Link>
          </div>
        </div>
      )}
    </div>
  );
}
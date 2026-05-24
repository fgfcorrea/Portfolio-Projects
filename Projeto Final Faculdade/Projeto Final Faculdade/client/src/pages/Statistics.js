import React, { useState, useEffect } from 'react';
import axios from 'axios';
import { Bar, Pie, Line } from 'react-chartjs-2';
import {
  Chart as ChartJS,
  CategoryScale,
  LinearScale,
  BarElement,
  PointElement,
  LineElement,
  ArcElement,
  Title,
  Tooltip,
  Legend,
} from 'chart.js';
import './css/reports.css';
import './css/statistics.css';

// Register the chart.js components
ChartJS.register(
  CategoryScale,
  LinearScale,
  BarElement,
  PointElement,
  LineElement,
  ArcElement,
  Title,
  Tooltip,
  Legend
);

export default function Statistics() {
  // State for each type of statistics
  const [storeStats, setStoreStats] = useState([]);
  const [repairStats, setRepairStats] = useState([]);
  const [charityStats, setCharityStats] = useState([]);
  const [brandStats, setBrandStats] = useState([]);
  const [interestStats, setInterestStats] = useState([]);
  
  // Loading and error states
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  
  // Currently selected tab
  const [activeTab, setActiveTab] = useState('stores');
  
  useEffect(() => {
    const fetchAllStatistics = async () => {
  try {
    setLoading(true);
    setError('');
    
    const token = localStorage.getItem('token');
    if (!token) {
      setError('Authentication required');
      setLoading(false);
      return;
    }
    
    const headers = { Authorization: `Bearer ${token}` };
    
    // Fetch each statistic separately to handle individual failures
    try {
      const storeResponse = await axios.get('http://localhost:4000/api/statistics/stores', { headers });
      setStoreStats(storeResponse.data);
    } catch (err) {
      console.error('Error fetching store statistics:', err);
      setStoreStats([]);
    }
    
    try {
      const repairResponse = await axios.get('http://localhost:4000/api/statistics/repairs', { headers });
      setRepairStats(repairResponse.data);
    } catch (err) {
      console.error('Error fetching repair statistics:', err);
      setRepairStats([]);
    }
    
    try {
      const charityResponse = await axios.get('http://localhost:4000/api/statistics/charities', { headers });
      setCharityStats(charityResponse.data);
    } catch (err) {
      console.error('Error fetching charity statistics:', err);
      setCharityStats([]);
    }
    
    try {
      const brandResponse = await axios.get('http://localhost:4000/api/statistics/brandSellingTime', { headers });
      setBrandStats(brandResponse.data);
    } catch (err) {
      console.error('Error fetching brand statistics:', err);
      setBrandStats([]);
    }
    
    try {
      const interestResponse = await axios.get('http://localhost:4000/api/statistics/interest', { headers });
      setInterestStats(interestResponse.data);
    } catch (err) {
      console.error('Error fetching interest statistics:', err);
      setInterestStats([]);
    }
  } catch (err) {
    console.error('Error fetching statistics:', err);
    setError('Failed to load statistics: ' + (err.response?.data?.message || err.message));
  } finally {
    setLoading(false);
  }
};
    
    fetchAllStatistics();
  }, []);
  
  // Prepare store statistics data for charts
  const storeChartData = {
    labels: storeStats.map(store => store.storeName),
    datasets: [
      {
        label: 'Unsold Equipment',
        data: storeStats.map(store => store.unsoldCount),
        backgroundColor: 'rgba(255, 99, 132, 0.5)',
      },
      {
        label: 'Sold Equipment',
        data: storeStats.map(store => store.soldCount),
        backgroundColor: 'rgba(53, 162, 235, 0.5)',
      },
    ],
  };
  
  // Prepare repair statistics data
  const repairChartData = {
    labels: repairStats.map(store => store.storeName),
    datasets: [
      {
        label: 'Pending',
        data: repairStats.map(store => store.pendingRepairs),
        backgroundColor: 'rgba(255, 206, 86, 0.5)',
      },
      {
        label: 'Not Repairable',
        data: repairStats.map(store => store.nonRepairableCount),
        backgroundColor: 'rgba(255, 99, 132, 0.5)',
      },
      {
        label: 'Semi-Repairable',
        data: repairStats.map(store => store.semiRepairableCount),
        backgroundColor: 'rgba(75, 192, 192, 0.5)',
      },
      {
        label: 'Repairable',
        data: repairStats.map(store => store.repairableCount),
        backgroundColor: 'rgba(54, 162, 235, 0.5)',
      },
    ],
  };
  
  // Prepare charity statistics data
  const charityChartData = {
    labels: charityStats.map(charity => charity.entity),
    datasets: [
      {
        label: 'Completion Percentage',
        data: charityStats.map(charity => charity.completionPercentage),
        backgroundColor: charityStats.map(charity => 
          charity.isActive 
            ? 'rgba(75, 192, 192, 0.5)' 
            : 'rgba(255, 99, 132, 0.5)'
        ),
        borderColor: charityStats.map(charity => 
          charity.isActive 
            ? 'rgba(75, 192, 192, 1)' 
            : 'rgba(255, 99, 132, 1)'
        ),
        borderWidth: 1,
      },
    ],
  };
  
  // Prepare brand selling time statistics data
  const brandChartData = {
    labels: brandStats.map(brand => brand.brand),
    datasets: [
      {
        label: 'Average Selling Time (Days)',
        data: brandStats.map(brand => brand.averageSellingTimeDays),
        backgroundColor: 'rgba(153, 102, 255, 0.5)',
      },
    ],
  };
  
  // Prepare interest statistics data
  const interestChartData = {
    labels: interestStats.slice(0, 10).map(stat => stat.productName),
    datasets: [
      {
        label: 'Interest Count',
        data: interestStats.slice(0, 10).map(stat => stat.interestCount),
        backgroundColor: 'rgba(54, 162, 235, 0.5)',
      },
      {
        label: 'Sold Count',
        data: interestStats.slice(0, 10).map(stat => stat.soldListingsCount),
        backgroundColor: 'rgba(75, 192, 192, 0.5)',
      },
    ],
  };
  
  // Chart options
  const chartOptions = {
    responsive: true,
    plugins: {
      legend: {
        position: 'top',
      },
      title: {
        display: true,
        text: 'Store Statistics',
      },
    },
  };
  
  if (loading) {
    return <div className="statistics-container">Loading statistics...</div>;
  }
  
  if (error) {
    return (
      <div className="statistics-container">
        <div className="error-message">Error: {error}</div>
      </div>
    );
  }
  
  return (
    <div className="statistics-container">
      <h1>TechCycle Statistics</h1>
      
      {/* Tabs for different statistics types */}
      <div className="statistics-tabs">
        <button 
          className={`tab-button ${activeTab === 'stores' ? 'active' : ''}`}
          onClick={() => setActiveTab('stores')}
        >
          Store Inventory
        </button>
        <button 
          className={`tab-button ${activeTab === 'repairs' ? 'active' : ''}`}
          onClick={() => setActiveTab('repairs')}
        >
          Repair Requests
        </button>
        <button 
          className={`tab-button ${activeTab === 'charities' ? 'active' : ''}`}
          onClick={() => setActiveTab('charities')}
        >
          Charity Projects
        </button>
        <button 
          className={`tab-button ${activeTab === 'brands' ? 'active' : ''}`}
          onClick={() => setActiveTab('brands')}
        >
          Brand Selling Time
        </button>
        <button 
          className={`tab-button ${activeTab === 'interest' ? 'active' : ''}`}
          onClick={() => setActiveTab('interest')}
        >
          Interest Statistics
        </button>
      </div>
      
      {/* Content for the selected tab */}
      <div className="statistics-content">
        {/* Store Statistics */}
        {activeTab === 'stores' && (
          <div className="stats-panel">
            <h2>Unsold Equipment & Sales by Store</h2>
            <div className="chart-container">
              <Bar 
                data={storeChartData} 
                options={{
                  ...chartOptions,
                  plugins: { ...chartOptions.plugins, title: { ...chartOptions.plugins.title, text: 'Equipment by Store' }}
                }} 
              />
            </div>
            <div className="table-container">
              <table className="statistics-table">
                <thead>
                  <tr>
                    <th>Store</th>
                    <th>Location</th>
                    <th>Unsold Items</th>
                    <th>Sold Items</th>
                    <th>Total Sales (€)</th>
                    <th>Avg. Price (€)</th>
                  </tr>
                </thead>
                <tbody>
                  {storeStats.map(store => (
                    <tr key={store.storeId}>
                      <td>{store.storeName}</td>
                      <td>{store.storeAddress}</td>
                      <td>{store.unsoldCount}</td>
                      <td>{store.soldCount}</td>
                      <td>{store.totalSales.toFixed(2)}</td>
                      <td>{store.averagePrice.toFixed(2)}</td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
          </div>
        )}
        
        {/* Repair Statistics */}
        {activeTab === 'repairs' && (
          <div className="stats-panel">
            <h2>Repair Requests by Store</h2>
            <div className="chart-container">
              <Bar 
                data={repairChartData} 
                options={{
                  ...chartOptions,
                  plugins: { ...chartOptions.plugins, title: { ...chartOptions.plugins.title, text: 'Repair Requests by Store' }}
                }} 
              />
            </div>
            <div className="table-container">
              <table className="statistics-table">
                <thead>
                  <tr>
                    <th>Store</th>
                    <th>Location</th>
                    <th>Total Repairs</th>
                    <th>Pending</th>
                    <th>Not Repairable</th>
                    <th>Semi-Repairable</th>
                    <th>Repairable</th>
                  </tr>
                </thead>
                <tbody>
                  {repairStats.map(store => (
                    <tr key={store.storeId}>
                      <td>{store.storeName}</td>
                      <td>{store.storeAddress}</td>
                      <td>{store.totalRepairs}</td>
                      <td>{store.pendingRepairs}</td>
                      <td>{store.nonRepairableCount}</td>
                      <td>{store.semiRepairableCount}</td>
                      <td>{store.repairableCount}</td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
          </div>
        )}
        
        {/* Charity Statistics */}
        {activeTab === 'charities' && (
          <div className="stats-panel">
            <h2>Charity Project Completion</h2>
            <div className="chart-container">
              <Bar 
                data={charityChartData} 
                options={{
                  ...chartOptions,
                  plugins: { ...chartOptions.plugins, title: { ...chartOptions.plugins.title, text: 'Charity Project Completion Percentage' }}
                }} 
              />
            </div>
            <div className="table-container">
              <table className="statistics-table">
                <thead>
                  <tr>
                    <th>Entity</th>
                    <th>Organizer</th>
                    <th>Equipment Needed</th>
                    <th>Donors</th>
                    <th>Completion %</th>
                    <th>Days Remaining</th>
                    <th>Status</th>
                  </tr>
                </thead>
                <tbody>
                  {charityStats.map(charity => (
                    <tr key={charity.projectId}>
                      <td>{charity.entity}</td>
                      <td>{charity.organizer}</td>
                      <td>{charity.totalEquipmentNeeded}</td>
                      <td>{charity.donorsCount}</td>
                      <td>{charity.completionPercentage.toFixed(1)}%</td>
                      <td>{charity.daysRemaining}</td>
                      <td>{charity.isActive ? 'Active' : 'Ended'}</td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
          </div>
        )}
        
        {/* Brand Selling Time Statistics */}
        {activeTab === 'brands' && (
          <div className="stats-panel">
            <h2>Average Selling Time by Brand</h2>
            <div className="chart-container">
              <Bar 
                data={brandChartData} 
                options={{
                  ...chartOptions,
                  plugins: { ...chartOptions.plugins, title: { ...chartOptions.plugins.title, text: 'Average Selling Time by Brand (Days)' }}
                }} 
              />
            </div>
            <div className="table-container">
              <table className="statistics-table">
                <thead>
                  <tr>
                    <th>Brand</th>
                    <th>Total Sold</th>
                    <th>Avg. Selling Time (Days)</th>
                    <th>Fastest Sale (Days)</th>
                    <th>Slowest Sale (Days)</th>
                  </tr>
                </thead>
                <tbody>
                  {brandStats.map(brand => (
                    <tr key={brand.brand}>
                      <td>{brand.brand}</td>
                      <td>{brand.totalSold}</td>
                      <td>{brand.averageSellingTimeDays}</td>
                      <td>{brand.fastestSale}</td>
                      <td>{brand.slowestSale}</td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
          </div>
        )}
        
        {/* Interest Statistics */}
        {activeTab === 'interest' && (
          <div className="stats-panel">
            <h2>Interest Manifestation Statistics</h2>
            <div className="chart-container">
              <Bar 
                data={interestChartData} 
                options={{
                  ...chartOptions,
                  plugins: { ...chartOptions.plugins, title: { ...chartOptions.plugins.title, text: 'Top 10 Products by Interest' }}
                }} 
              />
            </div>
            <div className="table-container">
              <table className="statistics-table">
                <thead>
                  <tr>
                    <th>Product</th>
                    <th>Category</th>
                    <th>Interest Count</th>
                    <th>Listings</th>
                    <th>Sold</th>
                    <th>Conversion Rate</th>
                  </tr>
                </thead>
                <tbody>
                  {interestStats.map(stat => (
                    <tr key={stat.productId}>
                      <td>{stat.productName}</td>
                      <td>{stat.category}</td>
                      <td>{stat.interestCount}</td>
                      <td>{stat.listingsCount}</td>
                      <td>{stat.soldListingsCount}</td>
                      <td>{stat.conversionRate.toFixed(1)}%</td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
          </div>
        )}
      </div>
    </div>
  );
}
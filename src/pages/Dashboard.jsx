import React, { useState, useEffect } from 'react';
import Sidebar from '../components/Sidebar';
import Navbar from '../components/Navbar';
import StatCard from '../components/Card';
import Sparkline from '../components/Chart';
import dashboardService from '../services/dashboardService';
import '../styles/dashboard.css';

/**
 * Dashboard Component
 * Displays cloud cost overview with data fetched from backend REST APIs.
 * All data is retrieved from the database with no hardcoded values.
 */
const Dashboard = () => {
  const [collapsed, setCollapsed] = useState(false);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState(null);
  const [dashboardData, setDashboardData] = useState(null);

  const toggle = () => setCollapsed(c => !c);

  // Fetch dashboard data on component mount
  useEffect(() => {
    const loadDashboard = async () => {
      try {
        setLoading(true);
        const data = await dashboardService.fetchDashboard();
        setDashboardData(data);
        setError(null);
      } catch (err) {
        console.error('Failed to load dashboard:', err);
        setError('Failed to load dashboard data. Please try again.');
      } finally {
        setLoading(false);
      }
    };

    loadDashboard();
  }, []);

  // Transform dashboard data to stat cards format
  const stats = dashboardData ? [
    {
      title: 'Monthly Spend',
      value: `$${dashboardData.monthlySpend?.toLocaleString('en-US', { minimumFractionDigits: 2, maximumFractionDigits: 2 }) || '0.00'}`,
      delta: `Current`,
      icon: '💸'
    },
    {
      title: 'Daily Avg Spend',
      value: `$${dashboardData.dailySpend?.toLocaleString('en-US', { minimumFractionDigits: 2, maximumFractionDigits: 2 }) || '0.00'}`,
      delta: 'Avg per day',
      icon: '📊'
    },
    {
      title: 'Potential Savings',
      value: `$${dashboardData.monthlySavings?.toLocaleString('en-US', { minimumFractionDigits: 2, maximumFractionDigits: 2 }) || '0.00'}`,
      delta: 'From recommendations',
      icon: '💰'
    },
    {
      title: 'Active Anomalies',
      value: dashboardData.anomalyCount || '0',
      delta: 'Alerts detected',
      icon: '⚠️'
    }
  ] : [];

  // Transform cost history for trend chart (last 12 months as numeric values)
  const costTrend = dashboardData?.costHistory?.map(h => parseFloat(h.totalCost)) || [];

  // Generate utilization trend from services data
  const utilizationTrend = dashboardData?.services?.map(s => {
    // Map resource count to percentage (0-100%)
    return Math.min((s.resourceCount / 100) * 100, 100);
  }) || [];

  if (loading) {
    return (
      <div className={`cc-dashboard ${collapsed ? 'sidebar-collapsed' : ''}`}>
        <Sidebar collapsed={collapsed} />
        <div className="cc-main">
          <Navbar onToggle={toggle} />
          <main className="cc-content">
            <div style={{ textAlign: 'center', padding: '40px', fontSize: '18px', color: '#666' }}>
              Loading dashboard data...
            </div>
          </main>
        </div>
      </div>
    );
  }

  if (error) {
    return (
      <div className={`cc-dashboard ${collapsed ? 'sidebar-collapsed' : ''}`}>
        <Sidebar collapsed={collapsed} />
        <div className="cc-main">
          <Navbar onToggle={toggle} />
          <main className="cc-content">
            <div style={{ textAlign: 'center', padding: '40px', fontSize: '18px', color: '#dc2626' }}>
              {error}
            </div>
          </main>
        </div>
      </div>
    );
  }

  return (
    <div className={`cc-dashboard ${collapsed ? 'sidebar-collapsed' : ''}`}>
      <Sidebar collapsed={collapsed} />
      <div className="cc-main">
        <Navbar onToggle={toggle} />

        <main className="cc-content">
          {/* Account Info Header */}
          {dashboardData && (
            <div style={{ marginBottom: '24px', padding: '16px', backgroundColor: '#f3f4f6', borderRadius: '8px' }}>
              <h2 style={{ margin: '0 0 8px 0', fontSize: '20px', fontWeight: '600' }}>
                {dashboardData.accountName}
              </h2>
              <p style={{ margin: '0', fontSize: '14px', color: '#666' }}>
                Account: {dashboardData.accountNumber} | Region: {dashboardData.region} | Status: {dashboardData.status}
              </p>
            </div>
          )}

          {/* Key Metrics Section */}
          <section className="cc-stats">
            {stats.map((s, idx) => (
              <StatCard
                key={idx}
                title={s.title}
                value={s.value}
                delta={s.delta}
                icon={s.icon}
              />
            ))}
          </section>

          {/* Charts Section */}
          <section className="cc-charts">
            <div className="cc-card">
              <h3>Monthly Cost Trend</h3>
              {costTrend.length > 0 ? (
                <Sparkline data={costTrend} width={600} height={120} stroke="#2563EB" />
              ) : (
                <p style={{ color: '#999' }}>No cost history available</p>
              )}
            </div>

            <div className="cc-card">
              <h3>Service Utilization</h3>
              {utilizationTrend.length > 0 ? (
                <Sparkline data={utilizationTrend} width={600} height={120} stroke="#10B981" />
              ) : (
                <p style={{ color: '#999' }}>No service data available</p>
              )}
            </div>
          </section>

          {/* Services Breakdown */}
          {dashboardData?.services && dashboardData.services.length > 0 && (
            <section style={{ marginTop: '32px' }}>
              <h3 style={{ marginTop: '0', marginBottom: '16px', fontSize: '18px', fontWeight: '600' }}>
                Service Costs Breakdown
              </h3>
              <div style={{ display: 'grid', gridTemplateColumns: 'repeat(auto-fit, minmax(250px, 1fr))', gap: '16px' }}>
                {dashboardData.services.map((service) => (
                  <div key={service.id} className="cc-card" style={{ padding: '16px' }}>
                    <h4 style={{ margin: '0 0 12px 0', fontSize: '16px' }}>{service.serviceName}</h4>
                    <div style={{ display: 'grid', gap: '8px', fontSize: '14px' }}>
                      <div>
                        <span style={{ color: '#666' }}>Resources:</span>
                        <span style={{ float: 'right', fontWeight: '500' }}>{service.resourceCount}</span>
                      </div>
                      <div>
                        <span style={{ color: '#666' }}>Monthly:</span>
                        <span style={{ float: 'right', fontWeight: '500' }}>
                          ${service.monthlyCost?.toLocaleString('en-US', { minimumFractionDigits: 2, maximumFractionDigits: 2 })}
                        </span>
                      </div>
                      <div>
                        <span style={{ color: '#666' }}>Daily:</span>
                        <span style={{ float: 'right', fontWeight: '500' }}>
                          ${service.dailyCost?.toLocaleString('en-US', { minimumFractionDigits: 2, maximumFractionDigits: 2 })}
                        </span>
                      </div>
                      <div>
                        <span style={{ color: '#666' }}>Status:</span>
                        <span style={{
                          float: 'right',
                          fontWeight: '500',
                          color: service.status === 'ACTIVE' ? '#10B981' : '#F59E0B'
                        }}>
                          {service.status}
                        </span>
                      </div>
                    </div>
                  </div>
                ))}
              </div>
            </section>
          )}

          {/* Recommendations Section */}
          {dashboardData?.recommendations && dashboardData.recommendations.length > 0 && (
            <section style={{ marginTop: '32px' }}>
              <h3 style={{ marginTop: '0', marginBottom: '16px', fontSize: '18px', fontWeight: '600' }}>
                Cost Optimization Recommendations
              </h3>
              <div style={{ display: 'grid', gap: '12px' }}>
                {dashboardData.recommendations.slice(0, 3).map((rec) => (
                  <div key={rec.id} className="cc-card" style={{ padding: '16px', borderLeft: `4px solid ${rec.priority === 'HIGH' ? '#DC2626' : rec.priority === 'MEDIUM' ? '#F59E0B' : '#10B981'}` }}>
                    <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'start', marginBottom: '8px' }}>
                      <h4 style={{ margin: '0', fontSize: '15px' }}>{rec.title}</h4>
                      <span style={{
                        fontSize: '12px',
                        padding: '4px 8px',
                        borderRadius: '4px',
                        backgroundColor: rec.priority === 'HIGH' ? '#FEE2E2' : rec.priority === 'MEDIUM' ? '#FEF3C7' : '#ECFDF5',
                        color: rec.priority === 'HIGH' ? '#DC2626' : rec.priority === 'MEDIUM' ? '#D97706' : '#059669'
                      }}>
                        {rec.priority}
                      </span>
                    </div>
                    <p style={{ margin: '8px 0 12px 0', fontSize: '13px', color: '#666', lineHeight: '1.5' }}>
                      {rec.description}
                    </p>
                    <div style={{ fontSize: '12px', color: '#059669', fontWeight: '500' }}>
                      Potential Savings: ${rec.estimatedMonthlySavings?.toLocaleString('en-US', { minimumFractionDigits: 2, maximumFractionDigits: 2 })}/month
                    </div>
                  </div>
                ))}
              </div>
            </section>
          )}

          {/* Budget Alerts Section */}
          {dashboardData?.alerts && dashboardData.alerts.length > 0 && (
            <section style={{ marginTop: '32px', marginBottom: '32px' }}>
              <h3 style={{ marginTop: '0', marginBottom: '16px', fontSize: '18px', fontWeight: '600' }}>
                Budget Alerts
              </h3>
              <div style={{ display: 'grid', gap: '12px' }}>
                {dashboardData.alerts.map((alert) => (
                  <div key={alert.id} className="cc-card" style={{
                    padding: '16px',
                    backgroundColor: alert.alertType === 'BUDGET_EXCEEDED' ? '#FEF2F2' : '#FFFBEB'
                  }}>
                    <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center' }}>
                      <div>
                        <h4 style={{ margin: '0 0 4px 0', fontSize: '15px' }}>{alert.alertTitle}</h4>
                        <p style={{ margin: '0', fontSize: '12px', color: '#666' }}>Type: {alert.alertType}</p>
                      </div>
                      <div style={{ textAlign: 'right', fontSize: '13px' }}>
                        <div style={{ color: '#DC2626', fontWeight: '600' }}>
                          ${alert.currentSpending?.toLocaleString('en-US', { minimumFractionDigits: 2, maximumFractionDigits: 2 })}
                        </div>
                        <div style={{ fontSize: '12px', color: '#666' }}>
                          Budget: ${alert.budgetLimit?.toLocaleString('en-US', { minimumFractionDigits: 2, maximumFractionDigits: 2 })}
                        </div>
                      </div>
                    </div>
                  </div>
                ))}
              </div>
            </section>
          )}
        </main>
      </div>
    </div>
  );
};

export default Dashboard;
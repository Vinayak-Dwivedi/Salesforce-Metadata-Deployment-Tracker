import { useState, useEffect } from 'react';
import { useNavigate } from 'react-router-dom';
import { Chart as ChartJS, ArcElement, Tooltip, Legend, CategoryScale, LinearScale, BarElement } from 'chart.js';
import { Doughnut, Bar } from 'react-chartjs-2';
import api from '../api/axiosConfig';

ChartJS.register(ArcElement, Tooltip, Legend, CategoryScale, LinearScale, BarElement);

export default function Dashboard() {
  const [stats, setStats] = useState(null);
  const [recent, setRecent] = useState([]);
  const navigate = useNavigate();

  useEffect(() => {
    api.get('/deployments/stats').then(r => setStats(r.data)).catch(() => setStats({ total: 0, success: 0, failed: 0, pending: 0, inProgress: 0, rollback: 0, successRate: 0 }));
    api.get('/deployments?page=0&size=5').then(r => setRecent(r.data?.content || [])).catch(() => {});
  }, []);

  const statusBadge = (s) => {
    const map = { SUCCESS: 'success', FAILED: 'failed', PENDING: 'pending', IN_PROGRESS: 'in-progress', ROLLBACK: 'rollback', VALIDATING: 'in-progress', CANCELLED: 'failed' };
    return <span className={`badge ${map[s] || 'pending'}`}>{s}</span>;
  };

  const doughnutData = {
    labels: ['Success', 'Failed', 'Pending', 'In Progress', 'Rollback'],
    datasets: [{ data: stats ? [stats.success, stats.failed, stats.pending, stats.inProgress, stats.rollback] : [],
      backgroundColor: ['#10b981', '#ef4444', '#f59e0b', '#3b82f6', '#8b5cf6'],
      borderWidth: 0, borderRadius: 4 }]
  };

  const barData = {
    labels: ['Success', 'Failed', 'Pending', 'In Progress', 'Rollback'],
    datasets: [{ label: 'Deployments', data: stats ? [stats.success, stats.failed, stats.pending, stats.inProgress, stats.rollback] : [],
      backgroundColor: ['rgba(16,185,129,0.7)', 'rgba(239,68,68,0.7)', 'rgba(245,158,11,0.7)', 'rgba(59,130,246,0.7)', 'rgba(139,92,246,0.7)'],
      borderRadius: 6 }]
  };

  const chartOpts = { responsive: true, maintainAspectRatio: false, plugins: { legend: { labels: { color: '#94a3b8', font: { family: 'Inter' } } } },
    scales: { x: { ticks: { color: '#64748b' }, grid: { color: 'rgba(255,255,255,0.05)' } }, y: { ticks: { color: '#64748b' }, grid: { color: 'rgba(255,255,255,0.05)' } } } };

  return (
    <div className="slide-up">
      <div className="page-header"><h2>Dashboard</h2><p>Overview of your Salesforce metadata deployments</p></div>

      <div className="stats-grid">
        {[
          { label: 'Total Deployments', value: stats?.total || 0, color: 'blue', sub: 'All time' },
          { label: 'Success Rate', value: `${stats?.successRate || 0}%`, color: 'green', sub: 'Overall performance' },
          { label: 'Active Deployments', value: stats?.inProgress || 0, color: 'cyan', sub: 'Currently running' },
          { label: 'Failed', value: stats?.failed || 0, color: 'red', sub: 'Need attention' },
          { label: 'Pending', value: stats?.pending || 0, color: 'amber', sub: 'Awaiting start' },
          { label: 'Rollbacks', value: stats?.rollback || 0, color: 'purple', sub: 'Reverted deployments' },
        ].map((s, i) => (
          <div key={i} className={`stat-card ${s.color}`}>
            <div className="stat-label">{s.label}</div>
            <div className="stat-value">{s.value}</div>
            <div className="stat-sub">{s.sub}</div>
          </div>
        ))}
      </div>

      <div className="chart-grid">
        <div className="chart-card"><h3>Deployment Distribution</h3><div style={{ height: 260 }}><Doughnut data={doughnutData} options={{ ...chartOpts, cutout: '65%' }} /></div></div>
        <div className="chart-card"><h3>Status Breakdown</h3><div style={{ height: 260 }}><Bar data={barData} options={chartOpts} /></div></div>
      </div>

      <div className="card">
        <div className="flex-between" style={{ marginBottom: 16 }}>
          <h3 style={{ fontSize: 16, fontWeight: 600 }}>Recent Deployments</h3>
          <button className="btn btn-secondary btn-sm" onClick={() => navigate('/deployments')}>View All →</button>
        </div>
        <div className="table-container" style={{ border: 'none' }}>
          <table>
            <thead><tr><th>Name</th><th>Target Org</th><th>Environment</th><th>Status</th><th>Deployed By</th><th>Date</th></tr></thead>
            <tbody>
              {recent.length === 0 ? (
                <tr><td colSpan="6" style={{ textAlign: 'center', padding: 40, color: 'var(--text-muted)' }}>No deployments yet. Create your first deployment!</td></tr>
              ) : recent.map(d => (
                <tr key={d.id} onClick={() => navigate(`/deployments/${d.id}`)} style={{ cursor: 'pointer' }}>
                  <td style={{ fontWeight: 600 }}>{d.name}</td><td>{d.targetOrg}</td>
                  <td>{d.targetEnvironment}</td><td>{statusBadge(d.status)}</td>
                  <td>{d.deployedBy}</td><td>{new Date(d.createdAt).toLocaleDateString()}</td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      </div>
    </div>
  );
}

import { useState, useEffect } from 'react';
import { useParams, useNavigate } from 'react-router-dom';
import api from '../api/axiosConfig';
import { useAuth } from '../context/AuthContext';

export default function DeploymentDetail() {
  const { id } = useParams();
  const [deployment, setDeployment] = useState(null);
  const [loading, setLoading] = useState(true);
  const { user } = useAuth();
  const navigate = useNavigate();

  const load = () => { api.get(`/deployments/${id}`).then(r => setDeployment(r.data)).catch(() => navigate('/deployments')).finally(() => setLoading(false)); };
  useEffect(() => { load(); }, [id]);

  const updateStatus = async (status) => {
    try { await api.put(`/deployments/${id}/status`, { status }); load(); } catch {}
  };

  const rollback = async () => {
    if (!confirm('Are you sure you want to rollback this deployment?')) return;
    try { await api.post(`/deployments/${id}/rollback`); load(); } catch {}
  };

  const statusBadge = (s) => {
    const map = { SUCCESS: 'success', FAILED: 'failed', PENDING: 'pending', IN_PROGRESS: 'in-progress', ROLLBACK: 'rollback' };
    return <span className={`badge ${map[s] || 'pending'}`}>{s}</span>;
  };

  if (loading) return <div style={{ padding: 40, textAlign: 'center', color: 'var(--text-muted)' }}>Loading...</div>;
  if (!deployment) return null;

  const d = deployment;
  const canModify = user?.role === 'ADMIN' || user?.role === 'DEVELOPER';
  const canRollback = user?.role === 'ADMIN' && (d.status === 'SUCCESS' || d.status === 'FAILED');

  return (
    <div className="slide-up">
      <div className="flex-between page-header">
        <div>
          <button className="text-link" onClick={() => navigate('/deployments')} style={{ fontSize: 13, marginBottom: 8, display: 'inline-block' }}>← Back to Deployments</button>
          <h2>{d.name}</h2>
          <p>{d.description || 'No description'}</p>
        </div>
        <div className="flex gap-2">
          {canModify && d.status === 'PENDING' && <button className="btn btn-primary btn-sm" onClick={() => updateStatus('IN_PROGRESS')}>▶ Start</button>}
          {canModify && d.status === 'IN_PROGRESS' && <><button className="btn btn-primary btn-sm" onClick={() => updateStatus('SUCCESS')}>✓ Complete</button><button className="btn btn-danger btn-sm" onClick={() => updateStatus('FAILED')}>✕ Mark Failed</button></>}
          {canRollback && <button className="btn btn-danger btn-sm" onClick={rollback}>↺ Rollback</button>}
        </div>
      </div>

      <div className="stats-grid" style={{ gridTemplateColumns: 'repeat(auto-fit, minmax(180px, 1fr))' }}>
        {[
          { label: 'Status', value: d.status, badge: true },
          { label: 'Source Org', value: d.sourceOrg },
          { label: 'Target Org', value: d.targetOrg },
          { label: 'Source Env', value: d.sourceEnvironment },
          { label: 'Target Env', value: d.targetEnvironment },
          { label: 'Components', value: d.componentCount },
          { label: 'Deployed By', value: d.deployedBy },
          { label: 'Created', value: new Date(d.createdAt).toLocaleString() },
        ].map((item, i) => (
          <div key={i} className="stat-card blue" style={{ padding: 16 }}>
            <div className="stat-label">{item.label}</div>
            <div style={{ marginTop: 6, fontWeight: 600, fontSize: 14 }}>{item.badge ? statusBadge(item.value) : item.value || '—'}</div>
          </div>
        ))}
      </div>

      {d.errorMessage && (
        <div className="card" style={{ borderColor: 'rgba(239,68,68,0.3)', marginBottom: 24 }}>
          <h3 style={{ fontSize: 14, color: 'var(--accent-red)', marginBottom: 8 }}>⚠ Error</h3>
          <p style={{ fontSize: 13, color: 'var(--text-secondary)' }}>{d.errorMessage}</p>
        </div>
      )}

      <div className="card">
        <h3 style={{ fontSize: 16, fontWeight: 600, marginBottom: 16 }}>Metadata Components ({d.components?.length || 0})</h3>
        {!d.components?.length ? (
          <div className="empty-state" style={{ padding: 30 }}><p>No components in this deployment</p></div>
        ) : (
          <div className="table-container" style={{ border: 'none' }}>
            <table>
              <thead><tr><th>Component Name</th><th>Type</th><th>Version</th><th>Status</th><th>Checksum</th></tr></thead>
              <tbody>{d.components.map(c => (
                <tr key={c.id}>
                  <td style={{ fontWeight: 600 }}>{c.componentName}</td>
                  <td><span className="badge in-progress">{c.componentType}</span></td>
                  <td>v{c.version}</td><td>{statusBadge(c.status || 'PENDING')}</td>
                  <td style={{ fontSize: 12, fontFamily: 'monospace', color: 'var(--text-muted)' }}>{c.checksum || '—'}</td>
                </tr>
              ))}</tbody>
            </table>
          </div>
        )}
      </div>
    </div>
  );
}

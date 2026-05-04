import { useState, useEffect } from 'react';
import { useNavigate } from 'react-router-dom';
import api from '../api/axiosConfig';
import { useAuth } from '../context/AuthContext';

const ENVS = ['DEVELOPMENT', 'QA', 'STAGING', 'UAT', 'PRODUCTION', 'SANDBOX', 'SCRATCH_ORG'];
const TYPES = ['APEX_CLASS', 'APEX_TRIGGER', 'LWC', 'AURA_COMPONENT', 'FLOW', 'CUSTOM_OBJECT', 'CUSTOM_FIELD', 'PERMISSION_SET', 'VISUALFORCE_PAGE', 'STATIC_RESOURCE'];

export default function Deployments() {
  const [deployments, setDeployments] = useState([]);
  const [page, setPage] = useState(0);
  const [totalPages, setTotalPages] = useState(0);
  const [filters, setFilters] = useState({ status: '', search: '' });
  const [showModal, setShowModal] = useState(false);
  const [form, setForm] = useState({ name: '', description: '', sourceOrg: '', targetOrg: '', sourceEnvironment: 'DEVELOPMENT', targetEnvironment: 'STAGING', components: [] });
  const [compForm, setCompForm] = useState({ componentName: '', componentType: 'APEX_CLASS' });
  const { user } = useAuth();
  const navigate = useNavigate();

  const load = () => {
    const params = new URLSearchParams({ page, size: 10 });
    if (filters.status) params.set('status', filters.status);
    if (filters.search) params.set('search', filters.search);
    api.get(`/deployments?${params}`).then(r => { setDeployments(r.data?.content || []); setTotalPages(r.data?.totalPages || 0); }).catch(() => {});
  };

  useEffect(() => { load(); }, [page, filters]);

  const handleCreate = async (e) => {
    e.preventDefault();
    try { await api.post('/deployments', form); setShowModal(false); setForm({ name: '', description: '', sourceOrg: '', targetOrg: '', sourceEnvironment: 'DEVELOPMENT', targetEnvironment: 'STAGING', components: [] }); load(); } catch {}
  };

  const addComp = () => {
    if (!compForm.componentName) return;
    setForm({ ...form, components: [...form.components, { ...compForm, version: 1 }] });
    setCompForm({ componentName: '', componentType: 'APEX_CLASS' });
  };

  const statusBadge = (s) => {
    const map = { SUCCESS: 'success', FAILED: 'failed', PENDING: 'pending', IN_PROGRESS: 'in-progress', ROLLBACK: 'rollback' };
    return <span className={`badge ${map[s] || 'pending'}`}>{s}</span>;
  };

  const canCreate = user?.role === 'ADMIN' || user?.role === 'DEVELOPER';

  return (
    <div className="slide-up">
      <div className="flex-between page-header">
        <div><h2>Deployments</h2><p>Manage Salesforce metadata deployments</p></div>
        {canCreate && <button className="btn btn-primary" onClick={() => setShowModal(true)}>+ New Deployment</button>}
      </div>

      <div className="filters-bar">
        <input className="form-input" placeholder="Search deployments..." value={filters.search}
          onChange={e => { setFilters({ ...filters, search: e.target.value }); setPage(0); }} />
        <select className="form-select" value={filters.status} onChange={e => { setFilters({ ...filters, status: e.target.value }); setPage(0); }}>
          <option value="">All Status</option>
          {['PENDING', 'IN_PROGRESS', 'SUCCESS', 'FAILED', 'ROLLBACK'].map(s => <option key={s} value={s}>{s}</option>)}
        </select>
      </div>

      <div className="table-container">
        <table>
          <thead><tr><th>Name</th><th>Source → Target</th><th>Environment</th><th>Components</th><th>Status</th><th>Deployed By</th><th>Date</th></tr></thead>
          <tbody>
            {deployments.length === 0 ? (
              <tr><td colSpan="7"><div className="empty-state"><div className="icon">🚀</div><h3>No deployments found</h3><p>Create your first deployment to get started</p></div></td></tr>
            ) : deployments.map(d => (
              <tr key={d.id} onClick={() => navigate(`/deployments/${d.id}`)} style={{ cursor: 'pointer' }}>
                <td style={{ fontWeight: 600 }}>{d.name}</td>
                <td style={{ fontSize: 13 }}>{d.sourceOrg} → {d.targetOrg}</td>
                <td style={{ fontSize: 13 }}>{d.sourceEnvironment} → {d.targetEnvironment}</td>
                <td>{d.componentCount}</td>
                <td>{statusBadge(d.status)}</td>
                <td>{d.deployedBy}</td>
                <td style={{ fontSize: 13 }}>{new Date(d.createdAt).toLocaleString()}</td>
              </tr>
            ))}
          </tbody>
        </table>
      </div>

      {totalPages > 1 && (
        <div className="flex gap-2" style={{ marginTop: 16, justifyContent: 'center' }}>
          <button className="btn btn-secondary btn-sm" disabled={page === 0} onClick={() => setPage(p => p - 1)}>← Previous</button>
          <span style={{ padding: '6px 12px', color: 'var(--text-muted)', fontSize: 13 }}>Page {page + 1} of {totalPages}</span>
          <button className="btn btn-secondary btn-sm" disabled={page >= totalPages - 1} onClick={() => setPage(p => p + 1)}>Next →</button>
        </div>
      )}

      {showModal && (
        <div className="modal-overlay" onClick={(e) => e.target === e.currentTarget && setShowModal(false)}>
          <div className="modal">
            <h3>Create New Deployment</h3>
            <form onSubmit={handleCreate}>
              <div className="form-group"><label>Deployment Name</label><input className="form-input" required value={form.name} onChange={e => setForm({ ...form, name: e.target.value })} placeholder="e.g., Sprint 24 - Apex Updates" /></div>
              <div className="form-group"><label>Description</label><input className="form-input" value={form.description} onChange={e => setForm({ ...form, description: e.target.value })} placeholder="Optional description" /></div>
              <div style={{ display: 'grid', gridTemplateColumns: '1fr 1fr', gap: 12 }}>
                <div className="form-group"><label>Source Org</label><input className="form-input" required value={form.sourceOrg} onChange={e => setForm({ ...form, sourceOrg: e.target.value })} placeholder="e.g., dev-org-01" /></div>
                <div className="form-group"><label>Target Org</label><input className="form-input" required value={form.targetOrg} onChange={e => setForm({ ...form, targetOrg: e.target.value })} placeholder="e.g., prod-org" /></div>
                <div className="form-group"><label>Source Environment</label><select className="form-select" value={form.sourceEnvironment} onChange={e => setForm({ ...form, sourceEnvironment: e.target.value })}>{ENVS.map(e => <option key={e}>{e}</option>)}</select></div>
                <div className="form-group"><label>Target Environment</label><select className="form-select" value={form.targetEnvironment} onChange={e => setForm({ ...form, targetEnvironment: e.target.value })}>{ENVS.map(e => <option key={e}>{e}</option>)}</select></div>
              </div>
              <div className="form-group" style={{ borderTop: '1px solid var(--border-glass)', paddingTop: 16 }}>
                <label>Metadata Components</label>
                <div className="flex gap-2" style={{ marginBottom: 8 }}>
                  <input className="form-input" placeholder="Component name" value={compForm.componentName} onChange={e => setCompForm({ ...compForm, componentName: e.target.value })} style={{ flex: 1 }} />
                  <select className="form-select" value={compForm.componentType} onChange={e => setCompForm({ ...compForm, componentType: e.target.value })} style={{ width: 160 }}>{TYPES.map(t => <option key={t}>{t}</option>)}</select>
                  <button type="button" className="btn btn-secondary btn-sm" onClick={addComp}>Add</button>
                </div>
                {form.components.map((c, i) => (
                  <div key={i} style={{ display: 'flex', justifyContent: 'space-between', padding: '6px 10px', background: 'var(--bg-glass)', borderRadius: 6, marginBottom: 4, fontSize: 13 }}>
                    <span>{c.componentName} <span style={{ color: 'var(--text-muted)' }}>({c.componentType})</span></span>
                    <span className="text-link" onClick={() => setForm({ ...form, components: form.components.filter((_, j) => j !== i) })}>✕</span>
                  </div>
                ))}
              </div>
              <div className="flex gap-2" style={{ marginTop: 8 }}>
                <button type="submit" className="btn btn-primary" style={{ flex: 1 }}>Create Deployment</button>
                <button type="button" className="btn btn-secondary" onClick={() => setShowModal(false)}>Cancel</button>
              </div>
            </form>
          </div>
        </div>
      )}
    </div>
  );
}

import { useState, useEffect } from 'react';
import api from '../api/axiosConfig';

export default function AuditLogs() {
  const [logs, setLogs] = useState([]);
  const [page, setPage] = useState(0);
  const [totalPages, setTotalPages] = useState(0);
  const [filters, setFilters] = useState({ action: '', entityType: '' });

  useEffect(() => {
    const params = new URLSearchParams({ page, size: 20 });
    if (filters.action) params.set('action', filters.action);
    if (filters.entityType) params.set('entityType', filters.entityType);
    api.get(`/audit/logs?${params}`).then(r => {
      setLogs(r.data?.content || []);
      setTotalPages(r.data?.totalPages || 0);
    }).catch(() => {});
  }, [page, filters]);

  return (
    <div className="slide-up">
      <div className="page-header"><h2>Audit Logs</h2><p>System activity history</p></div>
      <div className="filters-bar">
        <select className="form-select" value={filters.action} onChange={e => { setFilters({...filters, action: e.target.value}); setPage(0); }}>
          <option value="">All Actions</option>
          {['DEPLOY','ROLLBACK','STATUS_CHANGE','LOGIN'].map(a => <option key={a}>{a}</option>)}
        </select>
      </div>
      <div className="table-container">
        <table>
          <thead><tr><th>Timestamp</th><th>Action</th><th>Entity</th><th>Performed By</th><th>Details</th></tr></thead>
          <tbody>
            {logs.length === 0 ? (
              <tr><td colSpan="5" style={{textAlign:'center',padding:40,color:'var(--text-muted)'}}>No audit logs found</td></tr>
            ) : logs.map(l => (
              <tr key={l.id}>
                <td style={{fontSize:13}}>{new Date(l.timestamp).toLocaleString()}</td>
                <td><span className="badge in-progress">{l.action}</span></td>
                <td>{l.entityType}</td>
                <td>{l.performedBy}</td>
                <td style={{fontSize:13,maxWidth:250,overflow:'hidden',textOverflow:'ellipsis',whiteSpace:'nowrap'}}>{l.details||'—'}</td>
              </tr>
            ))}
          </tbody>
        </table>
      </div>
      {totalPages > 1 && (
        <div className="flex gap-2" style={{marginTop:16,justifyContent:'center'}}>
          <button className="btn btn-secondary btn-sm" disabled={page===0} onClick={()=>setPage(p=>p-1)}>← Prev</button>
          <span style={{padding:'6px 12px',color:'var(--text-muted)',fontSize:13}}>Page {page+1}/{totalPages}</span>
          <button className="btn btn-secondary btn-sm" disabled={page>=totalPages-1} onClick={()=>setPage(p=>p+1)}>Next →</button>
        </div>
      )}
    </div>
  );
}

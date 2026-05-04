import { useState, useEffect } from 'react';
import api from '../api/axiosConfig';

export default function Notifications() {
  const [notifs, setNotifs] = useState([]);
  const [page, setPage] = useState(0);
  const [totalPages, setTotalPages] = useState(0);
  const [filter, setFilter] = useState('');

  const load = () => {
    const params = new URLSearchParams({ page, size: 20 });
    if (filter) params.set('status', filter);
    api.get(`/notifications?${params}`).then(r => {
      setNotifs(r.data?.content || []);
      setTotalPages(r.data?.totalPages || 0);
    }).catch(() => {});
  };

  useEffect(() => { load(); }, [page, filter]);

  const markRead = async (id) => {
    await api.patch(`/notifications/${id}/read`);
    load();
  };

  const icon = (type) => {
    const map = { DEPLOYMENT_CREATED: '🚀', DEPLOYMENT_SUCCESS: '✅', DEPLOYMENT_FAILED: '❌', ROLLBACK_INITIATED: '↺' };
    return map[type] || '🔔';
  };

  return (
    <div className="slide-up">
      <div className="page-header"><h2>Notifications</h2><p>Your deployment notifications</p></div>
      <div className="filters-bar">
        <select className="form-select" value={filter} onChange={e => { setFilter(e.target.value); setPage(0); }}>
          <option value="">All</option>
          <option value="UNREAD">Unread</option>
          <option value="READ">Read</option>
        </select>
      </div>
      <div className="card" style={{ padding: 0 }}>
        {notifs.length === 0 ? (
          <div className="empty-state"><div className="icon">🔔</div><h3>No notifications</h3></div>
        ) : notifs.map(n => (
          <div key={n.id} className={`notif-item ${n.status === 'UNREAD' ? 'unread' : ''}`} onClick={() => n.status === 'UNREAD' && markRead(n.id)}>
            <div className="notif-icon" style={{ background: 'var(--bg-glass)' }}>{icon(n.type)}</div>
            <div className="notif-body">
              <div className="notif-title">{n.title}</div>
              <div className="notif-message">{n.message}</div>
              <div className="notif-time">{new Date(n.createdAt).toLocaleString()}</div>
            </div>
            {n.status === 'UNREAD' && <div style={{ width: 8, height: 8, borderRadius: '50%', background: 'var(--accent-blue)', marginTop: 4 }} />}
          </div>
        ))}
      </div>
      {totalPages > 1 && (
        <div className="flex gap-2" style={{ marginTop: 16, justifyContent: 'center' }}>
          <button className="btn btn-secondary btn-sm" disabled={page === 0} onClick={() => setPage(p => p - 1)}>← Prev</button>
          <span style={{ padding: '6px 12px', color: 'var(--text-muted)', fontSize: 13 }}>Page {page + 1}/{totalPages}</span>
          <button className="btn btn-secondary btn-sm" disabled={page >= totalPages - 1} onClick={() => setPage(p => p + 1)}>Next →</button>
        </div>
      )}
    </div>
  );
}

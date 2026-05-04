import { NavLink, Outlet, useNavigate } from 'react-router-dom';
import { useAuth } from '../context/AuthContext';

export default function Layout() {
  const { user, logout } = useAuth();
  const navigate = useNavigate();

  const handleLogout = () => { logout(); navigate('/login'); };

  const navItems = [
    { to: '/', icon: '📊', label: 'Dashboard', end: true },
    { to: '/deployments', icon: '🚀', label: 'Deployments' },
    { to: '/audit', icon: '📋', label: 'Audit Logs', role: 'ADMIN' },
    { to: '/notifications', icon: '🔔', label: 'Notifications' },
  ];

  return (
    <div className="app-layout">
      <aside className="sidebar">
        <div className="sidebar-logo">
          <div className="logo-icon">SF</div>
          <div><h1>SFDC Tracker</h1><span>Deployment Manager</span></div>
        </div>
        <nav className="sidebar-nav">
          {navItems.filter(i => !i.role || i.role === user?.role).map(item => (
            <NavLink key={item.to} to={item.to} end={item.end}
              className={({ isActive }) => `nav-item ${isActive ? 'active' : ''}`}>
              <span className="icon">{item.icon}</span>{item.label}
            </NavLink>
          ))}
        </nav>
        <div className="sidebar-footer">
          <div style={{ padding: '8px 12px', marginBottom: '8px' }}>
            <div style={{ fontSize: '14px', fontWeight: 600 }}>{user?.username}</div>
            <div style={{ fontSize: '12px', color: 'var(--text-muted)' }}>{user?.role} • {user?.email}</div>
          </div>
          <button className="nav-item" onClick={handleLogout}>
            <span className="icon">🚪</span>Logout
          </button>
        </div>
      </aside>
      <main className="main-content fade-in"><Outlet /></main>
    </div>
  );
}

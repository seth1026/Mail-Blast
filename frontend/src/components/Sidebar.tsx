import React from 'react';
import { NavLink } from 'react-router-dom';
import { LayoutDashboard, Send, Users, FileText, Settings, LogOut } from 'lucide-react';
import { removeAuthToken } from '../lib/api';

export const Sidebar: React.FC = () => {
  const handleLogout = () => {
    removeAuthToken();
    window.location.href = '/login';
  };

  return (
    <aside style={styles.sidebar}>
      <div style={styles.logo}>
        <Send size={24} color="var(--color-primary)" />
        <span style={styles.logoText}>Mail-Blast</span>
      </div>
      
      <nav style={styles.nav}>
        <NavLink to="/" style={({ isActive }) => (isActive ? { ...styles.navItem, ...styles.active } : styles.navItem)} end>
          <LayoutDashboard size={20} /> Dashboard
        </NavLink>
        <NavLink to="/campaigns" style={({ isActive }) => (isActive ? { ...styles.navItem, ...styles.active } : styles.navItem)}>
          <Send size={20} /> Campaigns
        </NavLink>
        <NavLink to="/lists" style={({ isActive }) => (isActive ? { ...styles.navItem, ...styles.active } : styles.navItem)}>
          <Users size={20} /> Recipient Lists
        </NavLink>
        <NavLink to="/templates" style={({ isActive }) => (isActive ? { ...styles.navItem, ...styles.active } : styles.navItem)}>
          <FileText size={20} /> Templates
        </NavLink>
        <NavLink to="/settings" style={({ isActive }) => (isActive ? { ...styles.navItem, ...styles.active } : styles.navItem)}>
          <Settings size={20} /> Settings
        </NavLink>
      </nav>

      <div style={styles.footer}>
        <button onClick={handleLogout} style={styles.logoutBtn}>
          <LogOut size={20} /> Logout
        </button>
      </div>
    </aside>
  );
};

const styles = {
  sidebar: {
    width: 'var(--sidebar-width)',
    height: '100vh',
    position: 'fixed' as const,
    left: 0,
    top: 0,
    backgroundColor: 'var(--color-bg-card)',
    borderRight: '1px solid var(--color-border)',
    display: 'flex',
    flexDirection: 'column' as const,
    zIndex: 100,
  },
  logo: {
    height: 'var(--topbar-height)',
    display: 'flex',
    alignItems: 'center',
    padding: '0 1.5rem',
    gap: '0.75rem',
    borderBottom: '1px solid var(--color-border)',
  },
  logoText: {
    fontSize: '1.25rem',
    fontWeight: 700,
    color: 'var(--color-text-main)',
    letterSpacing: '-0.025em',
  },
  nav: {
    padding: '1.5rem 1rem',
    display: 'flex',
    flexDirection: 'column' as const,
    gap: '0.25rem',
    flex: 1,
  },
  navItem: {
    display: 'flex',
    alignItems: 'center',
    gap: '0.75rem',
    padding: '0.75rem 1rem',
    borderRadius: 'var(--radius-md)',
    color: 'var(--color-text-muted)',
    fontWeight: 500,
    transition: 'all var(--transition-fast)',
  },
  active: {
    backgroundColor: 'var(--color-primary-light)',
    color: 'var(--color-primary)',
  },
  footer: {
    padding: '1.5rem 1rem',
    borderTop: '1px solid var(--color-border)',
  },
  logoutBtn: {
    display: 'flex',
    alignItems: 'center',
    gap: '0.75rem',
    padding: '0.75rem 1rem',
    width: '100%',
    borderRadius: 'var(--radius-md)',
    color: 'var(--color-text-muted)',
    fontWeight: 500,
    transition: 'all var(--transition-fast)',
  }
};

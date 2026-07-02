import React from 'react';
import { Bell, User } from 'lucide-react';

export const Topbar: React.FC = () => {
  return (
    <header style={styles.topbar}>
      <div style={styles.search}>
        {/* Placeholder for future search */}
      </div>
      <div style={styles.actions}>
        <button style={styles.iconBtn}>
          <Bell size={20} />
        </button>
        <div style={styles.avatar}>
          <User size={20} color="var(--color-primary)" />
        </div>
      </div>
    </header>
  );
};

const styles = {
  topbar: {
    height: 'var(--topbar-height)',
    backgroundColor: 'var(--color-bg-card)',
    borderBottom: '1px solid var(--color-border)',
    display: 'flex',
    alignItems: 'center',
    justifyContent: 'space-between',
    padding: '0 2rem',
    position: 'sticky' as const,
    top: 0,
    zIndex: 90,
  },
  search: {
    flex: 1,
  },
  actions: {
    display: 'flex',
    alignItems: 'center',
    gap: '1.5rem',
  },
  iconBtn: {
    color: 'var(--color-text-muted)',
    display: 'flex',
    alignItems: 'center',
    justifyContent: 'center',
    width: '40px',
    height: '40px',
    borderRadius: 'var(--radius-full)',
    transition: 'background-color var(--transition-fast)',
  },
  avatar: {
    width: '40px',
    height: '40px',
    borderRadius: 'var(--radius-full)',
    backgroundColor: 'var(--color-primary-light)',
    display: 'flex',
    alignItems: 'center',
    justifyContent: 'center',
    cursor: 'pointer',
  }
};

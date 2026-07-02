import React from 'react';
import { Settings } from 'lucide-react';

export const Placeholder: React.FC<{ title: string }> = ({ title }) => {
  return (
    <div>
      <div className="page-header">
        <div>
          <h1 className="page-title">{title}</h1>
          <p className="text-muted">This module is under construction</p>
        </div>
      </div>
      <div className="card" style={styles.card}>
        <div style={styles.iconBox}>
          <Settings size={48} color="var(--color-primary)" />
        </div>
        <h2 style={styles.heading}>Coming Soon</h2>
        <p style={styles.text}>The {title} module will be implemented in the next phase.</p>
      </div>
    </div>
  );
};

const styles = {
  card: {
    display: 'flex',
    flexDirection: 'column' as const,
    alignItems: 'center',
    justifyContent: 'center',
    padding: '4rem',
    textAlign: 'center' as const,
  },
  iconBox: {
    marginBottom: '1.5rem',
    animation: 'spin 4s linear infinite',
  },
  heading: {
    fontSize: '1.25rem',
    fontWeight: 600,
    marginBottom: '0.5rem',
  },
  text: {
    color: 'var(--color-text-muted)',
  }
};

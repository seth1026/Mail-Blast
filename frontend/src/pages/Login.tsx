import React, { useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { Send, Terminal } from 'lucide-react';
import { apiFetch, setAuthToken } from '../lib/api';

export const Login: React.FC = () => {
  const [loading, setLoading] = useState(false);
  const navigate = useNavigate();

  const handleDevLogin = async () => {
    try {
      setLoading(true);
      const data = await apiFetch<{ token: string }>('/dev/login?email=test@example.com', {
        method: 'POST'
      });
      setAuthToken(data.token);
      navigate('/');
    } catch (err) {
      alert('Failed to login. Is the backend running?');
    } finally {
      setLoading(false);
    }
  };

  return (
    <div style={styles.container}>
      <div style={styles.card} className="card">
        <div style={styles.header}>
          <div style={styles.iconWrapper}>
            <Send size={32} color="var(--color-primary)" />
          </div>
          <h1 style={styles.title}>Welcome to Mail-Blast</h1>
          <p className="text-muted">Production-grade SaaS email outreach</p>
        </div>

        <div style={styles.actions}>
          <button 
            className="btn btn-primary" 
            style={styles.btnFull}
            onClick={handleDevLogin}
            disabled={loading}
          >
            <Terminal size={18} />
            {loading ? 'Authenticating...' : 'Login as Dev User'}
          </button>
        </div>
      </div>
    </div>
  );
};

const styles = {
  container: {
    minHeight: '100vh',
    display: 'flex',
    alignItems: 'center',
    justifyContent: 'center',
    backgroundColor: 'var(--color-bg-main)',
    padding: '2rem',
  },
  card: {
    width: '100%',
    maxWidth: '400px',
    padding: '3rem 2rem',
    display: 'flex',
    flexDirection: 'column' as const,
    alignItems: 'center',
    gap: '2rem',
  },
  header: {
    display: 'flex',
    flexDirection: 'column' as const,
    alignItems: 'center',
    gap: '1rem',
    textAlign: 'center' as const,
  },
  iconWrapper: {
    width: '64px',
    height: '64px',
    borderRadius: '1rem',
    backgroundColor: 'var(--color-primary-light)',
    display: 'flex',
    alignItems: 'center',
    justifyContent: 'center',
    marginBottom: '0.5rem',
  },
  title: {
    fontSize: '1.5rem',
    fontWeight: 700,
    color: 'var(--color-text-main)',
  },
  actions: {
    width: '100%',
  },
  btnFull: {
    width: '100%',
  }
};

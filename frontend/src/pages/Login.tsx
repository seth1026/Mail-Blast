import React, { useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { Send } from 'lucide-react';
import { GoogleLogin } from '@react-oauth/google';
import { apiFetch, setAuthToken } from '../lib/api';

export const Login: React.FC = () => {
  const [loading, setLoading] = useState(false);
  const navigate = useNavigate();

  const handleGoogleSuccess = async (credentialResponse: any) => {
    try {
      setLoading(true);
      const data = await apiFetch<{ accessToken: string }>('/auth/google', {
        method: 'POST',
        body: JSON.stringify({ token: credentialResponse.credential })
      });
      setAuthToken(data.accessToken);
      navigate('/');
    } catch (err: any) {
      alert(`Login failed: ${err.message}`);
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
          <div style={{ display: 'flex', justifyContent: 'center', width: '100%' }}>
            {loading ? (
              <div style={{ padding: '0.75rem', color: 'var(--color-text-muted)' }}>Authenticating...</div>
            ) : (
              <GoogleLogin
                onSuccess={handleGoogleSuccess}
                onError={() => alert('Google Login Failed')}
                theme="outline"
                size="large"
                shape="rectangular"
                width="300"
              />
            )}
          </div>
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

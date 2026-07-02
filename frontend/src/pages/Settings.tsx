import React, { useState, useEffect } from 'react';
import { useQuery } from '@tanstack/react-query';
import { Mail, Shield, CheckCircle, AlertCircle } from 'lucide-react';
import { apiFetch } from '../lib/api';

export const Settings: React.FC = () => {
  const [loading, setLoading] = useState(false);
  const [success, setSuccess] = useState(false);
  const [error, setError] = useState<string | null>(null);

  const hasProcessedCode = React.useRef(false);

  const { data: gmailStatus, refetch: refetchGmailStatus } = useQuery({
    queryKey: ['gmailStatus'],
    queryFn: () => apiFetch<{connected: boolean, email: string}>('/oauth/gmail/status')
  });

  // Check if we are returning from Google OAuth
  useEffect(() => {
    const params = new URLSearchParams(window.location.search);
    const code = params.get('code');
    
    if (code && !hasProcessedCode.current) {
      hasProcessedCode.current = true;
      handleCallback(code);
    }
  }, []);

  const handleCallback = async (code: string) => {
    try {
      setLoading(true);
      await apiFetch('/oauth/gmail/callback', {
        method: 'POST',
        body: JSON.stringify({ code })
      });
      setSuccess(true);
      await refetchGmailStatus();
      // Clean up URL
      window.history.replaceState({}, document.title, '/settings');
    } catch (err: any) {
      setError(err.message || 'Failed to connect Gmail account.');
    } finally {
      setLoading(false);
    }
  };

  const handleConnectGmail = async () => {
    try {
      setLoading(true);
      setError(null);
      const url = await apiFetch<string>('/oauth/gmail/connect');
      window.location.href = url;
    } catch (err: any) {
      setError(err.message || 'Failed to get connection URL.');
      setLoading(false);
    }
  };

  return (
    <div style={styles.container}>
      <div style={styles.header}>
        <h1 style={styles.title}>Settings</h1>
        <p className="text-muted">Manage your workspace configuration</p>
      </div>

      <div style={styles.content}>
        <div className="card" style={styles.card}>
          <div style={styles.cardHeader}>
            <div style={styles.iconWrapper}>
              <Mail size={24} color="var(--color-primary)" />
            </div>
            <div>
              <h2 style={styles.cardTitle}>Email Integration</h2>
              <p className="text-muted" style={{ margin: 0, fontSize: '0.875rem' }}>
                Connect your Gmail account to send outreach emails directly from your inbox.
              </p>
            </div>
          </div>

          <div style={styles.cardBody}>
            {success && (
              <div style={{...styles.alert, ...styles.alertSuccess}}>
                <CheckCircle size={20} />
                <span>Gmail account connected successfully!</span>
              </div>
            )}

            {error && (
              <div style={{...styles.alert, ...styles.alertError}}>
                <AlertCircle size={20} />
                <span>{error}</span>
              </div>
            )}

            <div style={styles.integrationBox}>
              <div style={styles.integrationInfo}>
                <Shield size={20} className="text-muted" />
                <div>
                  <h3 style={{ margin: 0, fontSize: '1rem', fontWeight: 600 }}>Google Workspace (Gmail)</h3>
                  <p className="text-muted" style={{ margin: 0, fontSize: '0.875rem' }}>
                    {gmailStatus?.connected ? `Connected as ${gmailStatus.email}` : 'OAuth 2.0 Secure Connection'}
                  </p>
                </div>
              </div>
              
              {gmailStatus?.connected ? (
                <div style={{ display: 'flex', alignItems: 'center', gap: '0.5rem', color: 'var(--color-success)', fontWeight: 500 }}>
                  <CheckCircle size={18} /> Connected
                </div>
              ) : (
                <button 
                  className="btn btn-primary" 
                  onClick={handleConnectGmail}
                  disabled={loading}
                >
                  {loading ? 'Connecting...' : 'Connect Account'}
                </button>
              )}
            </div>
          </div>
        </div>
      </div>
    </div>
  );
};

const styles = {
  container: {
    maxWidth: '800px',
  },
  header: {
    marginBottom: '2rem',
  },
  title: {
    fontSize: '2rem',
    fontWeight: 700,
    color: 'var(--color-text-main)',
    margin: '0 0 0.5rem 0',
  },
  content: {
    display: 'flex',
    flexDirection: 'column' as const,
    gap: '1.5rem',
  },
  card: {
    padding: '0',
    overflow: 'hidden',
  },
  cardHeader: {
    padding: '1.5rem',
    borderBottom: '1px solid var(--color-border)',
    display: 'flex',
    alignItems: 'center',
    gap: '1rem',
  },
  iconWrapper: {
    width: '48px',
    height: '48px',
    borderRadius: '12px',
    backgroundColor: 'var(--color-primary-light)',
    display: 'flex',
    alignItems: 'center',
    justifyContent: 'center',
  },
  cardTitle: {
    fontSize: '1.25rem',
    fontWeight: 600,
    margin: '0 0 0.25rem 0',
    color: 'var(--color-text-main)',
  },
  cardBody: {
    padding: '1.5rem',
  },
  integrationBox: {
    display: 'flex',
    alignItems: 'center',
    justifyContent: 'space-between',
    padding: '1.5rem',
    backgroundColor: 'var(--color-bg-secondary)',
    borderRadius: '8px',
    border: '1px solid var(--color-border)',
  },
  integrationInfo: {
    display: 'flex',
    alignItems: 'center',
    gap: '1rem',
  },
  alert: {
    display: 'flex',
    alignItems: 'center',
    gap: '0.75rem',
    padding: '1rem',
    borderRadius: '8px',
    marginBottom: '1.5rem',
    fontSize: '0.875rem',
    fontWeight: 500,
  },
  alertSuccess: {
    backgroundColor: 'rgba(34, 197, 94, 0.1)',
    color: '#22c55e',
    border: '1px solid rgba(34, 197, 94, 0.2)',
  },
  alertError: {
    backgroundColor: 'rgba(239, 68, 68, 0.1)',
    color: '#ef4444',
    border: '1px solid rgba(239, 68, 68, 0.2)',
  }
};

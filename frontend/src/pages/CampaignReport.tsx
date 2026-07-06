import React, { useState } from 'react';
import { useParams, useNavigate } from 'react-router-dom';
import { useQuery } from '@tanstack/react-query';
import { ArrowLeft, Users, Mail, Eye, MessageSquare, CheckCircle, Clock, X } from 'lucide-react';
import { apiFetch } from '../lib/api';
import type { Campaign, PageResponse } from '../lib/api';

interface CampaignRecipient {
  id: string;
  campaignId: string;
  recipient: {
    id: string;
    email: string;
    firstName: string;
    lastName: string;
    company: string;
    role: string;
  };
  status: string;
  sentAt?: string;
  openedAt?: string;
  openCount: number;
  replied: boolean;
  repliedAt?: string;
  replyBody?: string;
}

export const CampaignReport: React.FC = () => {
  const { id } = useParams<{ id: string }>();
  const navigate = useNavigate();
  const [selectedReply, setSelectedReply] = useState<string | null>(null);

  const { data: campaign, isLoading: loadingCampaign } = useQuery({
    queryKey: ['campaign', id],
    queryFn: () => apiFetch<Campaign>(`/campaigns/${id}`)
  });

  const { data: recipientsPage, isLoading: loadingRecipients } = useQuery({
    queryKey: ['campaignRecipients', id],
    queryFn: () => apiFetch<PageResponse<CampaignRecipient>>(`/campaigns/${id}/recipients?size=1000`)
  });

  if (loadingCampaign || loadingRecipients) {
    return <div style={{ padding: '2rem' }}>Loading report...</div>;
  }

  if (!campaign || !recipientsPage) {
    return <div style={{ padding: '2rem' }}>Error loading data.</div>;
  }

  const recipients = recipientsPage.content;
  const totalRecipients = recipients.length;
  const totalSent = recipients.filter(r => ['SENT', 'COMPLETED', 'OPENED', 'REPLIED'].includes(r.status)).length;
  const totalOpened = recipients.filter(r => r.openCount > 0).length;
  const totalReplied = recipients.filter(r => r.replied).length;

  const openRate = totalSent > 0 ? Math.round((totalOpened / totalSent) * 100) : 0;
  const replyRate = totalSent > 0 ? Math.round((totalReplied / totalSent) * 100) : 0;

  const formatDate = (dateString?: string) => {
    if (!dateString) return '-';
    return new Date(dateString).toLocaleString();
  };

  return (
    <div style={styles.container}>
      <div style={styles.header}>
        <div style={{ display: 'flex', alignItems: 'center', gap: '1rem' }}>
          <button className="btn btn-secondary" onClick={() => navigate('/campaigns')} style={{ padding: '0.5rem' }}>
            <ArrowLeft size={20} />
          </button>
          <div>
            <h1 style={styles.title}>{campaign.name} - Report</h1>
            <p className="text-muted" style={{ margin: 0 }}>Subject: {campaign.subject}</p>
          </div>
        </div>
      </div>

      <div style={styles.metricsGrid}>
        <div className="card" style={styles.metricCard}>
          <div style={{ ...styles.metricIcon, backgroundColor: 'rgba(99, 102, 241, 0.1)', color: 'var(--color-primary)' }}>
            <Users size={24} />
          </div>
          <div>
            <div style={styles.metricLabel}>Total Recipients</div>
            <div style={styles.metricValue}>{totalRecipients}</div>
          </div>
        </div>

        <div className="card" style={styles.metricCard}>
          <div style={{ ...styles.metricIcon, backgroundColor: 'rgba(14, 165, 233, 0.1)', color: '#0ea5e9' }}>
            <Mail size={24} />
          </div>
          <div>
            <div style={styles.metricLabel}>Sent</div>
            <div style={styles.metricValue}>{totalSent}</div>
          </div>
        </div>

        <div className="card" style={styles.metricCard}>
          <div style={{ ...styles.metricIcon, backgroundColor: 'rgba(34, 197, 94, 0.1)', color: 'var(--color-success)' }}>
            <Eye size={24} />
          </div>
          <div>
            <div style={styles.metricLabel}>Open Rate</div>
            <div style={styles.metricValue}>{openRate}% <span style={{fontSize: '0.875rem', fontWeight: 400, color: 'var(--color-text-muted)'}}>({totalOpened})</span></div>
          </div>
        </div>

        <div className="card" style={styles.metricCard}>
          <div style={{ ...styles.metricIcon, backgroundColor: 'rgba(168, 85, 247, 0.1)', color: '#a855f7' }}>
            <MessageSquare size={24} />
          </div>
          <div>
            <div style={styles.metricLabel}>Reply Rate</div>
            <div style={styles.metricValue}>{replyRate}% <span style={{fontSize: '0.875rem', fontWeight: 400, color: 'var(--color-text-muted)'}}>({totalReplied})</span></div>
          </div>
        </div>
      </div>

      <div className="card" style={{ padding: '0', overflow: 'hidden' }}>
        <div style={{ padding: '1.5rem', borderBottom: '1px solid var(--color-border)' }}>
          <h2 style={{ fontSize: '1.25rem', fontWeight: 600, margin: 0 }}>Recipient Activity</h2>
        </div>
        <div style={{ overflowX: 'auto' }}>
          <table className="table">
            <thead>
              <tr>
                <th>Recipient</th>
                <th>Company / Role</th>
                <th>Status</th>
                <th>Opened At</th>
                <th>Replied At</th>
                <th style={{ textAlign: 'right' }}>Actions</th>
              </tr>
            </thead>
            <tbody>
              {recipients.map((cr) => (
                <tr key={cr.id}>
                  <td>
                    <div style={{ fontWeight: 500 }}>{cr.recipient.firstName} {cr.recipient.lastName}</div>
                    <div className="text-muted" style={{ fontSize: '0.875rem' }}>{cr.recipient.email}</div>
                  </td>
                  <td>
                    <div>{cr.recipient.company || '-'}</div>
                    <div className="text-muted" style={{ fontSize: '0.875rem' }}>{cr.recipient.role || '-'}</div>
                  </td>
                  <td>
                    <div style={{ display: 'flex', alignItems: 'center', gap: '0.5rem', color: cr.status === 'SENT' || cr.status === 'COMPLETED' ? 'var(--color-success)' : 'var(--color-text-muted)' }}>
                      {cr.status === 'SENT' || cr.status === 'COMPLETED' ? <CheckCircle size={16} /> : <Clock size={16} />}
                      {cr.status}
                    </div>
                  </td>
                  <td>
                    {cr.openCount > 0 ? (
                      <div>
                        <div>{formatDate(cr.openedAt)}</div>
                        <div className="text-muted" style={{ fontSize: '0.75rem' }}>{cr.openCount} opens</div>
                      </div>
                    ) : '-'}
                  </td>
                  <td>{formatDate(cr.repliedAt)}</td>
                  <td style={{ textAlign: 'right' }}>
                    {cr.replied && cr.replyBody && (
                      <button 
                        className="btn btn-primary"
                        style={{ padding: '0.375rem 0.75rem', fontSize: '0.875rem' }}
                        onClick={() => setSelectedReply(cr.replyBody!)}
                      >
                        Read Reply
                      </button>
                    )}
                  </td>
                </tr>
              ))}
              {recipients.length === 0 && (
                <tr>
                  <td colSpan={6} style={{ textAlign: 'center', padding: '2rem' }} className="text-muted">
                    No recipients found in this campaign.
                  </td>
                </tr>
              )}
            </tbody>
          </table>
        </div>
      </div>

      {selectedReply && (
        <div style={styles.modalOverlay} onClick={() => setSelectedReply(null)}>
          <div style={styles.modal} onClick={e => e.stopPropagation()}>
            <div style={styles.modalHeader}>
              <h2 style={{ fontSize: '1.25rem', fontWeight: 600, margin: 0 }}>Reply Content</h2>
              <button 
                onClick={() => setSelectedReply(null)}
                style={{ background: 'none', border: 'none', cursor: 'pointer', color: 'var(--color-text-muted)' }}
              >
                <X size={24} />
              </button>
            </div>
            <div style={styles.modalBody}>
              <div style={{ whiteSpace: 'pre-wrap', backgroundColor: 'var(--color-bg-secondary)', padding: '1rem', borderRadius: '8px', border: '1px solid var(--color-border)', fontSize: '0.9rem', lineHeight: 1.5 }}>
                {selectedReply}
              </div>
            </div>
          </div>
        </div>
      )}
    </div>
  );
};

const styles = {
  container: {
    display: 'flex',
    flexDirection: 'column' as const,
    gap: '2rem',
  },
  header: {
    display: 'flex',
    justifyContent: 'space-between',
    alignItems: 'center',
  },
  title: {
    fontSize: '2rem',
    fontWeight: 700,
    color: 'var(--color-text-main)',
    margin: '0 0 0.25rem 0',
  },
  metricsGrid: {
    display: 'grid',
    gridTemplateColumns: 'repeat(auto-fit, minmax(200px, 1fr))',
    gap: '1.5rem',
  },
  metricCard: {
    display: 'flex',
    alignItems: 'center',
    gap: '1rem',
    padding: '1.5rem',
  },
  metricIcon: {
    width: '48px',
    height: '48px',
    borderRadius: '12px',
    display: 'flex',
    alignItems: 'center',
    justifyContent: 'center',
  },
  metricLabel: {
    fontSize: '0.875rem',
    color: 'var(--color-text-muted)',
    marginBottom: '0.25rem',
  },
  metricValue: {
    fontSize: '1.5rem',
    fontWeight: 700,
    color: 'var(--color-text-main)',
  },
  modalOverlay: {
    position: 'fixed' as const,
    top: 0,
    left: 0,
    right: 0,
    bottom: 0,
    backgroundColor: 'rgba(0, 0, 0, 0.5)',
    display: 'flex',
    alignItems: 'center',
    justifyContent: 'center',
    zIndex: 1000,
    padding: '1rem',
  },
  modal: {
    backgroundColor: 'var(--color-bg-main)',
    borderRadius: '12px',
    width: '100%',
    maxWidth: '600px',
    maxHeight: '90vh',
    display: 'flex',
    flexDirection: 'column' as const,
    boxShadow: '0 20px 25px -5px rgba(0, 0, 0, 0.1), 0 10px 10px -5px rgba(0, 0, 0, 0.04)',
  },
  modalHeader: {
    display: 'flex',
    justifyContent: 'space-between',
    alignItems: 'center',
    padding: '1.5rem',
    borderBottom: '1px solid var(--color-border)',
  },
  modalBody: {
    padding: '1.5rem',
    overflowY: 'auto' as const,
  }
};

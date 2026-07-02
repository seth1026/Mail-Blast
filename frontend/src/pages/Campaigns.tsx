import React, { useState } from 'react';
import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query';
import { useNavigate } from 'react-router-dom';
import { Plus, Send, Activity, Clock, Pause, CheckCircle, Eye, Trash2, Pencil, BarChart } from 'lucide-react';
import { apiFetch } from '../lib/api';
import type { PageResponse, Campaign } from '../lib/api';
import { ReviewEmailsModal } from '../components/ReviewEmailsModal';

export const Campaigns: React.FC = () => {
  const navigate = useNavigate();
  const queryClient = useQueryClient();
  const [reviewCampaign, setReviewCampaign] = useState<Campaign | null>(null);

  const { data: campaignsPage, isLoading } = useQuery({
    queryKey: ['campaigns'],
    queryFn: () => apiFetch<PageResponse<Campaign>>('/campaigns?page=0&size=50')
  });

  const deleteMutation = useMutation({
    mutationFn: (id: string) => apiFetch(`/campaigns/${id}`, { method: 'DELETE' }),
    onSuccess: () => queryClient.invalidateQueries({ queryKey: ['campaigns'] }),
    onError: (err: any) => alert(`Failed to delete: ${err.message}`)
  });

  const renameMutation = useMutation({
    mutationFn: ({ id, name }: { id: string, name: string }) => apiFetch(`/campaigns/${id}`, { 
      method: 'PUT',
      body: JSON.stringify({ name })
    }),
    onSuccess: () => queryClient.invalidateQueries({ queryKey: ['campaigns'] }),
    onError: (err: any) => alert(`Failed to rename: ${err.message}`)
  });

  if (isLoading) {
    return <div style={{ padding: '2rem' }}>Loading campaigns...</div>;
  }

  const getStatusIcon = (status: string) => {
    switch (status) {
      case 'DRAFT': return <Clock size={16} color="var(--color-text-muted)" />;
      case 'SCHEDULED': return <Clock size={16} color="var(--color-warning)" />;
      case 'RUNNING': return <Activity size={16} color="var(--color-primary)" />;
      case 'PAUSED': return <Pause size={16} color="var(--color-warning)" />;
      case 'COMPLETED': return <CheckCircle size={16} color="var(--color-success)" />;
      default: return <Clock size={16} color="var(--color-text-muted)" />;
    }
  };

  const getStatusColor = (status: string) => {
    switch (status) {
      case 'DRAFT': return 'var(--color-text-muted)';
      case 'SCHEDULED': return 'var(--color-warning)';
      case 'RUNNING': return 'var(--color-primary)';
      case 'PAUSED': return 'var(--color-warning)';
      case 'COMPLETED': return 'var(--color-success)';
      default: return 'var(--color-text-muted)';
    }
  };

  return (
    <div>
      <div className="page-header">
        <div>
          <h1 className="page-title">Campaigns</h1>
          <p className="text-muted">Orchestrate your automated outreach</p>
        </div>
        <button className="btn btn-primary" onClick={() => navigate('/campaigns/new')}>
          <Plus size={18} /> New Campaign
        </button>
      </div>

      <div style={styles.grid}>
        {campaignsPage?.content.map(campaign => (
          <div key={campaign.id} className="card" style={styles.card}>
            <div style={styles.cardHeader}>
              <div style={styles.iconBox}>
                <Send size={24} color="var(--color-primary)" />
              </div>
              <div style={{ display: 'flex', alignItems: 'center', gap: '0.5rem' }}>
                <div style={{ ...styles.statusBadge, color: getStatusColor(campaign.status) }}>
                  {getStatusIcon(campaign.status)}
                  {campaign.status}
                </div>
                {(campaign.status === 'DRAFT' || campaign.status === 'PAUSED') && (
                  <button 
                    onClick={() => {
                      const newName = window.prompt('Enter new campaign name:', campaign.name);
                      if (newName && newName.trim() !== '' && newName !== campaign.name) {
                        renameMutation.mutate({ id: campaign.id, name: newName.trim() });
                      }
                    }}
                    style={{ background: 'none', border: 'none', cursor: 'pointer', color: 'var(--color-text-muted)', display: 'flex', alignItems: 'center' }}
                    title="Rename Campaign"
                  >
                    <Pencil size={18} />
                  </button>
                )}
                {(campaign.status === 'RUNNING' || campaign.status === 'PAUSED' || campaign.status === 'COMPLETED') && (
                  <button 
                    onClick={() => navigate(`/campaigns/${campaign.id}/report`)}
                    style={{ background: 'none', border: 'none', cursor: 'pointer', color: 'var(--color-primary)', display: 'flex', alignItems: 'center' }}
                    title="View Report"
                  >
                    <BarChart size={18} />
                  </button>
                )}
                <button 
                  onClick={() => {
                    if (window.confirm('Are you sure you want to delete this campaign?')) {
                      deleteMutation.mutate(campaign.id);
                    }
                  }}
                  style={{ background: 'none', border: 'none', cursor: 'pointer', color: 'var(--color-danger)', display: 'flex', alignItems: 'center' }}
                  title="Delete Campaign"
                >
                  <Trash2 size={18} />
                </button>
              </div>
            </div>
            <div>
              <h3 style={styles.title}>{campaign.name}</h3>
              <p style={styles.subtitle}>{campaign.subject}</p>
              
              <div style={styles.statsRow}>
                <div style={styles.stat}>
                  <span style={styles.statLabel}>Daily Limit</span>
                  <span style={styles.statValue}>{campaign.dailyLimit} emails/day</span>
                </div>
              </div>

              <div style={{ display: 'flex', gap: '0.5rem', marginTop: '1rem', flexDirection: 'column' }}>
                {(campaign.status === 'DRAFT' || campaign.status === 'PAUSED') && (
                  <button 
                    className="btn btn-secondary"
                    style={{ padding: '0.5rem', fontSize: '0.875rem' }}
                    onClick={() => setReviewCampaign(campaign)}
                  >
                    <Eye size={16} style={{ marginRight: '0.25rem' }} /> Review & Edit Emails
                  </button>
                )}
                
                <div style={{ display: 'flex', gap: '0.5rem' }}>
                  {(campaign.status === 'DRAFT' || campaign.status === 'PAUSED') && (
                    <button 
                      className="btn btn-primary" 
                      style={{ flex: 1, padding: '0.5rem', fontSize: '0.875rem' }}
                      onClick={async () => {
                        await apiFetch(`/campaigns/${campaign.id}/start`, { method: 'POST' });
                        window.location.reload();
                      }}
                    >
                      Start Campaign
                    </button>
                  )}
                  {campaign.status === 'RUNNING' && (
                    <button 
                      className="btn btn-secondary" 
                      style={{ flex: 1, padding: '0.5rem', fontSize: '0.875rem' }}
                      onClick={async () => {
                        await apiFetch(`/campaigns/${campaign.id}/pause`, { method: 'POST' });
                        window.location.reload();
                      }}
                    >
                      Pause
                    </button>
                  )}
                </div>
              </div>
            </div>
          </div>
        ))}
        {campaignsPage?.content.length === 0 && (
          <div style={{ gridColumn: '1 / -1', textAlign: 'center', padding: '4rem', color: 'var(--color-text-muted)' }}>
            No campaigns found. Create one to get started!
          </div>
        )}
      </div>

      {reviewCampaign && (
        <ReviewEmailsModal 
          campaign={reviewCampaign} 
          onClose={() => setReviewCampaign(null)} 
        />
      )}
    </div>
  );
};

const styles = {
  grid: {
    display: 'grid',
    gridTemplateColumns: 'repeat(auto-fill, minmax(320px, 1fr))',
    gap: '1.5rem',
  },
  card: {
    display: 'flex',
    flexDirection: 'column' as const,
    gap: '1.5rem',
    transition: 'transform var(--transition-fast), box-shadow var(--transition-fast)',
  },
  cardHeader: {
    display: 'flex',
    justifyContent: 'space-between',
    alignItems: 'flex-start',
  },
  iconBox: {
    width: '48px',
    height: '48px',
    borderRadius: 'var(--radius-md)',
    backgroundColor: 'var(--color-primary-light)',
    display: 'flex',
    alignItems: 'center',
    justifyContent: 'center',
  },
  statusBadge: {
    display: 'flex',
    alignItems: 'center',
    gap: '0.25rem',
    fontSize: '0.75rem',
    fontWeight: 600,
    padding: '0.375rem 0.75rem',
    borderRadius: 'var(--radius-full)',
    backgroundColor: 'var(--color-bg-main)',
  },
  title: {
    fontSize: '1.125rem',
    fontWeight: 600,
    color: 'var(--color-text-main)',
    marginBottom: '0.25rem',
  },
  subtitle: {
    fontSize: '0.875rem',
    color: 'var(--color-text-muted)',
    marginBottom: '1rem',
    whiteSpace: 'nowrap' as const,
    overflow: 'hidden' as const,
    textOverflow: 'ellipsis' as const,
  },
  statsRow: {
    display: 'flex',
    paddingTop: '1rem',
    borderTop: '1px solid var(--color-border)',
  },
  stat: {
    display: 'flex',
    flexDirection: 'column' as const,
    gap: '0.25rem',
  },
  statLabel: {
    fontSize: '0.75rem',
    textTransform: 'uppercase' as const,
    fontWeight: 600,
    color: 'var(--color-text-muted)',
  },
  statValue: {
    fontSize: '0.875rem',
    fontWeight: 500,
    color: 'var(--color-text-main)',
  }
};

import React from 'react';
import { useQuery } from '@tanstack/react-query';
import { Mail, CheckCircle2, CornerUpLeft, Activity } from 'lucide-react';
import { apiFetch } from '../lib/api';

interface DashboardMetrics {
  totalCampaigns: number;
  activeCampaigns: number;
  totalEmailsSent: number;
  totalEmailsOpened: number;
  totalEmailsReplied: number;
  openRate: number;
  replyRate: number;
}

export const Dashboard: React.FC = () => {
  const { data: metrics, isLoading, error } = useQuery({
    queryKey: ['dashboardMetrics'],
    queryFn: () => apiFetch<DashboardMetrics>('/dashboard/metrics')
  });

  if (isLoading) {
    return <div style={styles.loading}>Loading metrics...</div>;
  }

  if (error) {
    return <div style={styles.error}>Failed to load dashboard data.</div>;
  }

  return (
    <div>
      <div className="page-header">
        <div>
          <h1 className="page-title">Dashboard Overview</h1>
          <p className="text-muted">Here is what's happening with your outreach</p>
        </div>
      </div>

      <div style={styles.grid}>
        <MetricCard 
          title="Total Sent" 
          value={metrics?.totalEmailsSent ?? 0} 
          icon={<Mail color="var(--color-primary)" />} 
        />
        <MetricCard 
          title="Open Rate" 
          value={`${metrics?.openRate ?? 0}%`} 
          subtitle={`${metrics?.totalEmailsOpened ?? 0} opened`}
          icon={<CheckCircle2 color="var(--color-success)" />} 
        />
        <MetricCard 
          title="Reply Rate" 
          value={`${metrics?.replyRate ?? 0}%`} 
          subtitle={`${metrics?.totalEmailsReplied ?? 0} replied`}
          icon={<CornerUpLeft color="var(--color-warning)" />} 
        />
        <MetricCard 
          title="Active Campaigns" 
          value={metrics?.activeCampaigns ?? 0} 
          subtitle={`${metrics?.totalCampaigns ?? 0} total`}
          icon={<Activity color="var(--color-danger)" />} 
        />
      </div>
    </div>
  );
};

const MetricCard = ({ title, value, subtitle, icon }: any) => (
  <div className="card" style={styles.metricCard}>
    <div style={styles.metricHeader}>
      <h3 style={styles.metricTitle}>{title}</h3>
      <div style={styles.iconBox}>{icon}</div>
    </div>
    <div style={styles.metricBody}>
      <div style={styles.metricValue}>{value}</div>
      {subtitle && <div style={styles.metricSubtitle}>{subtitle}</div>}
    </div>
  </div>
);

const styles = {
  loading: { padding: '2rem', color: 'var(--color-text-muted)' },
  error: { padding: '2rem', color: 'var(--color-danger)' },
  grid: {
    display: 'grid',
    gridTemplateColumns: 'repeat(auto-fit, minmax(240px, 1fr))',
    gap: '1.5rem',
  },
  metricCard: {
    display: 'flex',
    flexDirection: 'column' as const,
    gap: '1rem',
  },
  metricHeader: {
    display: 'flex',
    justifyContent: 'space-between',
    alignItems: 'center',
  },
  metricTitle: {
    fontSize: '0.875rem',
    fontWeight: 500,
    color: 'var(--color-text-muted)',
  },
  iconBox: {
    width: '40px',
    height: '40px',
    borderRadius: 'var(--radius-md)',
    backgroundColor: 'var(--color-bg-main)',
    display: 'flex',
    alignItems: 'center',
    justifyContent: 'center',
  },
  metricBody: {
    display: 'flex',
    flexDirection: 'column' as const,
    gap: '0.25rem',
  },
  metricValue: {
    fontSize: '2rem',
    fontWeight: 700,
    color: 'var(--color-text-main)',
    letterSpacing: '-0.025em',
  },
  metricSubtitle: {
    fontSize: '0.875rem',
    color: 'var(--color-text-muted)',
  }
};

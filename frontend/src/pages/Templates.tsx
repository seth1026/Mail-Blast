import React from 'react';
import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query';
import { useNavigate } from 'react-router-dom';
import { Plus, FileText, Pencil, Trash2 } from 'lucide-react';
import { apiFetch } from '../lib/api';
import type { Template } from '../lib/api';

export const Templates: React.FC = () => {
  const navigate = useNavigate();
  const queryClient = useQueryClient();

  const { data: templates, isLoading } = useQuery({
    queryKey: ['templates'],
    queryFn: () => apiFetch<Template[]>('/templates')
  });

  const deleteMutation = useMutation({
    mutationFn: (id: string) => apiFetch(`/templates/${id}`, { method: 'DELETE' }),
    onSuccess: () => queryClient.invalidateQueries({ queryKey: ['templates'] }),
    onError: (err: any) => alert(`Failed to delete: ${err.message}`)
  });

  if (isLoading) {
    return <div style={{ padding: '2rem' }}>Loading templates...</div>;
  }

  return (
    <div>
      <div className="page-header">
        <div>
          <h1 className="page-title">Templates</h1>
          <p className="text-muted">Manage your email designs</p>
        </div>
        <button className="btn btn-primary" onClick={() => navigate('/templates/new')}>
          <Plus size={18} /> Create Template
        </button>
      </div>

      <div style={styles.grid}>
        {templates?.map(template => (
          <div key={template.id} className="card" style={styles.card}>
            <div style={styles.cardHeader}>
              <div style={styles.iconBox}>
                <FileText size={24} color="var(--color-primary)" />
              </div>
              <div style={{ display: 'flex', gap: '0.5rem' }}>
                <button 
                  className="btn btn-secondary" 
                  style={{ padding: '0.5rem', borderRadius: '50%' }}
                  onClick={() => navigate(`/templates/${template.id}/edit`)}
                  title="Edit Template"
                >
                  <Pencil size={18} />
                </button>
                <button 
                  className="btn btn-secondary" 
                  style={{ padding: '0.5rem', borderRadius: '50%', color: 'var(--color-danger)' }}
                  onClick={() => {
                    if (window.confirm('Are you sure you want to delete this template?')) {
                      deleteMutation.mutate(template.id);
                    }
                  }}
                  title="Delete Template"
                >
                  <Trash2 size={18} />
                </button>
              </div>
            </div>
            <div>
              <h3 style={styles.title}>{template.name}</h3>
              <p style={styles.subtitle}>Subject: {template.subject}</p>
              <div style={styles.badge}>v{template.version}</div>
            </div>
          </div>
        ))}
        {templates?.length === 0 && (
          <div style={{ gridColumn: '1 / -1', textAlign: 'center', padding: '4rem', color: 'var(--color-text-muted)' }}>
            No templates found. Create one to get started!
          </div>
        )}
      </div>
    </div>
  );
};

const styles = {
  grid: {
    display: 'grid',
    gridTemplateColumns: 'repeat(auto-fill, minmax(300px, 1fr))',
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
  title: {
    fontSize: '1.125rem',
    fontWeight: 600,
    color: 'var(--color-text-main)',
    marginBottom: '0.25rem',
  },
  subtitle: {
    fontSize: '0.875rem',
    color: 'var(--color-text-muted)',
    marginBottom: '0.75rem',
    whiteSpace: 'nowrap' as const,
    overflow: 'hidden' as const,
    textOverflow: 'ellipsis' as const,
  },
  badge: {
    display: 'inline-block',
    fontSize: '0.75rem',
    fontWeight: 600,
    padding: '0.25rem 0.5rem',
    borderRadius: 'var(--radius-md)',
    backgroundColor: 'var(--color-bg-main)',
    color: 'var(--color-text-muted)',
  }
};

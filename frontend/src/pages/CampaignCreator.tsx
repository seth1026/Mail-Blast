import React, { useState, useEffect } from 'react';
import { useNavigate, useParams } from 'react-router-dom';
import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query';
import { ArrowLeft, Rocket } from 'lucide-react';
import { apiFetch } from '../lib/api';
import type { Template, RecipientList, Campaign } from '../lib/api';

export const CampaignCreator: React.FC = () => {
  const navigate = useNavigate();
  const queryClient = useQueryClient();

  const [formData, setFormData] = useState({
    name: '',
    subject: '',
    templateId: '',
    listId: '',
    dailyLimit: 50
  });

  const { id } = useParams();
  const isEditMode = !!id;

  const { data: templates } = useQuery({
    queryKey: ['templates'],
    queryFn: () => apiFetch<Template[]>('/templates')
  });

  const { data: lists } = useQuery({
    queryKey: ['recipientLists'],
    queryFn: () => apiFetch<RecipientList[]>('/lists')
  });

  const { data: existingCampaign } = useQuery({
    queryKey: ['campaign', id],
    queryFn: () => apiFetch<Campaign>(`/campaigns/${id}`),
    enabled: isEditMode
  });

  useEffect(() => {
    if (isEditMode && existingCampaign) {
      setFormData({
        name: existingCampaign.name,
        subject: existingCampaign.subject,
        templateId: existingCampaign.templateId,
        listId: existingCampaign.listId,
        dailyLimit: existingCampaign.dailyLimit
      });
    }
  }, [isEditMode, existingCampaign]);

  const saveMutation = useMutation({
    mutationFn: (data: typeof formData) => {
      if (isEditMode) {
        return apiFetch<Campaign>(`/campaigns/${id}`, {
          method: 'PUT',
          body: JSON.stringify(data)
        });
      }
      return apiFetch<Campaign>('/campaigns', {
        method: 'POST',
        body: JSON.stringify(data)
      });
    },
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['campaigns'] });
      navigate('/campaigns');
    }
  });

  const handleSubmit = (e: React.FormEvent) => {
    e.preventDefault();
    saveMutation.mutate(formData);
  };

  return (
    <div style={{ maxWidth: '800px', margin: '0 auto' }}>
      <button 
        style={{ ...styles.backBtn, marginBottom: '1.5rem' }} 
        onClick={() => navigate('/campaigns')}
      >
        <ArrowLeft size={16} /> Back to Campaigns
      </button>

      <div className="page-header">
        <div>
          <h1 className="page-title">{isEditMode ? 'Edit Campaign' : 'Create Campaign'}</h1>
          <p className="text-muted">{isEditMode ? 'Update your campaign details' : 'Set up your outreach parameters'}</p>
        </div>
      </div>

      <div className="card">
        <form onSubmit={handleSubmit} style={styles.form}>
          <div style={styles.section}>
            <h3 style={styles.sectionTitle}>1. Campaign Details</h3>
            <div className="input-group">
              <label>Internal Campaign Name *</label>
              <input 
                type="text" 
                className="input" 
                required
                placeholder="e.g. Q3 CTO Outreach"
                value={formData.name}
                onChange={e => setFormData({...formData, name: e.target.value})}
              />
            </div>
            <div className="input-group">
              <label>Email Subject Line *</label>
              <input 
                type="text" 
                className="input" 
                required
                placeholder="e.g. Quick question about {{company}}"
                value={formData.subject}
                onChange={e => setFormData({...formData, subject: e.target.value})}
              />
            </div>
          </div>

          <div style={styles.section}>
            <h3 style={styles.sectionTitle}>2. Audience & Content</h3>
            <div style={{ display: 'grid', gridTemplateColumns: '1fr 1fr', gap: '1.5rem' }}>
              <div className="input-group">
                <label>Recipient List *</label>
                <select 
                  className="input" 
                  required
                  value={formData.listId}
                  onChange={e => setFormData({...formData, listId: e.target.value})}
                >
                  <option value="">Select a list...</option>
                  {lists?.map(list => (
                    <option key={list.id} value={list.id}>{list.name} ({list.totalCount} recipients)</option>
                  ))}
                </select>
              </div>
              <div className="input-group">
                <label>Email Template *</label>
                <select 
                  className="input" 
                  required
                  value={formData.templateId}
                  onChange={e => setFormData({...formData, templateId: e.target.value})}
                >
                  <option value="">Select a template...</option>
                  {templates?.map(template => (
                    <option key={template.id} value={template.id}>{template.name} (v{template.version})</option>
                  ))}
                </select>
              </div>
            </div>
          </div>

          <div style={styles.section}>
            <h3 style={styles.sectionTitle}>3. Sending Engine</h3>
            <div className="input-group" style={{ maxWidth: '200px' }}>
              <label>Daily Send Limit *</label>
              <input 
                type="number" 
                className="input" 
                required
                min="1"
                max="500"
                value={formData.dailyLimit}
                onChange={e => setFormData({...formData, dailyLimit: parseInt(e.target.value)})}
              />
              <p style={{ fontSize: '0.75rem', color: 'var(--color-text-muted)', marginTop: '0.25rem' }}>
                Max 500/day to protect Gmail reputation.
              </p>
            </div>
          </div>

          <div style={styles.formFooter}>
            <div style={styles.warningBox}>
              <strong>Note:</strong> Dev Mode is active. A mock OAuth token will be used. The backend scheduler will process the campaign but will not actually send emails to real inboxes.
            </div>
            <button 
              type="submit" 
              className="btn btn-primary" 
              style={{ padding: '0.875rem 2rem', fontSize: '1rem' }}
              disabled={saveMutation.isPending}
            >
              <Rocket size={20} /> {saveMutation.isPending ? 'Saving...' : (isEditMode ? 'Save Changes' : 'Launch Campaign')}
            </button>
          </div>
        </form>
      </div>
    </div>
  );
};

const styles = {
  backBtn: {
    display: 'flex',
    alignItems: 'center',
    gap: '0.5rem',
    color: 'var(--color-text-muted)',
    fontSize: '0.875rem',
    fontWeight: 500,
    cursor: 'pointer',
    background: 'none',
    border: 'none',
    padding: 0,
  },
  form: {
    display: 'flex',
    flexDirection: 'column' as const,
    gap: '2.5rem',
  },
  section: {
    display: 'flex',
    flexDirection: 'column' as const,
    gap: '1rem',
  },
  sectionTitle: {
    fontSize: '1.125rem',
    fontWeight: 600,
    color: 'var(--color-text-main)',
    borderBottom: '1px solid var(--color-border)',
    paddingBottom: '0.5rem',
    marginBottom: '0.5rem',
  },
  formFooter: {
    display: 'flex',
    justifyContent: 'space-between',
    alignItems: 'center',
    paddingTop: '2rem',
    borderTop: '1px solid var(--color-border)',
    marginTop: '1rem',
  },
  warningBox: {
    maxWidth: '400px',
    padding: '1rem',
    backgroundColor: 'var(--color-warning)',
    color: '#854d0e',
    borderRadius: 'var(--radius-md)',
    fontSize: '0.875rem',
  }
};

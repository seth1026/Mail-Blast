import React, { useState } from 'react';
import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query';
import { apiFetch } from '../lib/api';
import type { Campaign, CampaignRecipient, PageResponse, Template } from '../lib/api';
import { X, Sparkles, Save, ChevronRight, ChevronLeft } from 'lucide-react';

interface ReviewEmailsModalProps {
  campaign: Campaign;
  onClose: () => void;
}

export const ReviewEmailsModal: React.FC<ReviewEmailsModalProps> = ({ campaign, onClose }) => {
  const queryClient = useQueryClient();
  const [selectedRecipientId, setSelectedRecipientId] = useState<string | null>(null);
  const [editingSubject, setEditingSubject] = useState('');
  const [editingBody, setEditingBody] = useState('');

  const { data: template } = useQuery({
    queryKey: ['template', campaign.templateId],
    queryFn: () => apiFetch<Template>(`/templates/${campaign.templateId}`)
  });

  const { data: recipientsPage, isLoading: isLoadingRecipients } = useQuery({
    queryKey: ['campaign-recipients', campaign.id],
    queryFn: () => apiFetch<PageResponse<CampaignRecipient>>(`/campaigns/${campaign.id}/recipients?page=0&size=1000`)
  });

  const generateMutation = useMutation({
    mutationFn: () => apiFetch(`/campaigns/${campaign.id}/generate-ai`, { method: 'POST' }),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['campaign-recipients', campaign.id] });
      alert('AI Emails generated successfully!');
    },
    onError: (err: any) => {
      alert(`Failed to generate: ${err.message}`);
    }
  });

  const saveMutation = useMutation({
    mutationFn: (data: { recipientId: string, subject: string, body: string }) => 
      apiFetch(`/campaigns/${campaign.id}/recipients/${data.recipientId}`, {
        method: 'PUT',
        body: JSON.stringify({
          personalizedSubject: data.subject,
          personalizedBody: data.body
        })
      }),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['campaign-recipients', campaign.id] });
      alert('Saved successfully');
    }
  });

  const recipients = recipientsPage?.content || [];
  const selectedRecipient = recipients.find(r => r.id === selectedRecipientId);

  const handleSelect = (r: CampaignRecipient) => {
    setSelectedRecipientId(r.id);
    setEditingSubject(r.personalizedSubject || template?.subject || '');
    setEditingBody(r.personalizedBody || template?.bodyHtml || '');
  };

  const handleSave = () => {
    if (selectedRecipientId) {
      saveMutation.mutate({
        recipientId: selectedRecipientId,
        subject: editingSubject,
        body: editingBody
      });
    }
  };

  return (
    <div style={styles.overlay}>
      <div style={styles.modal}>
        <div style={styles.header}>
          <h2>Review & Edit Emails: {campaign.name}</h2>
          <button onClick={onClose} style={styles.closeBtn}><X size={20} /></button>
        </div>
        
        <div style={styles.content}>
          <div style={styles.sidebar}>
            <div style={{ padding: '1rem', borderBottom: '1px solid var(--color-border)' }}>
              {template?.useAi && (
                <button 
                  className="btn btn-primary" 
                  style={{ width: '100%', display: 'flex', justifyContent: 'center', gap: '0.5rem' }}
                  onClick={() => generateMutation.mutate()}
                  disabled={generateMutation.isPending}
                >
                  <Sparkles size={16} /> 
                  {generateMutation.isPending ? 'Generating...' : 'Generate AI Emails'}
                </button>
              )}
            </div>
            
            <div style={{ overflowY: 'auto', flex: 1 }}>
              {isLoadingRecipients ? (
                <div style={{ padding: '1rem' }}>Loading recipients...</div>
              ) : (
                recipients.map(r => (
                  <div 
                    key={r.id} 
                    style={{
                      ...styles.recipientItem,
                      backgroundColor: r.id === selectedRecipientId ? 'var(--color-bg-main)' : 'transparent',
                      borderLeft: r.id === selectedRecipientId ? '3px solid var(--color-primary)' : '3px solid transparent'
                    }}
                    onClick={() => handleSelect(r)}
                  >
                    <div style={{ fontWeight: 500 }}>{r.recipient.email}</div>
                    <div style={{ fontSize: '0.75rem', color: 'var(--color-text-muted)' }}>
                      {r.recipient.firstName} {r.recipient.lastName} • {r.recipient.company}
                    </div>
                    {r.personalizedBody && (
                      <div style={{ fontSize: '0.7rem', color: 'var(--color-success)', marginTop: '4px' }}>✓ AI Generated</div>
                    )}
                  </div>
                ))
              )}
            </div>
          </div>
          
          <div style={styles.editorPane}>
            {selectedRecipient ? (
              <div style={{ display: 'flex', flexDirection: 'column', height: '100%', gap: '1rem' }}>
                <div className="input-group" style={{ marginBottom: 0 }}>
                  <label>Subject Line</label>
                  <input 
                    type="text" 
                    className="input" 
                    value={editingSubject}
                    onChange={e => setEditingSubject(e.target.value)}
                  />
                </div>
                
                <div className="input-group" style={{ flex: 1, display: 'flex', flexDirection: 'column', marginBottom: 0 }}>
                  <label>Email Body (HTML)</label>
                  <textarea 
                    className="input" 
                    style={{ flex: 1, resize: 'none', fontFamily: 'monospace', padding: '1rem' }}
                    value={editingBody}
                    onChange={e => setEditingBody(e.target.value)}
                  />
                </div>
                
                <div style={{ display: 'flex', justifyContent: 'flex-end' }}>
                  <button 
                    className="btn btn-primary"
                    onClick={handleSave}
                    disabled={saveMutation.isPending}
                  >
                    <Save size={16} /> {saveMutation.isPending ? 'Saving...' : 'Save Changes'}
                  </button>
                </div>
              </div>
            ) : (
              <div style={{ display: 'flex', alignItems: 'center', justifyContent: 'center', height: '100%', color: 'var(--color-text-muted)' }}>
                Select a recipient to review their email
              </div>
            )}
          </div>
        </div>
      </div>
    </div>
  );
};

const styles = {
  overlay: {
    position: 'fixed' as const,
    top: 0, left: 0, right: 0, bottom: 0,
    backgroundColor: 'rgba(0,0,0,0.5)',
    display: 'flex',
    alignItems: 'center',
    justifyContent: 'center',
    zIndex: 1000,
  },
  modal: {
    backgroundColor: 'var(--color-bg-card)',
    borderRadius: 'var(--radius-lg)',
    width: '90vw',
    height: '90vh',
    display: 'flex',
    flexDirection: 'column' as const,
    boxShadow: 'var(--shadow-lg)',
    overflow: 'hidden',
  },
  header: {
    padding: '1.5rem',
    borderBottom: '1px solid var(--color-border)',
    display: 'flex',
    justifyContent: 'space-between',
    alignItems: 'center',
  },
  closeBtn: {
    background: 'none',
    border: 'none',
    cursor: 'pointer',
    color: 'var(--color-text-muted)',
  },
  content: {
    display: 'flex',
    flex: 1,
    overflow: 'hidden',
  },
  sidebar: {
    width: '300px',
    borderRight: '1px solid var(--color-border)',
    display: 'flex',
    flexDirection: 'column' as const,
    backgroundColor: 'var(--color-bg-card)',
  },
  recipientItem: {
    padding: '1rem',
    borderBottom: '1px solid var(--color-border)',
    cursor: 'pointer',
    transition: 'background-color var(--transition-fast)',
  },
  editorPane: {
    flex: 1,
    padding: '1.5rem',
    backgroundColor: 'var(--color-bg-main)',
    overflowY: 'auto' as const,
  }
};

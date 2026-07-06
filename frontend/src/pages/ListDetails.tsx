import React, { useState } from 'react';
import { useParams, useNavigate } from 'react-router-dom';
import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query';
import { ArrowLeft, UserPlus, Search, Upload, Pencil, Trash2 } from 'lucide-react';
import { apiFetch } from '../lib/api';
import type { PageResponse, Recipient } from '../lib/api';

export const ListDetails: React.FC = () => {
  const { id } = useParams<{ id: string }>();
  const navigate = useNavigate();
  const queryClient = useQueryClient();
  const [page, setPage] = useState(0);
  const [isAddModalOpen, setIsAddModalOpen] = useState(false);
  const [editingRecipientId, setEditingRecipientId] = useState<string | null>(null);
  
  const [newRecipient, setNewRecipient] = useState({
    email: '',
    firstName: '',
    lastName: '',
    company: '',
    jobDescription: ''
  });

  const { data: recipientsPage, isLoading } = useQuery({
    queryKey: ['recipients', id, page],
    queryFn: () => apiFetch<PageResponse<Recipient>>(`/lists/${id}/recipients?page=${page}&size=20`),
    enabled: !!id
  });

  const addRecipientMutation = useMutation({
    mutationFn: (recipientData: any) => apiFetch<Recipient>('/recipients', {
      method: 'POST',
      body: JSON.stringify({ ...recipientData, listId: id })
    }),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['recipients', id] });
      queryClient.invalidateQueries({ queryKey: ['recipientLists'] });
      setIsAddModalOpen(false);
      setNewRecipient({ email: '', firstName: '', lastName: '', company: '', jobDescription: '' });
    }
  });

  const updateRecipientMutation = useMutation({
    mutationFn: (data: { id: string, recipientData: any }) => apiFetch<Recipient>(`/recipients/${data.id}`, {
      method: 'PUT',
      body: JSON.stringify(data.recipientData)
    }),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['recipients', id] });
      setIsAddModalOpen(false);
      setEditingRecipientId(null);
      setNewRecipient({ email: '', firstName: '', lastName: '', company: '', jobDescription: '' });
    }
  });

  const deleteRecipientMutation = useMutation({
    mutationFn: (recipientId: string) => apiFetch(`/recipients/${recipientId}`, { method: 'DELETE' }),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['recipients', id] });
      queryClient.invalidateQueries({ queryKey: ['recipientLists'] });
    }
  });

  const handleAddRecipient = (e: React.FormEvent) => {
    e.preventDefault();
    if (newRecipient.email) {
      if (editingRecipientId) {
        updateRecipientMutation.mutate({ id: editingRecipientId, recipientData: newRecipient });
      } else {
        addRecipientMutation.mutate(newRecipient);
      }
    }
  };

  const openEditModal = (r: Recipient) => {
    setNewRecipient({
      email: r.email,
      firstName: r.firstName || '',
      lastName: r.lastName || '',
      company: r.company || '',
      jobDescription: r.jobDescription || ''
    });
    setEditingRecipientId(r.id);
    setIsAddModalOpen(true);
  };

  if (isLoading) return <div style={{ padding: '2rem' }}>Loading recipients...</div>;

  return (
    <div>
      <button 
        style={{ ...styles.backBtn, marginBottom: '1rem' }} 
        onClick={() => navigate('/lists')}
      >
        <ArrowLeft size={16} /> Back to Lists
      </button>

      <div className="page-header">
        <div>
          <h1 className="page-title">List Details</h1>
          <p className="text-muted">Manage recipients for this list</p>
        </div>
        <div style={{ display: 'flex', gap: '1rem' }}>
          <button className="btn btn-secondary">
            <Upload size={18} /> Import CSV
          </button>
          <button className="btn btn-primary" onClick={() => {
            setEditingRecipientId(null);
            setNewRecipient({ email: '', firstName: '', lastName: '', company: '', jobDescription: '' });
            setIsAddModalOpen(true);
          }}>
            <UserPlus size={18} /> Add Recipient
          </button>
        </div>
      </div>

      <div className="card" style={styles.tableCard}>
        <div style={styles.tableToolbar}>
          <div className="input-group" style={{ marginBottom: 0, width: '300px' }}>
            <div style={styles.searchWrapper}>
              <Search size={18} color="var(--color-text-muted)" style={styles.searchIcon} />
              <input type="text" className="input" placeholder="Search emails..." style={styles.searchInput} />
            </div>
          </div>
        </div>

        <table style={styles.table}>
          <thead>
            <tr>
              <th style={styles.th}>Email</th>
              <th style={styles.th}>First Name</th>
              <th style={styles.th}>Last Name</th>
              <th style={styles.th}>Company</th>
              <th style={styles.th}>Added On</th>
              <th style={{ ...styles.th, textAlign: 'right' }}>Actions</th>
            </tr>
          </thead>
          <tbody>
            {recipientsPage?.content.map(r => (
              <tr key={r.id} style={styles.tr}>
                <td style={styles.td}><strong>{r.email}</strong></td>
                <td style={styles.td}>{r.firstName || '-'}</td>
                <td style={styles.td}>{r.lastName || '-'}</td>
                <td style={styles.td}>{r.company || '-'}</td>
                <td style={styles.td}>{new Date(r.createdAt).toLocaleDateString()}</td>
                <td style={{ ...styles.td, textAlign: 'right', display: 'flex', justifyContent: 'flex-end', gap: '0.5rem' }}>
                  <button 
                    onClick={() => openEditModal(r)}
                    style={{ background: 'none', border: 'none', cursor: 'pointer', color: 'var(--color-text-muted)' }}
                    title="Edit Recipient"
                  >
                    <Pencil size={18} />
                  </button>
                  <button 
                    onClick={() => {
                      if (window.confirm('Are you sure you want to delete this recipient?')) {
                        deleteRecipientMutation.mutate(r.id);
                      }
                    }}
                    style={{ background: 'none', border: 'none', cursor: 'pointer', color: 'var(--color-danger)' }}
                    title="Delete Recipient"
                  >
                    <Trash2 size={18} />
                  </button>
                </td>
              </tr>
            ))}
            {recipientsPage?.content.length === 0 && (
              <tr>
                <td colSpan={6} style={{ textAlign: 'center', padding: '3rem', color: 'var(--color-text-muted)' }}>
                  No recipients found. Add one or import a CSV.
                </td>
              </tr>
            )}
          </tbody>
        </table>

        {recipientsPage && recipientsPage.totalPages > 1 && (
          <div style={styles.pagination}>
            <button 
              className="btn btn-secondary" 
              disabled={page === 0} 
              onClick={() => setPage(p => Math.max(0, p - 1))}
            >
              Previous
            </button>
            <span style={{ fontSize: '0.875rem' }}>Page {page + 1} of {recipientsPage.totalPages}</span>
            <button 
              className="btn btn-secondary" 
              disabled={page >= recipientsPage.totalPages - 1} 
              onClick={() => setPage(p => p + 1)}
            >
              Next
            </button>
          </div>
        )}
      </div>

      {isAddModalOpen && (
        <div style={styles.modalOverlay}>
          <div className="card" style={styles.modal}>
            <h2 style={{ marginBottom: '1.5rem', fontSize: '1.25rem' }}>{editingRecipientId ? 'Edit Recipient' : 'Add Recipient'}</h2>
            <form onSubmit={handleAddRecipient}>
              <div className="input-group">
                <label>Email *</label>
                <input 
                  type="email" 
                  className="input" 
                  required
                  value={newRecipient.email}
                  onChange={e => setNewRecipient({...newRecipient, email: e.target.value})}
                />
              </div>
              <div style={{ display: 'grid', gridTemplateColumns: '1fr 1fr', gap: '1rem' }}>
                <div className="input-group">
                  <label>First Name</label>
                  <input 
                    type="text" 
                    className="input" 
                    value={newRecipient.firstName}
                    onChange={e => setNewRecipient({...newRecipient, firstName: e.target.value})}
                  />
                </div>
                <div className="input-group">
                  <label>Last Name</label>
                  <input 
                    type="text" 
                    className="input" 
                    value={newRecipient.lastName}
                    onChange={e => setNewRecipient({...newRecipient, lastName: e.target.value})}
                  />
                </div>
              </div>
              <div className="input-group">
                <label>Company</label>
                <input 
                  type="text" 
                  className="input" 
                  value={newRecipient.company}
                  onChange={e => setNewRecipient({...newRecipient, company: e.target.value})}
                />
              </div>
              <div className="input-group">
                <label>Job Description (Optional)</label>
                <textarea 
                  className="input" 
                  style={{ minHeight: '80px', padding: '0.5rem' }}
                  placeholder="Paste the target job description here..."
                  value={newRecipient.jobDescription}
                  onChange={e => setNewRecipient({...newRecipient, jobDescription: e.target.value})}
                />
              </div>
              <div style={styles.modalActions}>
                <button type="button" className="btn btn-secondary" onClick={() => {
                  setIsAddModalOpen(false);
                  setEditingRecipientId(null);
                }}>Cancel</button>
                <button type="submit" className="btn btn-primary" disabled={addRecipientMutation.isPending || updateRecipientMutation.isPending}>
                  {addRecipientMutation.isPending || updateRecipientMutation.isPending ? 'Saving...' : (editingRecipientId ? 'Save Changes' : 'Add Recipient')}
                </button>
              </div>
            </form>
          </div>
        </div>
      )}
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
  tableCard: {
    padding: 0,
    overflow: 'hidden',
  },
  tableToolbar: {
    padding: '1rem 1.5rem',
    borderBottom: '1px solid var(--color-border)',
    display: 'flex',
    justifyContent: 'space-between',
    backgroundColor: '#fafafa',
  },
  searchWrapper: {
    position: 'relative' as const,
  },
  searchIcon: {
    position: 'absolute' as const,
    left: '12px',
    top: '50%',
    transform: 'translateY(-50%)',
  },
  searchInput: {
    paddingLeft: '2.5rem',
    width: '100%',
  },
  table: {
    width: '100%',
    borderCollapse: 'collapse' as const,
  },
  th: {
    textAlign: 'left' as const,
    padding: '1rem 1.5rem',
    fontSize: '0.75rem',
    textTransform: 'uppercase' as const,
    fontWeight: 600,
    color: 'var(--color-text-muted)',
    borderBottom: '1px solid var(--color-border)',
  },
  tr: {
    borderBottom: '1px solid var(--color-border)',
  },
  td: {
    padding: '1rem 1.5rem',
    fontSize: '0.875rem',
    color: 'var(--color-text-main)',
  },
  pagination: {
    display: 'flex',
    alignItems: 'center',
    justifyContent: 'space-between',
    padding: '1rem 1.5rem',
    borderTop: '1px solid var(--color-border)',
  },
  modalOverlay: {
    position: 'fixed' as const,
    top: 0,
    left: 0,
    right: 0,
    bottom: 0,
    backgroundColor: 'rgba(0,0,0,0.4)',
    display: 'flex',
    alignItems: 'center',
    justifyContent: 'center',
    zIndex: 1000,
  },
  modal: {
    width: '100%',
    maxWidth: '500px',
    backgroundColor: 'var(--color-bg-card)',
  },
  modalActions: {
    display: 'flex',
    justifyContent: 'flex-end',
    gap: '1rem',
    marginTop: '2rem',
  }
};

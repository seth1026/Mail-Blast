import React, { useState } from 'react';
import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query';
import { useNavigate } from 'react-router-dom';
import { Plus, Users, ArrowRight, Trash2, Pencil } from 'lucide-react';
import { apiFetch } from '../lib/api';
import type { RecipientList } from '../lib/api';

export const Lists: React.FC = () => {
  const queryClient = useQueryClient();
  const navigate = useNavigate();
  const [isModalOpen, setIsModalOpen] = useState(false);
  const [newListName, setNewListName] = useState('');

  const { data: lists, isLoading } = useQuery({
    queryKey: ['recipientLists'],
    queryFn: () => apiFetch<RecipientList[]>('/lists')
  });

  const createListMutation = useMutation({
    mutationFn: (name: string) => apiFetch<RecipientList>('/lists', {
      method: 'POST',
      body: JSON.stringify({ name, description: '' })
    }),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['recipientLists'] });
      setIsModalOpen(false);
      setNewListName('');
    }
  });

  const deleteMutation = useMutation({
    mutationFn: (id: string) => apiFetch(`/lists/${id}`, { method: 'DELETE' }),
    onSuccess: () => queryClient.invalidateQueries({ queryKey: ['recipientLists'] }),
    onError: (err: any) => alert(`Failed to delete: ${err.message}`)
  });

  const renameMutation = useMutation({
    mutationFn: ({ id, name }: { id: string, name: string }) => apiFetch(`/lists/${id}`, { 
      method: 'PUT',
      body: JSON.stringify({ name })
    }),
    onSuccess: () => queryClient.invalidateQueries({ queryKey: ['recipientLists'] }),
    onError: (err: any) => alert(`Failed to rename: ${err.message}`)
  });

  const handleCreateList = (e: React.FormEvent) => {
    e.preventDefault();
    if (newListName.trim()) {
      createListMutation.mutate(newListName);
    }
  };

  if (isLoading) {
    return <div style={{ padding: '2rem' }}>Loading lists...</div>;
  }

  return (
    <div>
      <div className="page-header">
        <div>
          <h1 className="page-title">Recipient Lists</h1>
          <p className="text-muted">Manage your audiences and contacts</p>
        </div>
        <button className="btn btn-primary" onClick={() => setIsModalOpen(true)}>
          <Plus size={18} /> Create List
        </button>
      </div>

      <div style={styles.grid}>
        {lists?.map(list => (
          <div key={list.id} className="card" style={styles.listCard}>
            <div style={styles.listHeader}>
              <div style={styles.iconBox}>
                <Users size={24} color="var(--color-primary)" />
              </div>
              <div style={{ display: 'flex', gap: '0.5rem' }}>
                <button 
                  className="btn btn-secondary" 
                  style={{ padding: '0.5rem', borderRadius: '50%' }}
                  onClick={(e) => {
                    e.stopPropagation();
                    const newName = window.prompt('Enter new list name:', list.name);
                    if (newName && newName.trim() !== '' && newName !== list.name) {
                      renameMutation.mutate({ id: list.id, name: newName.trim() });
                    }
                  }}
                  title="Rename List"
                >
                  <Pencil size={18} />
                </button>
                <button 
                  className="btn btn-secondary" 
                  style={{ padding: '0.5rem', borderRadius: '50%' }}
                  onClick={() => navigate(`/lists/${list.id}`)}
                  title="View List"
                >
                  <ArrowRight size={18} />
                </button>
                <button 
                  className="btn btn-secondary" 
                  style={{ padding: '0.5rem', borderRadius: '50%', color: 'var(--color-danger)' }}
                  onClick={(e) => {
                    e.stopPropagation();
                    if (window.confirm('Are you sure you want to delete this list? (The recipients will remain in your global audience)')) {
                      deleteMutation.mutate(list.id);
                    }
                  }}
                  title="Delete List"
                >
                  <Trash2 size={18} />
                </button>
              </div>
            </div>
            <div>
              <h3 style={styles.listName}>{list.name}</h3>
              <p style={styles.listCount}>{list.totalCount} recipients</p>
            </div>
          </div>
        ))}
        {lists?.length === 0 && (
          <div style={{ gridColumn: '1 / -1', textAlign: 'center', padding: '4rem', color: 'var(--color-text-muted)' }}>
            No lists found. Create one to get started!
          </div>
        )}
      </div>

      {isModalOpen && (
        <div style={styles.modalOverlay}>
          <div className="card" style={styles.modal}>
            <h2 style={{ marginBottom: '1.5rem', fontSize: '1.25rem' }}>Create New List</h2>
            <form onSubmit={handleCreateList}>
              <div className="input-group">
                <label>List Name</label>
                <input 
                  type="text" 
                  className="input" 
                  autoFocus
                  placeholder="e.g. Q3 Newsletter Subscribers" 
                  value={newListName}
                  onChange={e => setNewListName(e.target.value)}
                  required
                />
              </div>
              <div style={styles.modalActions}>
                <button type="button" className="btn btn-secondary" onClick={() => setIsModalOpen(false)}>Cancel</button>
                <button type="submit" className="btn btn-primary" disabled={createListMutation.isPending}>
                  {createListMutation.isPending ? 'Creating...' : 'Create List'}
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
  grid: {
    display: 'grid',
    gridTemplateColumns: 'repeat(auto-fill, minmax(300px, 1fr))',
    gap: '1.5rem',
  },
  listCard: {
    display: 'flex',
    flexDirection: 'column' as const,
    gap: '1.5rem',
    cursor: 'pointer',
    transition: 'transform var(--transition-fast), box-shadow var(--transition-fast)',
  },
  listHeader: {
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
  listName: {
    fontSize: '1.125rem',
    fontWeight: 600,
    color: 'var(--color-text-main)',
    marginBottom: '0.25rem',
  },
  listCount: {
    fontSize: '0.875rem',
    color: 'var(--color-text-muted)',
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
    maxWidth: '400px',
    backgroundColor: 'var(--color-bg-card)',
  },
  modalActions: {
    display: 'flex',
    justifyContent: 'flex-end',
    gap: '1rem',
    marginTop: '2rem',
  }
};

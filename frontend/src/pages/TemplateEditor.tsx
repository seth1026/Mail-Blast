import React, { useState, useEffect } from 'react';
import { useParams, useNavigate } from 'react-router-dom';
import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query';
import { ArrowLeft, Save, Code } from 'lucide-react';
import { apiFetch } from '../lib/api';
import type { Template } from '../lib/api';

const DEFAULT_HTML = `<html>
  <body style="font-family: Arial, sans-serif; padding: 20px;">
    <h1>Hello {{firstName}},</h1>
    <p>Welcome to Mail-Blast!</p>
  </body>
</html>`;

export const TemplateEditor: React.FC = () => {
  const { id } = useParams<{ id: string }>();
  const navigate = useNavigate();
  const queryClient = useQueryClient();
  const isEditMode = !!id;

  const [formData, setFormData] = useState({
    name: '',
    subject: '',
    bodyHtml: DEFAULT_HTML,
    useAi: false,
    aiPrompt: 'Write a 3 paragraph cold email for {{company}} for the role of {{role}}...',
    resumeContext: '',
    signature: ''
  });

  const { data: template, isLoading } = useQuery({
    queryKey: ['template', id],
    queryFn: () => apiFetch<Template>(`/templates/${id}`),
    enabled: isEditMode
  });

  useEffect(() => {
    if (template) {
      setFormData({
        name: template.name,
        subject: template.subject,
        bodyHtml: template.bodyHtml || DEFAULT_HTML,
        useAi: template.useAi || false,
        aiPrompt: template.aiPrompt || '',
        resumeContext: (template as any).resumeContext || '',
        signature: (template as any).signature || ''
      });
    }
  }, [template]);

  const saveMutation = useMutation({
    mutationFn: (data: typeof formData) => {
      if (isEditMode) {
        return apiFetch<Template>(`/templates/${id}`, {
          method: 'PUT',
          body: JSON.stringify(data)
        });
      }
      return apiFetch<Template>('/templates', {
        method: 'POST',
        body: JSON.stringify(data)
      });
    },
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['templates'] });
      navigate('/templates');
    }
  });

  const handleSave = () => {
    if (formData.name && formData.subject && (formData.useAi ? formData.aiPrompt : formData.bodyHtml)) {
      saveMutation.mutate(formData);
    } else {
      alert('Please fill out all required fields');
    }
  };

  if (isLoading) return <div style={{ padding: '2rem' }}>Loading template...</div>;

  return (
    <div style={styles.container}>
      <div style={styles.header}>
        <div style={{ display: 'flex', alignItems: 'center', gap: '1rem' }}>
          <button style={styles.backBtn} onClick={() => navigate('/templates')}>
            <ArrowLeft size={16} />
          </button>
          <h1 style={styles.title}>{isEditMode ? 'Edit Template' : 'New Template'}</h1>
        </div>
        <button 
          className="btn btn-primary" 
          onClick={handleSave}
          disabled={saveMutation.isPending}
        >
          <Save size={18} /> {saveMutation.isPending ? 'Saving...' : 'Save Template'}
        </button>
      </div>

      <div style={styles.editorLayout}>
        <div style={styles.leftPane}>
          <div className="card" style={{ padding: '1.5rem', marginBottom: '1.5rem' }}>
            <div className="input-group">
              <label>Template Name</label>
              <input 
                type="text" 
                className="input" 
                placeholder="e.g. Welcome Email"
                value={formData.name}
                onChange={e => setFormData({...formData, name: e.target.value})}
              />
            </div>
            <div className="input-group" style={{ marginBottom: 0 }}>
              <label>Subject Line</label>
              <input 
                type="text" 
                className="input" 
                placeholder="e.g. Welcome to the platform, {{firstName}}!"
                value={formData.subject}
                onChange={e => setFormData({...formData, subject: e.target.value})}
              />
            </div>
            
            <div className="input-group" style={{ marginBottom: 0, marginTop: '1rem' }}>
              <label style={{ display: 'flex', alignItems: 'center', gap: '0.5rem', cursor: 'pointer' }}>
                <input 
                  type="checkbox" 
                  checked={formData.useAi}
                  onChange={e => setFormData({...formData, useAi: e.target.checked})}
                />
                <span style={{ fontWeight: 600, color: 'var(--color-primary)' }}>Use AI Personalization (Groq)</span>
              </label>
            </div>
          </div>

          <div className="card" style={{ flex: 1, display: 'flex', flexDirection: 'column', padding: 0, overflow: 'hidden' }}>
            <div style={styles.paneHeader}>
              <Code size={16} /> {formData.useAi ? 'AI System Prompt' : 'HTML Editor'}
            </div>
            {formData.useAi ? (
              <div style={{ display: 'flex', flexDirection: 'column', gap: '1rem', padding: '1.5rem', backgroundColor: '#f8f9fa', overflowY: 'auto', flex: 1 }}>
                <div style={{ flex: 1, display: 'flex', flexDirection: 'column' }}>
                  <label style={{ fontWeight: 600, marginBottom: '0.5rem', color: 'var(--color-text-main)' }}>AI System Prompt</label>
                  <textarea 
                    style={{...styles.codeArea, flex: 1, minHeight: '120px', backgroundColor: '#fff', color: '#333', border: '1px solid var(--color-border)', borderRadius: '4px', padding: '1rem'}}
                    placeholder="Write instructions for the AI. You can use variables like {{company}}, {{role}}, {{firstName}}..."
                    value={formData.aiPrompt}
                    onChange={e => setFormData({...formData, aiPrompt: e.target.value})}
                  />
                </div>
                <div style={{ flex: 1, display: 'flex', flexDirection: 'column' }}>
                  <label style={{ fontWeight: 600, marginBottom: '0.5rem', color: 'var(--color-text-main)' }}>Resume / Professional Context (Optional)</label>
                  <textarea 
                    style={{...styles.codeArea, flex: 1, minHeight: '120px', backgroundColor: '#fff', color: '#333', border: '1px solid var(--color-border)', borderRadius: '4px', padding: '1rem'}}
                    placeholder="Paste your resume (plain text or LaTeX code) or professional background here. The AI will extract relevant skills to strengthen your email."
                    value={formData.resumeContext}
                    onChange={e => setFormData({...formData, resumeContext: e.target.value})}
                  />
                </div>

                <div style={{ flex: 1, display: 'flex', flexDirection: 'column' }}>
                  <label style={{ fontWeight: 600, marginBottom: '0.5rem', color: 'var(--color-text-main)' }}>Email Signature</label>
                  <textarea 
                    style={{...styles.codeArea, flex: 1, minHeight: '120px', backgroundColor: '#fff', color: '#333', border: '1px solid var(--color-border)', borderRadius: '4px', padding: '1rem'}}
                    placeholder="Best regards,\nJohn Doe\nhttps://linkedin.com/in/johndoe"
                    value={formData.signature}
                    onChange={e => setFormData({...formData, signature: e.target.value})}
                  />
                </div>
              </div>
            ) : (
              <textarea 
                style={styles.codeArea}
                value={formData.bodyHtml}
                onChange={e => setFormData({...formData, bodyHtml: e.target.value})}
                spellCheck={false}
              />
            )}
          </div>
        </div>

        <div style={styles.rightPane}>
          <div className="card" style={{ flex: 1, display: 'flex', flexDirection: 'column', padding: 0, overflow: 'hidden' }}>
            <div style={styles.paneHeader}>Live Preview</div>
            <div style={styles.previewContainer}>
              {formData.useAi ? (
                <div style={{ textAlign: 'center', color: 'var(--color-text-muted)' }}>
                  <div style={{ fontSize: '3rem', marginBottom: '1rem' }}>✨</div>
                  <h3>AI Personalization Enabled</h3>
                  <p style={{ maxWidth: '300px', margin: '0 auto' }}>Emails will be dynamically generated for each recipient before the campaign starts based on your prompt.</p>
                </div>
              ) : (
                <iframe 
                  style={styles.iframe} 
                  srcDoc={formData.bodyHtml}
                  title="Template Preview"
                />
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
    display: 'flex',
    flexDirection: 'column' as const,
    height: 'calc(100vh - var(--topbar-height) - 4rem)', // viewport - topbar - page padding
  },
  header: {
    display: 'flex',
    justifyContent: 'space-between',
    alignItems: 'center',
    marginBottom: '1.5rem',
  },
  title: {
    fontSize: '1.5rem',
    fontWeight: 600,
  },
  backBtn: {
    display: 'flex',
    alignItems: 'center',
    justifyContent: 'center',
    width: '32px',
    height: '32px',
    borderRadius: 'var(--radius-md)',
    backgroundColor: 'var(--color-bg-card)',
    border: '1px solid var(--color-border)',
    color: 'var(--color-text-muted)',
    cursor: 'pointer',
    transition: 'all var(--transition-fast)',
  },
  editorLayout: {
    display: 'flex',
    gap: '1.5rem',
    flex: 1,
    minHeight: 0, // important for nested flex scroll
  },
  leftPane: {
    flex: 1,
    display: 'flex',
    flexDirection: 'column' as const,
    minHeight: 0,
  },
  rightPane: {
    flex: 1,
    display: 'flex',
    flexDirection: 'column' as const,
    minHeight: 0,
  },
  paneHeader: {
    padding: '0.75rem 1rem',
    backgroundColor: 'var(--color-bg-main)',
    borderBottom: '1px solid var(--color-border)',
    fontWeight: 500,
    fontSize: '0.875rem',
    color: 'var(--color-text-muted)',
    display: 'flex',
    alignItems: 'center',
    gap: '0.5rem',
  },
  codeArea: {
    flex: 1,
    width: '100%',
    padding: '1rem',
    fontFamily: 'monospace',
    fontSize: '14px',
    border: 'none',
    resize: 'none' as const,
    backgroundColor: '#1e1e1e',
    color: '#d4d4d4',
    outline: 'none',
  },
  previewContainer: {
    flex: 1,
    backgroundColor: '#f0f0f0',
    padding: '2rem',
    display: 'flex',
    alignItems: 'center',
    justifyContent: 'center',
  },
  iframe: {
    width: '100%',
    height: '100%',
    backgroundColor: '#ffffff',
    border: 'none',
    boxShadow: 'var(--shadow-md)',
    borderRadius: 'var(--radius-md)',
  }
};

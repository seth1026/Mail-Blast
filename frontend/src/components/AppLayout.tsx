import React from 'react';
import { Outlet, Navigate } from 'react-router-dom';
import { Sidebar } from './Sidebar';
import { Topbar } from './Topbar';
import { getAuthToken } from '../lib/api';

export const AppLayout: React.FC = () => {
  const token = getAuthToken();

  if (!token) {
    return <Navigate to="/login" replace />;
  }

  return (
    <div style={styles.container}>
      <Sidebar />
      <div style={styles.mainWrapper}>
        <Topbar />
        <main style={styles.content}>
          <div style={styles.pageContainer}>
            <Outlet />
          </div>
        </main>
      </div>
    </div>
  );
};

const styles = {
  container: {
    display: 'flex',
    minHeight: '100vh',
    width: '100%',
  },
  mainWrapper: {
    flex: 1,
    marginLeft: 'var(--sidebar-width)',
    display: 'flex',
    flexDirection: 'column' as const,
  },
  content: {
    flex: 1,
    padding: '2rem',
    backgroundColor: 'var(--color-bg-main)',
  },
  pageContainer: {
    maxWidth: '1200px',
    margin: '0 auto',
  }
};

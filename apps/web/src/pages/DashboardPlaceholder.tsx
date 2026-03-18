import { useAuth } from '../features/auth/AuthContext';
import { Button } from '../components/Button';

export function DashboardPlaceholder() {
  const { user, logout } = useAuth();

  return (
    <div
      style={{
        minHeight: '100vh',
        background: 'var(--color-bg)',
        display: 'flex',
        alignItems: 'center',
        justifyContent: 'center',
        fontFamily: 'var(--font-sans)',
      }}
    >
      <div style={{ textAlign: 'center', display: 'flex', flexDirection: 'column', gap: '16px', alignItems: 'center' }}>
        <h2 style={{ fontSize: '1.25rem', fontWeight: 600, color: 'var(--color-text-primary)', margin: 0 }}>
          Hoş geldiniz, {user?.displayName}
        </h2>
        <p style={{ color: 'var(--color-text-muted)', margin: 0, fontSize: '0.875rem' }}>
          Roller: {user?.roles.join(', ')}
        </p>
        <Button variant="secondary" onClick={logout}>
          Çıkış Yap
        </Button>
      </div>
    </div>
  );
}

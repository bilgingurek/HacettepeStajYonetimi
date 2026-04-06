import { useAuth } from '../features/auth/AuthContext';
import { Button } from '../components/Button';

export function DashboardPlaceholder() {
  const { user, logout } = useAuth();

  return (
    <div className="min-h-screen bg-bg flex items-center justify-center font-sans">
      <div className="text-center flex flex-col gap-4 items-center">
        <h2 className="text-h3 text-text-primary">Hoş geldiniz, {user?.displayName}</h2>
        <p className="text-body text-text-muted">Roller: {user?.roles.join(', ')}</p>
        <Button variant="secondary" onClick={logout}>Çıkış Yap</Button>
      </div>
    </div>
  );
}

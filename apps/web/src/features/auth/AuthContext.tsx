import { createContext, useCallback, useEffect, useState } from 'react';
import type { ReactNode } from 'react';
import type { AuthUser, RoleName } from '../../types/auth';
import { me, logout as logoutApi } from '../../services/auth';
import { TOKEN_KEY } from '../../services/apiClient';

export interface AuthContextValue {
  user: AuthUser | null;
  token: string | null;
  isLoading: boolean;
  login: (token: string, user: AuthUser) => void;
  logout: () => void;
}

// The context object must be in the same file as the Provider so the
// AuthProvider is the sole React component exported from this file.
// The eslint-disable below is intentional: react-refresh permits exporting
// a context alongside a component when they are architecturally coupled.
// eslint-disable-next-line react-refresh/only-export-components
export const AuthContext = createContext<AuthContextValue | null>(null);

export function AuthProvider({ children }: { children: ReactNode }) {
  const [user, setUser] = useState<AuthUser | null>(null);
  const [token, setToken] = useState<string | null>(null);
  const [isLoading, setIsLoading] = useState(true);

  useEffect(() => {
    const stored = localStorage.getItem(TOKEN_KEY);

    if (!stored) {
      Promise.resolve().then(() => setIsLoading(false));
      return;
    }

    me(stored)
      .then((data) => {
        setToken(stored);
        setUser({
          userId: data.userId,
          email: data.email,
          displayName: data.displayName,
          roles: data.roles as RoleName[],
        });
      })
      .catch(() => {
        localStorage.removeItem(TOKEN_KEY);
        setToken(null);
        setUser(null);
      })
      .finally(() => {
        setIsLoading(false);
      });
  }, []);

  const login = useCallback((newToken: string, newUser: AuthUser) => {
    localStorage.setItem(TOKEN_KEY, newToken);
    setToken(newToken);
    setUser(newUser);
  }, []);

  const logout = useCallback(async () => {
    if (token) {
      try {
        await logoutApi(token);
      } catch (error) {
        console.error('Error occurred while logging out:', error);
      }
    }
    localStorage.removeItem(TOKEN_KEY);
    setToken(null);
    setUser(null);
  }, [token]);

  return (
    <AuthContext.Provider value={{ user, token, isLoading, login, logout }}>
      {children}
    </AuthContext.Provider>
  );
}

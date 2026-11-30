import {
  createContext,
  useContext,
  useEffect,
  useMemo,
  useReducer,
  type ReactNode,
} from 'react';
import { authApi, setAuthToken } from '../services/api';

export interface SessionUser {
  email: string;
  nome: string;
}

interface AuthState {
  token: string | null;
  user: SessionUser | null;
  ready: boolean;
}

type AuthAction =
  | { type: 'HYDRATE'; token: string | null; user: SessionUser | null }
  | { type: 'LOGIN'; token: string; user: SessionUser }
  | { type: 'LOGOUT' };

interface AuthContextValue extends AuthState {
  login: (email: string, senha: string, nome?: string) => Promise<void>;
  cadastrar: (data: {
    nome: string;
    email: string;
    senha: string;
    telefone?: string;
  }) => Promise<void>;
  logout: () => void;
}

const STORAGE_KEY = 'agendapro.session';

const AuthContext = createContext<AuthContextValue | null>(null);

function reducer(state: AuthState, action: AuthAction): AuthState {
  switch (action.type) {
    case 'HYDRATE':
      return { token: action.token, user: action.user, ready: true };
    case 'LOGIN':
      return { token: action.token, user: action.user, ready: true };
    case 'LOGOUT':
      return { token: null, user: null, ready: true };
    default:
      return state;
  }
}

function persist(token: string | null, user: SessionUser | null) {
  if (!token || !user) {
    localStorage.removeItem(STORAGE_KEY);
    setAuthToken(null);
    return;
  }
  localStorage.setItem(STORAGE_KEY, JSON.stringify({ token, user }));
  setAuthToken(token);
}

export function AuthProvider({ children }: { children: ReactNode }) {
  const [state, dispatch] = useReducer(reducer, {
    token: null,
    user: null,
    ready: false,
  });

  useEffect(() => {
    try {
      const raw = localStorage.getItem(STORAGE_KEY);
      if (!raw) {
        dispatch({ type: 'HYDRATE', token: null, user: null });
        return;
      }
      const parsed = JSON.parse(raw) as { token: string; user: SessionUser };
      setAuthToken(parsed.token);
      dispatch({ type: 'HYDRATE', token: parsed.token, user: parsed.user });
    } catch {
      localStorage.removeItem(STORAGE_KEY);
      dispatch({ type: 'HYDRATE', token: null, user: null });
    }
  }, []);

  const value = useMemo<AuthContextValue>(
    () => ({
      ...state,
      async login(email, senha, nome) {
        const response = await authApi.login(email.trim().toLowerCase(), senha);
        const user = { email: email.trim().toLowerCase(), nome: nome ?? email.split('@')[0] };
        persist(response.token, user);
        dispatch({ type: 'LOGIN', token: response.token, user });
      },
      async cadastrar(data) {
        const usuario = await authApi.cadastrar({
          nome: data.nome,
          email: data.email.trim().toLowerCase(),
          senha: data.senha,
          telefone: data.telefone,
        });
        const response = await authApi.login(usuario.email, data.senha);
        const user = { email: usuario.email, nome: usuario.nome };
        persist(response.token, user);
        dispatch({ type: 'LOGIN', token: response.token, user });
      },
      logout() {
        persist(null, null);
        dispatch({ type: 'LOGOUT' });
      },
    }),
    [state]
  );

  return <AuthContext.Provider value={value}>{children}</AuthContext.Provider>;
}

export function useAuth() {
  const ctx = useContext(AuthContext);
  if (!ctx) throw new Error('useAuth deve ser usado dentro de AuthProvider.');
  return ctx;
}

import { useState, useEffect, createContext, useContext, ReactNode } from 'react';
import { authApi } from '@/lib/api';

interface User {
  id: string;
  email: string;
  full_name?: string;
  avatar_url?: string;
}

interface Session {
  user: User;
  token: string;
}

interface AuthContextType {
  user: User | null;
  session: Session | null;
  loading: boolean;
  signUp: (email: string, password: string, fullName?: string) => Promise<{ error: Error | null }>;
  signIn: (email: string, password: string) => Promise<{ error: Error | null }>;
  signInWithGoogle: () => Promise<{ error: Error | null }>;
  signOut: () => Promise<void>;
}

const AuthContext = createContext<AuthContextType | undefined>(undefined);

export function AuthProvider({ children }: { children: ReactNode }) {
  const [user, setUser] = useState<User | null>(null);
  const [session, setSession] = useState<Session | null>(null);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    // Check for stored user on app start
    const checkStoredUser = async () => {
      try {
        console.log('Checking for stored user...');
        const storedUser = await authApi.getProfile();

        if (storedUser) {
          console.log('Found stored user:', storedUser);
          const sessionData = {
            user: {
              id: storedUser.id,
              email: storedUser.email,
              full_name: storedUser.user_metadata?.full_name,
            },
            token: 'fake_token',
          };
          setSession(sessionData);
          setUser(sessionData.user);
        } else {
          console.log('No stored user found');
        }
      } catch (error) {
        console.error('Error checking stored user:', error);
      } finally {
        setLoading(false);
      }
    };

    checkStoredUser();
  }, []);


  const signUp = async (email: string, password: string, fullName?: string) => {
    try {
      console.log('Signing up user:', email);
      const response = await authApi.register(email, password, fullName);

      // Set the user in state
      const sessionData = {
        user: {
          id: response.user.id,
          email: response.user.email,
          full_name: response.user.user_metadata?.full_name,
        },
        token: response.token,
      };
      setSession(sessionData);
      setUser(sessionData.user);

      return { error: null };
    } catch (error) {
      return { error: error as Error };
    }
  };

  const signIn = async (email: string, password: string) => {
    try {
      console.log('Signing in user:', email);
      const response = await authApi.login(email, password);

      // Set the user in state
      const sessionData = {
        user: {
          id: response.user.id,
          email: response.user.email,
          full_name: response.user.user_metadata?.full_name,
        },
        token: response.token,
      };
      setSession(sessionData);
      setUser(sessionData.user);

      return { error: null };
    } catch (error) {
      return { error: error as Error };
    }
  };

  const signInWithGoogle = async () => {
    return { error: new Error('Google login not available in offline mode') };
  };

  const signOut = async () => {
    try {
      console.log('Signing out user');
      await authApi.logout();
      setUser(null);
      setSession(null);
    } catch (error) {
      console.error('Logout error:', error);
    }
  };

  return (
    <AuthContext.Provider value={{
      user,
      session,
      loading,
      signUp,
      signIn,
      signInWithGoogle,
      signOut,
    }}>
      {children}
    </AuthContext.Provider>
  );
}

export function useAuth() {
  const context = useContext(AuthContext);
  if (context === undefined) {
    throw new Error('useAuth must be used within an AuthProvider');
  }
  return context;
}

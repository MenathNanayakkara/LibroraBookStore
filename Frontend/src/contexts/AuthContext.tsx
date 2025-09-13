import { createContext, useContext, useEffect, useState } from "react";
import { useNavigate } from "react-router-dom";
import { authService, User } from "@/services/authService";

type AppRole = 'customer' | 'admin' | 'super_admin' | 'manager' | 'inventory_staff' | 'sales_staff' | 'support_staff' | 'marketing_staff';

interface AuthContextType {
  user: User | null;
  userRole: AppRole | null;
  loading: boolean;
  signUp: (username: string, email: string, password: string, userType: AppRole, fullName?: string, phoneNumber?: string, address?: string) => Promise<{ error: any }>;
  signIn: (identifier: string, password: string) => Promise<{ error: any; user?: User }>;
  signOut: () => Promise<void>;
}

const AuthContext = createContext<AuthContextType | undefined>(undefined);

export function AuthProvider({ children }: { children: React.ReactNode }) {
  const [user, setUser] = useState<User | null>(null);
  const [userRole, setUserRole] = useState<AppRole | null>(null);
  const [loading, setLoading] = useState(true);
  const navigate = useNavigate();

  useEffect(() => {
    // Initialize authentication on app start
    const initializeAuth = async () => {
      try {
        const user = await authService.initializeAuth();
        if (user) {
          // Load customer name if user is a customer
          if (user.userType?.toLowerCase() === 'customer') {
            try {
              const response = await fetch(`http://localhost:8080/api/customers/user/${user.id}`, {
                headers: {
                  'Authorization': `Bearer ${localStorage.getItem('auth_token')}`,
                  'Content-Type': 'application/json',
                },
              });

              if (response.ok) {
                const customerData = await response.json();
                user.customerName = customerData.name;
              }
            } catch (error) {
              console.error('Failed to load customer name:', error);
            }
          }

          setUser(user);
          setUserRole(user.userType.toLowerCase() as AppRole);
        }
      } catch (error) {
        console.error('Auth initialization failed:', error);
      } finally {
        setLoading(false);
      }
    };

    initializeAuth();
  }, []);

  const signUp = async (username: string, email: string, password: string, userType: AppRole, fullName?: string, phoneNumber?: string, address?: string) => {
    try {
      const result = await authService.register({
        username,
        email,
        password,
        userType: userType.toUpperCase(),
        fullName,
        phoneNumber,
        address
      });

      if (result) {
        setUser(result.user);
        setUserRole(result.user.userType.toLowerCase() as AppRole);
        return { error: null };
      }
      return { error: new Error('Registration failed') };
    } catch (error) {
      return { error };
    }
  };

  const signIn = async (identifier: string, password: string) => {
    try {
      const result = await authService.login({ identifier, password });

      if (result) {
        // Load customer name if user is a customer
        if (result.user.userType?.toLowerCase() === 'customer') {
          try {
            const response = await fetch(`http://localhost:8080/api/customers/user/${result.user.id}`, {
              headers: {
                'Authorization': `Bearer ${result.token}`,
                'Content-Type': 'application/json',
              },
            });

            if (response.ok) {
              const customerData = await response.json();
              result.user.customerName = customerData.name;
            }
          } catch (error) {
            console.error('Failed to load customer name:', error);
          }
        }

        setUser(result.user);
        setUserRole(result.user.userType.toLowerCase() as AppRole);
        return { error: null, user: result.user };
      }
      return { error: new Error('Login failed') };
    } catch (error) {
      return { error };
    }
  };

  const signOut = async () => {
    authService.logout();
    setUser(null);
    setUserRole(null);

    // Clear cart when customer signs out
    localStorage.removeItem('cart');

    // Dispatch custom event to notify CartContext
    window.dispatchEvent(new CustomEvent('localStorageChange', {
      detail: { key: 'cart', newValue: null }
    }));

    navigate('/auth');
  };

  return (
    <AuthContext.Provider value={{ user, userRole, loading, signUp, signIn, signOut }}>
      {children}
    </AuthContext.Provider>
  );
}

export function useAuth() {
  const context = useContext(AuthContext);
  if (context === undefined) {
    throw new Error("useAuth must be used within an AuthProvider");
  }
  return context;
}

// Backend authentication service
const API_BASE_URL = 'http://localhost:8080/api/users';

export interface User {
  id: number;
  username: string;
  customerName?: string;
  email: string;
  userType: string;
  isActive: boolean;
  lastLogin?: string;
  createdAt?: string;
  updatedAt?: string;
}

export interface AuthResponse {
  user: User;
  token: string;
  message: string;
}

export interface LoginCredentials {
  identifier: string; // username or email
  password: string;
}

export interface RegisterData {
  username: string;
  email: string;
  password: string;
  userType?: string;
  fullName?: string;
  phoneNumber?: string;
  address?: string;
}

class AuthService {
  private token: string | null = localStorage.getItem('auth_token');
  private user: User | null = null;

  // Initialize user from stored token
  async initializeAuth(): Promise<User | null> {
    if (!this.token) {
      return null;
    }

    try {
      const response = await fetch(`${API_BASE_URL}/validate-token`, {
        method: 'POST',
        headers: {
          'Content-Type': 'application/json',
        },
        body: JSON.stringify({ token: this.token }),
      });

      if (response.ok) {
        const data = await response.json();
        this.user = data.user;
        return this.user;
      } else {
        // Token is invalid, remove it
        this.clearAuth();
        return null;
      }
    } catch (error) {
      console.error('Token validation failed:', error);
      this.clearAuth();
      return null;
    }
  }

  async login(credentials: LoginCredentials): Promise<{ user: User; token: string } | null> {
    try {
      const response = await fetch(`${API_BASE_URL}/authenticate`, {
        method: 'POST',
        headers: {
          'Content-Type': 'application/json',
        },
        body: JSON.stringify(credentials),
      });

      const data = await response.json();

      if (response.ok) {
        this.token = data.token;
        this.user = data.user;
        localStorage.setItem('auth_token', this.token);
        return { user: this.user, token: this.token };
      } else {
        throw new Error(data.error || 'Login failed');
      }
    } catch (error) {
      console.error('Login error:', error);
      throw error;
    }
  }

  async register(userData: RegisterData): Promise<{ user: User; token: string } | null> {
    try {
      // Default userType to CUSTOMER if not provided
      const dataToSend = {
        ...userData,
        userType: userData.userType || 'CUSTOMER'
      };

      const response = await fetch(`${API_BASE_URL}/register`, {
        method: 'POST',
        headers: {
          'Content-Type': 'application/json',
        },
        body: JSON.stringify(dataToSend),
      });

      const data = await response.json();

      if (response.ok) {
        this.token = data.token;
        this.user = data.user;
        localStorage.setItem('auth_token', this.token);
        return { user: this.user, token: this.token };
      } else {
        throw new Error(data.error || 'Registration failed');
      }
    } catch (error) {
      console.error('Registration error:', error);
      throw error;
    }
  }

  logout(): void {
    this.clearAuth();
  }

  private clearAuth(): void {
    this.token = null;
    this.user = null;
    localStorage.removeItem('auth_token');
    // Clear cart when user logs out
    localStorage.removeItem('cart');

    // Dispatch custom event to notify CartContext
    window.dispatchEvent(new CustomEvent('localStorageChange', {
      detail: { key: 'cart', newValue: null }
    }));
  }

  getToken(): string | null {
    return this.token;
  }

  getUser(): User | null {
    return this.user;
  }

  isAuthenticated(): boolean {
    return this.token !== null && this.user !== null;
  }

  // Helper method to get auth headers for API calls
  getAuthHeaders(): Record<string, string> {
    const headers: Record<string, string> = {
      'Content-Type': 'application/json',
    };

    if (this.token) {
      headers['Authorization'] = `Bearer ${this.token}`;
    }

    return headers;
  }
}

export const authService = new AuthService();

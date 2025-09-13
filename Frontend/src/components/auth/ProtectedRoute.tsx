import { Navigate } from "react-router-dom";
import { useAuth } from "@/contexts/AuthContext";

type AppRole = 'customer' | 'admin' | 'super_admin' | 'manager' | 'inventory_staff' | 'sales_staff' | 'support_staff' | 'marketing_staff';

interface ProtectedRouteProps {
  children: React.ReactNode;
  allowedRoles?: AppRole[];
}

export function ProtectedRoute({ children, allowedRoles }: ProtectedRouteProps) {
  const { user, userRole, loading } = useAuth();

  if (loading) {
    return (
      <div className="min-h-screen flex items-center justify-center">
        <div className="text-center">
          <div className="animate-spin rounded-full h-12 w-12 border-b-2 border-primary mx-auto"></div>
          <p className="mt-4 text-muted-foreground">Loading...</p>
        </div>
      </div>
    );
  }

  if (!user) {
    return <Navigate to="/auth" replace />;
  }

  if (allowedRoles && userRole && !allowedRoles.includes(userRole)) {
    // Redirect users to their first navigation page based on role
    if (userRole === 'admin' || userRole === 'super_admin' || userRole === 'manager') {
      return <Navigate to="/admin" replace />;
    } else if (userRole === 'inventory_staff') {
      return <Navigate to="/inventory" replace />;
    } else if (userRole === 'marketing_staff') {
      return <Navigate to="/marketing" replace />;
    } else if (userRole === 'sales_staff') {
      return <Navigate to="/sales" replace />;
    } else if (userRole === 'support_staff') {
      return <Navigate to="/support" replace />;
    } else {
      return <Navigate to="/" replace />; // Default for customer
    }
  }

  return <>{children}</>;
}

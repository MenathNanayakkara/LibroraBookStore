import { Toaster } from "@/components/ui/toaster";
import { Toaster as Sonner } from "@/components/ui/sonner";
import { TooltipProvider } from "@/components/ui/tooltip";
import { QueryClient, QueryClientProvider } from "@tanstack/react-query";
import { BrowserRouter, Routes, Route } from "react-router-dom";
import { AuthProvider } from "./contexts/AuthContext";
import { ProtectedRoute } from "./components/auth/ProtectedRoute";
import { AppLayout } from "./components/layout/AppLayout";
import Auth from "./pages/Auth";
import Profile from "./pages/Profile";
import Admin from "./pages/Admin";
import Inventory from "./pages/Inventory";
import Customer from "./pages/Customer";
import Cart from "./pages/Cart";
import MyOrders from "./pages/MyOrders";
import Sales from "./pages/Sales";
import Payment from "./pages/Payment";
import PaymentHistory from "./pages/PaymentHistory";
import PaymentDetails from "./pages/PaymentDetails";
import AdminPayments from "./pages/AdminPayments";
import Marketing from "./pages/Marketing";
import CustomerPromotions from "./pages/CustomerPromotions";
import Support from "./pages/Support";
import CustomerSupport from "./pages/CustomerSupport";
import { CartProvider } from "./contexts/CartContext";
import NotFound from "./pages/NotFound";

const queryClient = new QueryClient();

const App = () => (
  <QueryClientProvider client={queryClient}>
    <TooltipProvider>
      <Toaster />
      <Sonner />
      <BrowserRouter>
        <AuthProvider>
          <CartProvider>
            <Routes>
              <Route path="/auth" element={<Auth />} />
              <Route element={<ProtectedRoute><AppLayout /></ProtectedRoute>}>
                <Route index element={
                  <ProtectedRoute allowedRoles={['customer']}>
                    <Customer />
                  </ProtectedRoute>
                } />
                <Route path="/profile" element={<Profile />} />
                <Route path="/support" element={
                  <ProtectedRoute allowedRoles={['admin', 'super_admin', 'manager', 'support_staff']}>
                    <Support />
                  </ProtectedRoute>
                } />
                <Route path="/customer-support" element={
                  <ProtectedRoute allowedRoles={['customer']}>
                    <CustomerSupport />
                  </ProtectedRoute>
                } />
                <Route path="/marketing" element={
                  <ProtectedRoute allowedRoles={['admin', 'super_admin', 'manager', 'marketing_staff']}>
                    <Marketing />
                  </ProtectedRoute>
                } />
                <Route path="/promotions" element={
                  <ProtectedRoute allowedRoles={['customer']}>
                    <CustomerPromotions />
                  </ProtectedRoute>
                } />
                <Route path="/payment" element={
                  <ProtectedRoute allowedRoles={['customer']}>
                    <Payment />
                  </ProtectedRoute>
                } />
                <Route path="/payments/history" element={
                  <ProtectedRoute allowedRoles={['customer']}>
                    <PaymentHistory />
                  </ProtectedRoute>
                } />
                <Route path="/payments/:id" element={
                  <ProtectedRoute allowedRoles={['customer']}>
                    <PaymentDetails />
                  </ProtectedRoute>
                } />
                <Route path="/admin/payments" element={
                  <ProtectedRoute allowedRoles={['admin', 'super_admin', 'manager']}>
                    <AdminPayments />
                  </ProtectedRoute>
                } />
                <Route path="/sales" element={
                  <ProtectedRoute allowedRoles={['admin', 'super_admin', 'manager', 'sales_staff']}>
                    <Sales />
                  </ProtectedRoute>
                } />
                <Route path="/orders" element={
                  <ProtectedRoute allowedRoles={['customer']}>
                    <MyOrders />
                  </ProtectedRoute>
                } />
                <Route path="/cart" element={
                  <ProtectedRoute allowedRoles={['customer']}>
                    <Cart />
                  </ProtectedRoute>
                } />
                <Route path="/inventory" element={
                  <ProtectedRoute allowedRoles={['admin', 'super_admin', 'manager', 'inventory_staff']}>
                    <Inventory />
                  </ProtectedRoute>
                } />
                <Route path="/admin" element={
                  <ProtectedRoute allowedRoles={['admin', 'super_admin', 'manager']}>
                    <Admin />
                  </ProtectedRoute>
                } />
              </Route>
              <Route path="*" element={<NotFound />} />
            </Routes>
          </CartProvider>
        </AuthProvider>
      </BrowserRouter>
    </TooltipProvider>
  </QueryClientProvider>
);

export default App;

import { useState, useEffect } from "react";
import { Button } from "@/components/ui/button";
import { Card, CardContent } from "@/components/ui/card";
import { ShoppingCart, TrendingUp, DollarSign, Plus, Loader2 } from "lucide-react";
import { Order, OrderStatus, PaymentStatus, OrderStatusLabels } from "@/types/order";
import { OrderTable } from "@/components/sales/OrderTable";
import { OrderDialog } from "@/components/sales/OrderDialog";
import { toast } from "@/hooks/use-toast";
import { apiService } from "@/services/api";

const Sales = () => {
  const [orders, setOrders] = useState<Order[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);
  const [dialogOpen, setDialogOpen] = useState(false);
  const [stats, setStats] = useState({
    totalRevenue: 0,
    totalOrders: 0,
    processingOrders: 0
  });

  // Fetch orders and stats on component mount
  useEffect(() => {
    fetchOrders();
    fetchStats();
  }, []);

  const fetchOrders = async () => {
    try {
      setLoading(true);
      setError(null);
      const orders = await apiService.getOrders(); // Get all orders
      setOrders(orders || []);
    } catch (err) {
      setError('Failed to fetch orders');
      toast({
        title: "Error",
        description: "Failed to fetch orders from database",
        variant: "destructive"
      });
    } finally {
      setLoading(false);
    }
  };

  const fetchStats = async () => {
    try {
      const revenueStats = await apiService.getOrderStats();
      setStats({
        totalRevenue: revenueStats.totalRevenue || 0,
        totalOrders: revenueStats.totalOrders || 0,
        processingOrders: revenueStats.processingOrders || 0
      });
    } catch (err) {
      // Fallback to calculating from orders
      setStats({
        totalRevenue: orders.reduce((sum, o) => sum + o.totalAmount, 0),
        totalOrders: orders.length,
        processingOrders: orders.filter((o) => o.status === OrderStatus.PROCESSING).length
      });
    }
  };

  const handleUpdateStatus = async (id: number, status: OrderStatus) => {
    try {
      const updatedOrder = await apiService.updateOrderStatus(id.toString(), status);

      // Update local state immediately
      setOrders(orders.map((o) => (o.id === id ? { ...o, status } : o)));

      toast({
        title: "Order Updated",
        description: `Order #${id} status changed to ${OrderStatusLabels[status]}`
      });

      // Refresh stats after update
      fetchStats();

      // Also refresh orders to ensure we have the latest data
      setTimeout(() => {
        fetchOrders();
      }, 1000);
    } catch (err) {
      toast({
        title: "Error",
        description: `Failed to update order status: ${err.message}`,
        variant: "destructive"
      });
    }
  };

  const handleDeleteOrder = async (id: number) => {
    try {
      await apiService.deleteOrder(id.toString());
      setOrders(orders.filter((o) => o.id !== id));
      toast({ title: "Order Cancelled", description: "Order has been cancelled." });
      // Refresh stats after deletion
      fetchStats();
    } catch (err) {
      toast({
        title: "Error",
        description: "Failed to cancel order",
        variant: "destructive"
      });
    }
  };

  if (loading) {
    return (
      <div className="min-h-screen bg-background flex items-center justify-center">
        <div className="flex items-center gap-2">
          <Loader2 className="h-6 w-6 animate-spin" />
          <span>Loading orders...</span>
        </div>
      </div>
    );
  }

  if (error) {
    return (
      <div className="min-h-screen bg-background flex items-center justify-center">
        <div className="text-center">
          <p className="text-red-500 mb-4">{error}</p>
          <Button onClick={fetchOrders}>Retry</Button>
        </div>
      </div>
    );
  }

  return (
    <div className="min-h-screen bg-background">
      <header className="border-b bg-card">
        <div className="container mx-auto px-6 py-6">
          <div className="flex items-center justify-between">
            <div>
              <h1 className="text-3xl font-bold">Sales & Order Management</h1>
              <p className="text-muted-foreground mt-1">
                Track and manage customer orders
              </p>
            </div>
            <div className="flex gap-2">
              <Button onClick={fetchOrders} variant="outline" className="gap-2">
                <TrendingUp className="h-4 w-4" />
                Refresh
              </Button>
              <Button onClick={() => setDialogOpen(true)} className="gap-2">
                <Plus className="h-5 w-5" />
                Create Order
              </Button>
            </div>
          </div>
        </div>
      </header>

      <main className="container mx-auto px-6 py-8 space-y-8">
        <section>
          <h2 className="text-2xl font-semibold mb-4">Sales Overview</h2>
          <div className="grid grid-cols-1 md:grid-cols-3 gap-6">
            <Card>
              <CardContent className="pt-6">
                <div className="flex items-center justify-between">
                  <div>
                    <p className="text-sm text-muted-foreground">Total Orders</p>
                    <h3 className="text-3xl font-bold mt-2">{stats.totalOrders}</h3>
                  </div>
                  <ShoppingCart className="h-12 w-12 text-blue-500" />
                </div>
              </CardContent>
            </Card>
            <Card>
              <CardContent className="pt-6">
                <div className="flex items-center justify-between">
                  <div>
                    <p className="text-sm text-muted-foreground">Total Revenue</p>
                    <h3 className="text-3xl font-bold mt-2">LKR {stats.totalRevenue.toFixed(2)}</h3>
                  </div>
                  <DollarSign className="h-12 w-12 text-green-500" />
                </div>
              </CardContent>
            </Card>
            <Card>
              <CardContent className="pt-6">
                <div className="flex items-center justify-between">
                  <div>
                    <p className="text-sm text-muted-foreground">Processing</p>
                    <h3 className="text-3xl font-bold mt-2">{stats.processingOrders}</h3>
                  </div>
                  <TrendingUp className="h-12 w-12 text-orange-500" />
                </div>
              </CardContent>
            </Card>
          </div>
        </section>

        <section>
          <h2 className="text-2xl font-semibold mb-4">Order Management</h2>
          {orders.length === 0 ? (
            <Card>
              <CardContent className="pt-6 text-center">
                <ShoppingCart className="h-12 w-12 text-muted-foreground mx-auto mb-4" />
                <p className="text-muted-foreground">No orders found</p>
              </CardContent>
            </Card>
          ) : (
            <OrderTable
              orders={orders}
              onUpdateStatus={handleUpdateStatus}
              onDelete={handleDeleteOrder}
            />
          )}
        </section>
      </main>

      <OrderDialog open={dialogOpen} onOpenChange={setDialogOpen} />
    </div>
  );
};

export default Sales;

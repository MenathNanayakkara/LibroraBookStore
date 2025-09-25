import React, { useState, useEffect } from 'react';
import { Card, CardContent, CardHeader, CardTitle } from '@/components/ui/card';
import { Button } from '@/components/ui/button';
import { Badge } from '@/components/ui/badge';
import { useAuth } from '@/contexts/AuthContext';
import { apiService } from '@/services/api';
import { useToast } from '@/hooks/use-toast';
import {
  Package,
  Calendar,
  MapPin,
  CreditCard,
  Eye,
  ShoppingBag,
  ArrowLeft
} from 'lucide-react';

interface OrderItem {
  id: number;
  book: {
    id: number;
    title: string;
    author: string;
    price: number;
    coverImage?: string;
  };
  quantity: number;
  price: number;
  originalPrice?: number;
  discountAmount?: number;
  discountPercentage?: number;
  appliedPromotionId?: number;
}

interface Order {
  id: number;
  customerId: number;
  customerName: string;
  totalAmount: number;
  originalTotalAmount?: number;
  totalDiscountAmount?: number;
  appliedPromotionIds?: string;
  status: 'PLACED' | 'PROCESSING' | 'READY' | 'DELIVERED' | 'CANCELLED';
  paymentStatus: 'UNPAID' | 'PENDING' | 'PAID' | 'REFUNDED';
  orderDate: string;
  deliveryAddress: string;
  orderItems: OrderItem[];
}

const MyOrders: React.FC = () => {
  const { user } = useAuth();
  const [orders, setOrders] = useState<Order[]>([]);
  const [loading, setLoading] = useState(true);
  const [selectedOrder, setSelectedOrder] = useState<Order | null>(null);
  const { toast } = useToast();

  // Handle Pay Now button click
  const handlePayNow = (order: Order) => {
    // Navigate to payment page with order details
    window.location.href = `/payment?orderId=${order.id}&amount=${order.totalAmount}&fromOrder=true`;
  };

  // Load orders from the database
  const loadOrders = async () => {
    try {
      setLoading(true);

      if (user?.id) {
        // Load user-specific orders
        const userOrders = await apiService.getOrdersByUserId(user.id.toString());
        setOrders(userOrders || []);
      } else {
        // Load demo orders for unauthenticated users
        const response = await fetch('http://localhost:8080/api/orders/user/1');
        if (response.ok) {
          const ordersData = await response.json();
          setOrders(ordersData || []);
        } else {
          setOrders([]);
        }
      }
    } catch (error) {
      toast({
        title: "Error",
        description: "Failed to load orders. Please try again later.",
        variant: "destructive"
      });
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    loadOrders();

    // Set up auto-refresh every 30 seconds to catch status updates from admin
    const refreshInterval = setInterval(() => {
      loadOrders();
    }, 30000);

    return () => clearInterval(refreshInterval);
  }, [user]);

  const getStatusColor = (status: string) => {
    switch (status) {
      case 'PLACED': return 'bg-blue-100 text-blue-800';
      case 'PROCESSING': return 'bg-yellow-100 text-yellow-800';
      case 'READY': return 'bg-purple-100 text-purple-800';
      case 'DELIVERED': return 'bg-green-100 text-green-800';
      case 'CANCELLED': return 'bg-red-100 text-red-800';
      default: return 'bg-gray-100 text-gray-800';
    }
  };

  const getPaymentStatusColor = (status: string) => {
    switch (status) {
      case 'PAID': return 'bg-green-100 text-green-800';
      case 'UNPAID': return 'bg-red-100 text-red-800';
      case 'PENDING': return 'bg-yellow-100 text-yellow-800';
      case 'REFUNDED': return 'bg-gray-100 text-gray-800';
      default: return 'bg-gray-100 text-gray-800';
    }
  };

  const formatDate = (dateString: string) => {
    return new Date(dateString).toLocaleDateString('en-US', {
      year: 'numeric',
      month: 'long',
      day: 'numeric'
    });
  };

  if (loading) {
    return (
      <div className="container mx-auto px-4 py-8">
        <div className="flex items-center justify-center min-h-[400px]">
          <div className="text-center">
            <Package className="h-12 w-12 mx-auto mb-4 text-muted-foreground animate-pulse" />
            <p className="text-muted-foreground">Loading your orders...</p>
          </div>
        </div>
      </div>
    );
  }

  return (
    <div className="container mx-auto px-4 py-8">
      <div className="mb-8">
        <div className="flex items-center gap-4 mb-4">
          <Button
            variant="outline"
            size="sm"
            onClick={() => window.history.back()}
          >
            <ArrowLeft className="h-4 w-4 mr-2" />
            Back
          </Button>
          <h1 className="text-3xl font-bold">My Orders</h1>
        </div>

        <div className="flex items-center gap-4 mb-6">
          <Button asChild>
            <a href="/">Browse Books</a>
          </Button>
          {!user && (
            <Button asChild variant="outline">
              <a href="/auth">Login</a>
            </Button>
          )}
        </div>

      </div>

      {orders.length === 0 ? (
        <Card className="max-w-2xl mx-auto">
          <CardContent className="flex flex-col items-center justify-center py-12">
            <ShoppingBag className="h-16 w-16 text-muted-foreground mb-4" />
            <h3 className="text-xl font-semibold mb-2">No Orders Yet</h3>
            <p className="text-muted-foreground text-center mb-6">
              You haven't placed any orders yet. Start shopping to see your orders here.
            </p>
            <Button asChild>
              <a href="/">Start Shopping</a>
            </Button>
          </CardContent>
        </Card>
      ) : (
        <div className="space-y-6">
          {orders.map((order) => (
            <Card key={order.id} className="hover:shadow-lg transition-shadow">
              <CardHeader>
                <div className="flex justify-between items-start">
                  <div>
                    <CardTitle className="flex items-center gap-2">
                      <Package className="h-5 w-5" />
                      Order #{order.id}
                    </CardTitle>
                    <p className="text-sm text-muted-foreground mt-1">
                      Placed on {formatDate(order.orderDate)}
                    </p>
                  </div>
                  <div className="flex gap-2">
                    <Badge className={getStatusColor(order.status)}>
                      {order.status}
                    </Badge>
                    <Badge className={getPaymentStatusColor(order.paymentStatus)}>
                      {order.paymentStatus}
                    </Badge>
                  </div>
                </div>
              </CardHeader>

              <CardContent>
                <div className="grid md:grid-cols-2 gap-6">
                  {/* Order Items */}
                  <div>
                    <h4 className="font-semibold mb-3">Items ({order.orderItems.length})</h4>
                    <div className="space-y-3">
                      {order.orderItems.map((item) => (
                        <div key={item.id} className="flex items-center gap-3 p-3 border rounded-lg">
                          {item.book.coverImage && (
                            <img
                              src={item.book.coverImage}
                              alt={item.book.title}
                              className="w-12 h-16 object-cover rounded"
                            />
                          )}
                          <div className="flex-1">
                            <h5 className="font-medium">{item.book.title}</h5>
                            <p className="text-sm text-muted-foreground">by {item.book.author}</p>
                            {item.originalPrice && item.originalPrice > item.price && (
                              <p className="text-sm text-muted-foreground">
                                Original: LKR {item.originalPrice.toFixed(2)}
                              </p>
                            )}
                            <p className="text-sm">Qty: {item.quantity} × LKR {item.price.toFixed(2)}</p>
                            {item.discountPercentage && item.discountPercentage > 0 && (
                              <p className="text-sm text-green-600">
                                {item.discountPercentage}% off
                              </p>
                            )}
                          </div>
                        </div>
                      ))}
                    </div>
                  </div>

                  {/* Order Details */}
                  <div className="space-y-4">
                    <div>
                      <h4 className="font-semibold mb-3 flex items-center gap-2">
                        <Calendar className="h-4 w-4" />
                        Order Details
                      </h4>
                      <div className="space-y-2 text-sm">
                        <div className="flex justify-between">
                          <span className="text-muted-foreground">Customer:</span>
                          <span>{order.customerName}</span>
                        </div>
                        {order.originalTotalAmount && order.originalTotalAmount > order.totalAmount && (
                          <div className="flex justify-between">
                            <span className="text-muted-foreground">Original Total:</span>
                            <span>LKR {order.originalTotalAmount.toFixed(2)}</span>
                          </div>
                        )}
                        {order.totalDiscountAmount && order.totalDiscountAmount > 0 && (
                          <div className="flex justify-between text-green-600">
                            <span className="text-muted-foreground">Discount Applied:</span>
                            <span>-LKR {order.totalDiscountAmount.toFixed(2)}</span>
                          </div>
                        )}
                        <div className="flex justify-between">
                          <span className="text-muted-foreground">Total Amount:</span>
                          <span className="font-semibold">LKR {order.totalAmount.toFixed(2)}</span>
                        </div>
                        <div className="flex justify-between">
                          <span className="text-muted-foreground">Status:</span>
                          <Badge className={getStatusColor(order.status)}>
                            {order.status}
                          </Badge>
                        </div>
                        <div className="flex justify-between">
                          <span className="text-muted-foreground">Payment:</span>
                          <Badge className={getPaymentStatusColor(order.paymentStatus)}>
                            {order.paymentStatus}
                          </Badge>
                        </div>
                      </div>
                    </div>

                    {order.deliveryAddress && (
                      <div>
                        <h4 className="font-semibold mb-3 flex items-center gap-2">
                          <MapPin className="h-4 w-4" />
                          Delivery Address
                        </h4>
                        <p className="text-sm text-muted-foreground">
                          {order.deliveryAddress}
                        </p>
                      </div>
                    )}
                  </div>
                </div>

                <div className="flex justify-between mt-6">
                  <div>
                    {order.paymentStatus === 'UNPAID' && (
                      <Button
                        onClick={() => handlePayNow(order)}
                        className="bg-green-600 hover:bg-green-700 text-white"
                      >
                        Pay Now
                      </Button>
                    )}
                  </div>
                  <Button
                    variant="outline"
                    onClick={() => setSelectedOrder(order)}
                  >
                    <Eye className="h-4 w-4 mr-2" />
                    View Details
                  </Button>
                </div>
              </CardContent>
            </Card>
          ))}
        </div>
      )}

      {/* Order Details Modal */}
      {selectedOrder && (
        <div className="fixed inset-0 bg-black bg-opacity-50 flex items-center justify-center p-4 z-50">
          <Card className="w-full max-w-2xl max-h-[90vh] overflow-y-auto">
            <CardHeader>
              <div className="flex justify-between items-start">
                <CardTitle>Order #{selectedOrder.id} Details</CardTitle>
                <Button
                  variant="outline"
                  size="sm"
                  onClick={() => setSelectedOrder(null)}
                >
                  Close
                </Button>
              </div>
            </CardHeader>
            <CardContent>
              <div className="space-y-6">
                {/* Order Items */}
                <div>
                  <h4 className="font-semibold mb-3">Items</h4>
                  <div className="space-y-3">
                    {selectedOrder.orderItems.map((item) => (
                      <div key={item.id} className="flex items-center gap-3 p-3 border rounded-lg">
                        {item.book.coverImage && (
                          <img
                            src={item.book.coverImage}
                            alt={item.book.title}
                            className="w-16 h-20 object-cover rounded"
                          />
                        )}
                        <div className="flex-1">
                          <h5 className="font-medium">{item.book.title}</h5>
                          <p className="text-sm text-muted-foreground">by {item.book.author}</p>
                          <p className="text-sm">Quantity: {item.quantity}</p>
                          {item.originalPrice && item.originalPrice > item.price && (
                            <p className="text-sm text-muted-foreground">
                              Original Price: LKR {item.originalPrice.toFixed(2)}
                            </p>
                          )}
                          <p className="text-sm">Price: LKR {item.price.toFixed(2)}</p>
                          {item.discountPercentage && item.discountPercentage > 0 && (
                            <p className="text-sm text-green-600">
                              Discount: {item.discountPercentage}% off
                            </p>
                          )}
                          <p className="text-sm font-semibold">
                            Subtotal: LKR {(item.quantity * item.price).toFixed(2)}
                          </p>
                        </div>
                      </div>
                    ))}
                  </div>
                </div>

                {/* Order Summary */}
                <div className="border-t pt-4">
                  <h4 className="font-semibold mb-3">Order Summary</h4>
                  <div className="space-y-2 text-sm">
                    {selectedOrder.originalTotalAmount && selectedOrder.originalTotalAmount > selectedOrder.totalAmount && (
                      <div className="flex justify-between">
                        <span>Original Total:</span>
                        <span>LKR {selectedOrder.originalTotalAmount.toFixed(2)}</span>
                      </div>
                    )}
                    {selectedOrder.totalDiscountAmount && selectedOrder.totalDiscountAmount > 0 && (
                      <div className="flex justify-between text-green-600">
                        <span>Discount Applied:</span>
                        <span>-LKR {selectedOrder.totalDiscountAmount.toFixed(2)}</span>
                      </div>
                    )}
                    <div className="flex justify-between">
                      <span>Total:</span>
                      <span className="font-semibold">LKR {selectedOrder.totalAmount.toFixed(2)}</span>
                    </div>
                  </div>
                </div>
              </div>
            </CardContent>
          </Card>
        </div>
      )}
    </div>
  );
};

export default MyOrders;

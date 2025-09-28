import { useState, useEffect } from "react";
import { useNavigate, useSearchParams } from "react-router-dom";
import { Button } from "@/components/ui/button";
import { Input } from "@/components/ui/input";
import { Label } from "@/components/ui/label";
import { Card, CardContent, CardHeader, CardTitle } from "@/components/ui/card";
import { Separator } from "@/components/ui/separator";
import { Badge } from "@/components/ui/badge";
import {
  CreditCard,
  ArrowLeft,
  CheckCircle,
  Clock,
  XCircle,
  Calendar,
  Clock as ClockIcon,
  FileText,
  AlertCircle
} from "lucide-react";
import { useCart } from "@/contexts/CartContext";
import { useAuth } from "@/contexts/AuthContext";
import { apiService } from "@/services/api";
import { toast } from "@/hooks/use-toast";
import { usePromotions } from "@/hooks/usePromotions";

interface PaymentFormData {
  paymentReference: string;
  paymentDate: string;
  paymentTime: string;
}

interface Payment {
  id: number;
  orderId: number;
  customerId: number;
  amount: number;
  paymentReference: string;
  paymentDate: string;
  paymentTime: string;
  status: 'PENDING' | 'APPROVED' | 'REJECTED';
  adminNotes?: string;
  approvedBy?: number;
  approvedByName?: string;
  approvedAt?: string;
  createdAt: string;
  updatedAt: string;
}

const Payment = () => {
  const navigate = useNavigate();
  const [searchParams] = useSearchParams();
  const { getCartTotal, cartItems, clearCart } = useCart();
  const { user } = useAuth();

  const [formData, setFormData] = useState<PaymentFormData>({
    paymentReference: "",
    paymentDate: "",
    paymentTime: ""
  });

  const [loading, setLoading] = useState(false);
  const [orderId, setOrderId] = useState<string | null>(null);
  const [amount, setAmount] = useState<number>(0);
  const [fromOrder, setFromOrder] = useState<boolean>(false);

  // Prepare data for promotion calculation (only for cart-based payments)
  const bookIds = cartItems.map(item => item.bookId);
  const bookPrices = cartItems.reduce((acc, item) => {
    if (item.book?.price) {
      acc[item.bookId] = item.book.price;
    }
    return acc;
  }, {} as Record<string, number>);
  const bookQuantities = cartItems.reduce((acc, item) => {
    acc[item.bookId] = item.quantity;
    return acc;
  }, {} as Record<string, number>);

  // Calculate promotions (only for cart-based payments)
  const { totalDiscount, applicablePromotions, loading: promotionLoading } = usePromotions(
    fromOrder ? [] : bookIds,
    fromOrder ? {} : bookPrices,
    fromOrder ? {} : bookQuantities
  );

  // Enhanced discount calculation with fallback for testing (prioritize book discount over promotions)
  const getDisplayDiscount = () => {
    if (fromOrder) return 0; // No discount for existing orders

    console.log('🔧 Payment discount calculation:', {
      totalDiscount,
      applicablePromotions: applicablePromotions.length,
      cartItems: cartItems.length
    });

    // Calculate book-level discounts first
    let bookDiscountTotal = 0;
    cartItems.forEach(item => {
      if (item.book?.discountPercent && item.book.discountPercent > 0) {
        const itemDiscount = item.book.price * (item.book.discountPercent / 100);
        const totalItemDiscount = itemDiscount * item.quantity;
        bookDiscountTotal += totalItemDiscount;
        console.log(`📚 Book ${item.bookId} has discount: ${item.book.discountPercent}% = ${totalItemDiscount}`);
      } else if (item.book?.discountedPrice && item.book.discountedPrice > 0 && item.book.discountedPrice < item.book.price) {
        const itemDiscount = item.book.price - item.book.discountedPrice;
        const totalItemDiscount = itemDiscount * item.quantity;
        bookDiscountTotal += totalItemDiscount;
        console.log(`📚 Book ${item.bookId} has discounted price: ${item.book.discountedPrice} = ${totalItemDiscount}`);
      }
    });

    // Use book discount if available
    if (bookDiscountTotal > 0) {
      console.log(`🔧 Using book discount total = ${bookDiscountTotal}`);
      return bookDiscountTotal;
    }

    // Use the totalDiscount from usePromotions hook
    if (totalDiscount > 0) {
      console.log(`🔧 Using totalDiscount from hook = ${totalDiscount}`);
      return totalDiscount;
    }

    // FALLBACK: If no promotions are found but we have cart items, no discount applied
    if (applicablePromotions.length === 0 && cartItems.length > 0) {
      console.log('🔧 FALLBACK: No promotions found, no discount applied');
      return 0;
    }

    console.log('🔧 No discount calculated');
    return 0;
  };

  const displayDiscount = getDisplayDiscount();

  useEffect(() => {
    // Get order details from URL params or cart
    const urlOrderId = searchParams.get('orderId');
    const urlAmount = searchParams.get('amount');
    const urlFromOrder = searchParams.get('fromOrder');

    if (urlOrderId && urlAmount) {
      setOrderId(urlOrderId);
      setAmount(parseFloat(urlAmount));
      setFromOrder(urlFromOrder === 'true');
    } else {
      // If no order ID, calculate from cart
      setAmount(getCartTotal());
      // Generate a temporary order ID for cart-based payments
      setOrderId(`CART-${Date.now()}`);
      setFromOrder(false);
    }

    // Set current date and time as defaults
    const now = new Date();
    setFormData(prev => ({
      ...prev,
      paymentDate: now.toISOString().split('T')[0],
      paymentTime: now.toTimeString().slice(0, 5)
    }));
  }, [searchParams, getCartTotal]);

  const handleInputChange = (e: React.ChangeEvent<HTMLInputElement>) => {
    const { name, value } = e.target;
    setFormData(prev => ({
      ...prev,
      [name]: value
    }));
  };

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault();

    if (!formData.paymentReference.trim()) {
      toast({
        title: "Payment Reference Required",
        description: "Please enter your payment reference number",
        variant: "destructive"
      });
      return;
    }

    if (!formData.paymentDate) {
      toast({
        title: "Payment Date Required",
        description: "Please select the payment date",
        variant: "destructive"
      });
      return;
    }

    if (!formData.paymentTime) {
      toast({
        title: "Payment Time Required",
        description: "Please select the payment time",
        variant: "destructive"
      });
      return;
    }

    // Validate that payment date is not in the future
    const paymentDateTime = new Date(formData.paymentDate + 'T' + formData.paymentTime);
    const currentDateTime = new Date();

    if (paymentDateTime > currentDateTime) {
      toast({
        title: "Invalid Payment Date",
        description: "Payment date cannot be in the future. Please select a valid date and time.",
        variant: "destructive"
      });
      return;
    }

    if (!user?.id) {
      toast({
        title: "Authentication Required",
        description: "Please log in to submit payment references.",
        variant: "destructive"
      });
      navigate("/auth");
      return;
    }

    setLoading(true);

    try {
      const paymentData = {
        orderId: orderId ? parseInt(orderId.replace('CART-', '')) : Date.now(),
        customerId: user.id, // This will be mapped to actual customer ID by backend
        amount: amount,
        paymentReference: formData.paymentReference,
        paymentDate: new Date(formData.paymentDate + 'T' + formData.paymentTime),
        paymentTime: formData.paymentTime,
        status: 'PENDING'
      };

      const savedPayment = await apiService.createPayment(paymentData);

      toast({
        title: "Payment Reference Submitted!",
        description: `Reference ${formData.paymentReference} has been submitted for admin approval`,
      });

      // Clear cart if this was a cart-based payment (not a real order)
      if (orderId?.startsWith('CART-')) {
        clearCart();
      } else {
        // For real orders, clear the cart since the order was already created
        clearCart();
      }

      // Navigate based on where the user came from
      if (fromOrder) {
        navigate("/orders");
      } else {
        navigate("/payments/history");
      }
    } catch (error: any) {
      let errorMessage = "Failed to submit payment reference. Please try again.";

      // Handle duplicate payment reference error specifically
      if (error?.response?.data?.code === "DUPLICATE_REFERENCE" ||
          error?.response?.data?.error?.includes("already exists")) {
        errorMessage = "Payment reference number already exists. Please use a different reference number.";
      } else if (error?.response?.data?.error) {
        errorMessage = error.response.data.error;
      }

      toast({
        title: "Submission Failed",
        description: errorMessage,
        variant: "destructive"
      });
    } finally {
      setLoading(false);
    }
  };

  const getStatusIcon = (status: string) => {
    switch (status) {
      case 'APPROVED':
        return <CheckCircle className="h-4 w-4 text-green-600" />;
      case 'REJECTED':
        return <XCircle className="h-4 w-4 text-red-600" />;
      default:
        return <Clock className="h-4 w-4 text-yellow-600" />;
    }
  };

  const getStatusBadge = (status: string) => {
    const variants = {
      'PENDING': 'default',
      'APPROVED': 'default',
      'REJECTED': 'destructive'
    } as const;

    return (
      <Badge variant={variants[status as keyof typeof variants] || 'default'}>
        {status}
      </Badge>
    );
  };

  return (
    <div className="min-h-screen bg-background">
      <div className="container mx-auto px-6 py-8">
        <div className="flex items-center gap-4 mb-8">
          <Button
            variant="outline"
            size="sm"
            onClick={() => fromOrder ? navigate("/orders") : navigate("/cart")}
            className="gap-2"
          >
            <ArrowLeft className="h-4 w-4" />
            {fromOrder ? "Back to Orders" : "Back to Cart"}
          </Button>
          <div>
            <h1 className="text-3xl font-bold flex items-center gap-2">
              <CreditCard className="h-8 w-8 text-primary" />
              Payment Submission
            </h1>
            <p className="text-muted-foreground mt-1">
              {fromOrder
                ? `Submit your payment reference for Order #${orderId}`
                : "Submit your payment reference for order verification"
              }
            </p>
          </div>
        </div>

        <div className="grid grid-cols-1 lg:grid-cols-3 gap-8">
          {/* Payment Form */}
          <div className="lg:col-span-2">
            <Card>
              <CardHeader>
                <CardTitle className="flex items-center gap-2">
                  <FileText className="h-5 w-5 text-primary" />
                  Payment Reference Form
                </CardTitle>
              </CardHeader>
              <CardContent>
                <form onSubmit={handleSubmit} className="space-y-6">
                  <div className="space-y-2">
                    <Label htmlFor="paymentReference">
                      Payment Reference Number <span className="text-red-500">*</span>
                    </Label>
                    <Input
                      id="paymentReference"
                      name="paymentReference"
                      type="text"
                      value={formData.paymentReference}
                      onChange={handleInputChange}
                      placeholder="Enter your payment reference number"
                      required
                    />
                  </div>

                  <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
                    <div className="space-y-2">
                      <Label htmlFor="paymentDate">
                        Payment Date <span className="text-red-500">*</span>
                      </Label>
                      <Input
                        id="paymentDate"
                        name="paymentDate"
                        type="date"
                        value={formData.paymentDate}
                        onChange={handleInputChange}
                        max={new Date().toISOString().split('T')[0]}
                        required
                      />
                    </div>

                    <div className="space-y-2">
                      <Label htmlFor="paymentTime">
                        Payment Time <span className="text-red-500">*</span>
                      </Label>
                      <Input
                        id="paymentTime"
                        name="paymentTime"
                        type="time"
                        value={formData.paymentTime}
                        onChange={handleInputChange}
                        required
                      />
                    </div>
                  </div>

                  <Button
                    type="submit"
                    className="w-full"
                    size="lg"
                    disabled={loading}
                  >
                    {loading ? (
                      <>
                        <div className="animate-spin rounded-full h-4 w-4 border-b-2 border-white mr-2"></div>
                        Submitting...
                      </>
                    ) : (
                      <>
                        <CreditCard className="h-4 w-4 mr-2" />
                        Submit Payment Reference
                      </>
                    )}
                  </Button>
                </form>
              </CardContent>
            </Card>

            {/* Payment Methods Info */}
            <Card className="mt-6">
              <CardHeader>
                <CardTitle className="flex items-center gap-2">
                  <AlertCircle className="h-5 w-5 text-primary" />
                  Payment Methods
                </CardTitle>
              </CardHeader>
              <CardContent>
                <div className="grid grid-cols-1 gap-4">
                  <div>
                    <h4 className="font-semibold mb-2">💳 Bank Transfer</h4>
                    <div className="text-sm text-muted-foreground space-y-1">
                      <p><strong>Account Name:</strong> Librora Bookstore</p>
                      <p><strong>Account Number:</strong> 253050624118</p>
                      <p><strong>Bank Name:</strong> Sampath Bank PLC</p>
                      <p><strong>Branch Name:</strong> Colombo Super Branch</p>
                      <p><strong>Reference:</strong> ORDER-{orderId}</p>
                    </div>
                  </div>
                </div>
              </CardContent>
            </Card>
          </div>

          {/* Order Summary */}
          <div className="lg:col-span-1">
            <Card className="sticky top-4">
              <CardHeader>
                <CardTitle>Order Summary</CardTitle>
              </CardHeader>
              <CardContent className="space-y-4">
                <div className="space-y-2">
                  <div className="flex justify-between text-sm">
                    <span>Order ID</span>
                    <span className="font-mono">#{orderId}</span>
                  </div>
                  <div className="flex justify-between text-sm">
                    <span>Items ({cartItems.length})</span>
                    <span>LKR {amount.toFixed(2)}</span>
                  </div>
                  {/* Show discount information for cart-based payments */}
                  {!fromOrder && displayDiscount > 0 && (
                    <div className="flex justify-between text-sm text-green-600">
                      <span>Discount Applied</span>
                      <span>-LKR {displayDiscount.toFixed(2)}</span>
                    </div>
                  )}
                </div>

                <Separator />

                <div className="flex justify-between font-semibold text-lg">
                  <span>Total Amount</span>
                  <span>LKR {(!fromOrder && displayDiscount > 0 ? amount - displayDiscount : amount).toFixed(2)}</span>
                </div>

                {/* Promotion Summary for cart-based payments */}
                {!fromOrder && (applicablePromotions.length > 0 || displayDiscount > 0) && (
                  <div className="bg-green-50 p-4 rounded-lg">
                    <h4 className="font-semibold text-green-900 mb-2">
                      Promotions Applied
                    </h4>
                    {applicablePromotions.length > 0 ? (
                      <div className="space-y-1">
                        {applicablePromotions.map((promotion, index) => (
                          <div key={index} className="text-sm text-green-800">
                            <span className="font-medium">{promotion.title}</span>
                            <span className="ml-2">-{promotion.discountPercent}%</span>
                          </div>
                        ))}
                      </div>
                    ) : (
                      <div className="space-y-1">
                        {cartItems.some(item => item.book?.discountPercent && item.book.discountPercent > 0) ? (
                          cartItems
                            .filter(item => item.book?.discountPercent && item.book.discountPercent > 0)
                            .map((item, index) => (
                              <div key={index} className="text-sm text-green-800">
                                <span className="font-medium">{item.book?.title}</span>
                                <span className="ml-2">-{item.book?.discountPercent}%</span>
                              </div>
                            ))
                        ) : (
                          <div className="text-sm text-green-800">
                            <span className="font-medium">Discount Applied</span>
                            <span className="ml-2">-{((displayDiscount / getCartTotal()) * 100).toFixed(0)}%</span>
                          </div>
                        )}
                      </div>
                    )}
                    {displayDiscount > 0 && (
                      <div className="mt-2 text-sm font-medium text-green-900">
                        Total Savings: LKR {displayDiscount.toFixed(2)}
                      </div>
                    )}
                  </div>
                )}

                <div className="bg-blue-50 p-4 rounded-lg">
                  <h4 className="font-semibold text-blue-900 mb-2">📝 Important Notes</h4>
                  <ul className="text-sm text-blue-800 space-y-1">
                    <li>• Ensure your payment reference is accurate</li>
                    <li>• Payment will be verified within 24 hours</li>
                    <li>• Contact support if you have any questions</li>
                  </ul>
                </div>
              </CardContent>
            </Card>
          </div>
        </div>
      </div>
    </div>
  );
};

export default Payment;

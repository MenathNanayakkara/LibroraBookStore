import { useState, useEffect } from "react";
import { Button } from "@/components/ui/button";
import { Card, CardContent, CardHeader, CardTitle } from "@/components/ui/card";
import { Badge } from "@/components/ui/badge";
import { Separator } from "@/components/ui/separator";
import {
  ShoppingCart,
  Plus,
  Minus,
  Trash2,
  ArrowLeft,
  CreditCard,
  ShoppingBag,
  Loader2,
  Tag
} from "lucide-react";
import { useCart } from "@/contexts/CartContext";
import { useAuth } from "@/contexts/AuthContext";
import { useNavigate } from "react-router-dom";
import { toast } from "@/hooks/use-toast";
import { apiService } from "@/services/api";
import { usePromotions } from "@/hooks/usePromotions";

const Cart = () => {
  const {
    cartItems,
    updateQuantity,
    removeFromCart,
    clearCart,
    getCartTotal,
    getCartItemCount
  } = useCart();
  const { user } = useAuth();
  const navigate = useNavigate();
  const [isCreatingOrder, setIsCreatingOrder] = useState(false);

  // Prepare data for promotion calculation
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

  // Calculate promotions
  const { totalDiscount, applicablePromotions, loading: promotionLoading, getBestPromotionForBook } = usePromotions(bookIds, bookPrices, bookQuantities);

  // Calculate discounted price for individual items (prioritize book discount over promotions)
  const getDiscountedPrice = (bookId: string, originalPrice: number) => {
    // First check if the book has its own discount
    const cartItem = cartItems.find(item => item.bookId === bookId);
    if (cartItem?.book?.discountPercent && cartItem.book.discountPercent > 0) {
      console.log(`📚 Book ${bookId} has its own discount: ${cartItem.book.discountPercent}%`);
      return originalPrice * (1 - cartItem.book.discountPercent / 100);
    }

    // If book has discountedPrice, use that
    if (cartItem?.book?.discountedPrice && cartItem.book.discountedPrice > 0) {
      console.log(`📚 Book ${bookId} has discounted price: ${cartItem.book.discountedPrice}`);
      return cartItem.book.discountedPrice;
    }

    // Fallback to promotion discount
    const promotion = getBestPromotionForBook(bookId);
    if (promotion && promotion.discountPercent > 0) {
      console.log(`🎯 Book ${bookId} using promotion discount: ${promotion.discountPercent}%`);
      return originalPrice * (1 - promotion.discountPercent / 100);
    }

    return originalPrice;
  };

  // Calculate total discount manually as fallback (prioritize book discount over promotions)
  const calculateManualDiscount = () => {
    let manualTotalDiscount = 0;
    console.log('🔍 Calculating manual discount for cart items:', cartItems.length);
    console.log('🔍 Available promotions:', applicablePromotions);

    cartItems.forEach(item => {
      let itemDiscount = 0;
      let discountSource = '';

      // First check if the book has its own discount
      if (item.book?.discountPercent && item.book.discountPercent > 0) {
        itemDiscount = item.book.price * (item.book.discountPercent / 100);
        discountSource = `book discount (${item.book.discountPercent}%)`;
        console.log(`📚 Book ${item.bookId} has its own discount: ${item.book.discountPercent}%`);
      }
      // If book has discountedPrice, calculate the difference
      else if (item.book?.discountedPrice && item.book.discountedPrice > 0 && item.book.discountedPrice < item.book.price) {
        itemDiscount = item.book.price - item.book.discountedPrice;
        discountSource = `book discounted price (${item.book.discountedPrice})`;
        console.log(`📚 Book ${item.bookId} has discounted price: ${item.book.discountedPrice}`);
      }
      // Fallback to promotion discount
      else {
        const promotion = getBestPromotionForBook(item.bookId);
        if (promotion && promotion.discountPercent > 0 && item.book?.price) {
          itemDiscount = item.book.price * (promotion.discountPercent / 100);
          discountSource = `promotion (${promotion.discountPercent}%)`;
          console.log(`🎯 Book ${item.bookId} using promotion discount: ${promotion.discountPercent}%`);
        }
      }

      if (itemDiscount > 0) {
        const totalItemDiscount = itemDiscount * item.quantity;
        manualTotalDiscount += totalItemDiscount;
        console.log(`✅ Manual discount for book ${item.bookId}: ${item.book?.price} x ${discountSource} x ${item.quantity} = ${totalItemDiscount}`);
      } else {
        console.log(`❌ No discount for book ${item.bookId}:`, {
          hasBookDiscount: !!(item.book?.discountPercent && item.book.discountPercent > 0),
          bookDiscountPercent: item.book?.discountPercent,
          hasDiscountedPrice: !!(item.book?.discountedPrice && item.book.discountedPrice > 0),
          discountedPrice: item.book?.discountedPrice,
          hasPrice: !!item.book?.price,
          price: item.book?.price,
          availablePromotions: applicablePromotions.length
        });
      }
    });

    // If no manual discount but we have active promotions, try to use the highest discount
    if (manualTotalDiscount === 0 && applicablePromotions.length > 0) {
      console.log('🔧 No manual discount calculated but active promotions exist, trying highest discount...');
      const highestPromotion = applicablePromotions.reduce((max, promo) =>
        promo.discountPercent > max.discountPercent ? promo : max
      );

      if (highestPromotion && highestPromotion.discountPercent > 0) {
        const cartTotal = getCartTotal();
        manualTotalDiscount = cartTotal * (highestPromotion.discountPercent / 100);
        console.log(`🔧 Applied highest promotion discount: ${highestPromotion.discountPercent}% = ${manualTotalDiscount}`);
      }
    }

    console.log(`🎯 Total manual discount calculated: ${manualTotalDiscount}`);
    return manualTotalDiscount;
  };

  const manualDiscount = calculateManualDiscount();

  // Enhanced discount calculation with fallback for testing
  const getDisplayDiscount = () => {
    console.log('🔧 Enhanced discount calculation...');
    console.log('🔧 Debug info:', {
      totalDiscount,
      manualDiscount,
      applicablePromotions: applicablePromotions.length,
      cartItems: cartItems.length
    });

    // Use the totalDiscount from usePromotions hook (which now includes direct calculation)
    if (totalDiscount > 0) {
      console.log(`🔧 Using totalDiscount from hook = ${totalDiscount}`);
      return totalDiscount;
    }

    // Use manual discount if available
    if (manualDiscount > 0) {
      console.log(`🔧 Using manual discount = ${manualDiscount}`);
      return manualDiscount;
    }

    // If we have active promotions but no discount calculated, try direct calculation
    if (applicablePromotions.length > 0 && cartItems.length > 0) {
      console.log('🔧 Have active promotions but no discount calculated, trying direct calculation...');

      // Find the highest discount promotion
      const highestPromotion = applicablePromotions.reduce((max, promo) =>
        promo.discountPercent > max.discountPercent ? promo : max
      );

      if (highestPromotion && highestPromotion.discountPercent > 0) {
        const cartTotal = getCartTotal();
        const directDiscount = cartTotal * (highestPromotion.discountPercent / 100);
        console.log(`🔧 Direct calculation: ${cartTotal} x ${highestPromotion.discountPercent}% = ${directDiscount}`);
        return directDiscount;
      }
    }

    // FALLBACK: If no promotions are found but we have cart items, check for book discounts first
    if (applicablePromotions.length === 0 && cartItems.length > 0) {
      // Check if any books have their own discounts
      const hasBookDiscounts = cartItems.some(item =>
        (item.book?.discountPercent && item.book.discountPercent > 0) ||
        (item.book?.discountedPrice && item.book.discountedPrice > 0 && item.book.discountedPrice < item.book.price)
      );

      if (hasBookDiscounts) {
        console.log('🔧 FALLBACK: Books have their own discounts, using manual calculation');
        return manualDiscount;
      } else {
        console.log('🔧 FALLBACK: No book discounts or promotions found, no discount applied');
        return 0;
      }
    }

    console.log('🔧 No discount calculated');
    return 0;
  };

  const displayDiscount = getDisplayDiscount();

  console.log('💰 Final discount calculation:', {
    manualDiscount,
    totalDiscount,
    displayDiscount,
    applicablePromotions: applicablePromotions.length,
    cartTotal: getCartTotal(),
    finalTotal: getCartTotal() - displayDiscount
  });

  // Debug logging (only in development)
  if (process.env.NODE_ENV === 'development') {
    console.log('Cart promotion data:', {
      totalDiscount,
      manualDiscount,
      displayDiscount,
      applicablePromotions,
      promotionLoading,
      bookIds,
      bookPrices,
      bookQuantities,
      cartItems: cartItems.map(item => ({
        bookId: item.bookId,
        price: item.book?.price,
        quantity: item.quantity,
        promotion: getBestPromotionForBook(item.bookId)
      }))
    });
  }

  const handleQuantityChange = (bookId: string, newQuantity: number) => {
    try {
      if (newQuantity < 1) {
        removeFromCart(bookId);
        toast({
          title: "Item Removed",
          description: "Item has been removed from your cart",
        });
      } else {
        updateQuantity(bookId, newQuantity);
      }
    } catch (error) {
      console.error('Error updating quantity:', error);
      toast({
        title: "Error",
        description: "Failed to update item quantity. Please try again.",
        variant: "destructive",
      });
    }
  };

  const handleRemoveItem = (bookId: string, bookTitle?: string) => {
    try {
      removeFromCart(bookId);
      toast({
        title: "Item Removed",
        description: `${bookTitle || 'Item'} has been removed from your cart`,
      });
    } catch (error) {
      console.error('Error removing item:', error);
      toast({
        title: "Error",
        description: "Failed to remove item from cart. Please try again.",
        variant: "destructive",
      });
    }
  };

  const handleClearCart = () => {
    try {
      clearCart();
      toast({
        title: "Cart Cleared",
        description: "All items have been removed from your cart",
      });
    } catch (error) {
      console.error('Error clearing cart:', error);
      toast({
        title: "Error",
        description: "Failed to clear cart. Please try again.",
        variant: "destructive",
      });
    }
  };

  const handleCheckout = async () => {
    if (cartItems.length === 0) {
      toast({
        title: "Cart is Empty",
        description: "Please add some items to your cart before checking out",
        variant: "destructive",
      });
      return;
    }

    if (!user?.id) {
      toast({
        title: "Authentication Required",
        description: "Please log in to proceed with checkout",
        variant: "destructive",
      });
      navigate("/auth");
      return;
    }

    setIsCreatingOrder(true);

    try {
      // Create order in the background
      const cartData = {
        customerId: user.id,
        items: cartItems.map(item => ({
          bookId: item.bookId,
          quantity: item.quantity
        }))
      };

      const createdOrder = await apiService.createOrderFromCart(cartData);

      toast({
        title: "Order Created!",
        description: `Order #${createdOrder.id} has been created successfully`,
      });

      // Clear the cart after successful order creation
      clearCart();

      // Use the confirmed order total returned by the backend
      const finalAmount = createdOrder.totalAmount;

      // Navigate to payment page with the created order details
      navigate(`/payment?orderId=${createdOrder.id}&amount=${finalAmount}`);
    } catch (error) {
      toast({
        title: "Order Creation Failed",
        description: "Failed to create order. Please try again.",
        variant: "destructive",
      });
    } finally {
      setIsCreatingOrder(false);
    }
  };

  if (cartItems.length === 0) {
    return (
      <div className="min-h-screen bg-background">
        <div className="container mx-auto px-6 py-8">
          <div className="flex items-center gap-4 mb-8">
            <Button
              variant="outline"
              size="sm"
              onClick={() => navigate("/")}
              className="gap-2"
            >
              <ArrowLeft className="h-4 w-4" />
              Back to Books
            </Button>
            <h1 className="text-3xl font-bold">Shopping Cart</h1>
          </div>

          <Card className="max-w-2xl mx-auto">
            <CardContent className="flex flex-col items-center justify-center py-16">
              <ShoppingCart className="h-16 w-16 text-muted-foreground mb-4" />
              <h2 className="text-2xl font-semibold mb-2">Your cart is empty</h2>
              <p className="text-muted-foreground mb-6 text-center">
                Looks like you haven't added any items to your cart yet.
              </p>
              <Button onClick={() => navigate("/")} className="gap-2">
                <ShoppingBag className="h-4 w-4" />
                Continue Shopping
              </Button>
            </CardContent>
          </Card>
        </div>
      </div>
    );
  }

  return (
    <div className="min-h-screen bg-background">
      <div className="container mx-auto px-6 py-8">
        <div className="flex items-center justify-between mb-8">
          <div className="flex items-center gap-4">
            <Button
              variant="outline"
              size="sm"
              onClick={() => navigate("/")}
              className="gap-2"
            >
              <ArrowLeft className="h-4 w-4" />
              Back to Books
            </Button>
            <h1 className="text-3xl font-bold">Shopping Cart</h1>
            <Badge variant="secondary" className="text-sm">
              {getCartItemCount()} {getCartItemCount() === 1 ? 'item' : 'items'}
            </Badge>
          </div>

          {cartItems.length > 0 && (
            <Button
              variant="outline"
              size="sm"
              onClick={handleClearCart}
              className="gap-2 text-destructive hover:text-destructive"
            >
              <Trash2 className="h-4 w-4" />
              Clear Cart
            </Button>
          )}
        </div>

        <div className="grid grid-cols-1 lg:grid-cols-3 gap-8">
          {/* Cart Items */}
          <div className="lg:col-span-2 space-y-4">
            {cartItems.map((item) => (
              <Card key={item.bookId} className="overflow-hidden">
                <CardContent className="p-6">
                  <div className="flex gap-4">
                    {/* Book Image Placeholder */}
                    <div className="w-20 h-28 bg-muted rounded-lg flex items-center justify-center flex-shrink-0">
                      <ShoppingCart className="h-8 w-8 text-muted-foreground" />
                    </div>

                    {/* Book Details */}
                    <div className="flex-1 min-w-0">
                      <div className="flex justify-between items-start mb-2">
                        <div>
                          <h3 className="font-semibold text-lg leading-tight">
                            {item.book?.title || `Book ${item.bookId}`}
                          </h3>
                          <p className="text-sm text-muted-foreground">
                            by {item.book?.author || "Unknown Author"}
                          </p>
                          {getBestPromotionForBook(item.bookId) && (
                            <Badge variant="secondary" className="text-xs mt-1">
                              <Tag className="h-3 w-3 mr-1" />
                              {getBestPromotionForBook(item.bookId)?.discountPercent}% OFF
                            </Badge>
                          )}
                        </div>
                        <Button
                          variant="ghost"
                          size="sm"
                          onClick={() => handleRemoveItem(item.bookId, item.book?.title)}
                          className="text-destructive hover:text-destructive"
                        >
                          <Trash2 className="h-4 w-4" />
                        </Button>
                      </div>

                      <div className="flex items-center justify-between">
                        <div className="flex items-center gap-2">
                          {getBestPromotionForBook(item.bookId) ? (
                            <div className="flex flex-col">
                              <div className="flex items-center gap-2">
                                <span className="text-lg font-semibold text-green-600">
                                  LKR {getDiscountedPrice(item.bookId, item.book?.price || 0).toFixed(2)}
                                </span>
                                <span className="text-sm text-muted-foreground">each</span>
                              </div>
                              <span className="text-sm text-muted-foreground line-through">
                                LKR {item.book?.price?.toFixed(2) || "0.00"}
                              </span>
                            </div>
                          ) : (
                            <div className="flex items-center gap-2">
                              <span className="text-lg font-semibold text-primary">
                                LKR {item.book?.price?.toFixed(2) || "0.00"}
                              </span>
                              <span className="text-sm text-muted-foreground">each</span>
                            </div>
                          )}
                        </div>

                        {/* Quantity Controls */}
                        <div className="flex items-center gap-2">
                          <Button
                            variant="outline"
                            size="sm"
                            onClick={() => handleQuantityChange(item.bookId, item.quantity - 1)}
                            disabled={item.quantity <= 1}
                          >
                            <Minus className="h-4 w-4" />
                          </Button>
                          <span className="w-8 text-center font-medium">
                            {item.quantity}
                          </span>
                          <Button
                            variant="outline"
                            size="sm"
                            onClick={() => handleQuantityChange(item.bookId, item.quantity + 1)}
                            disabled={item.book && item.quantity >= item.book.stock}
                          >
                            <Plus className="h-4 w-4" />
                          </Button>
                        </div>
                      </div>

                      <div className="mt-2 flex justify-between items-center">
                        <div className="text-sm text-muted-foreground">
                          {item.book && item.quantity >= item.book.stock && (
                            <span className="text-orange-600">
                              Max stock available: {item.book.stock}
                            </span>
                          )}
                        </div>
                        <div className="text-right">
                          <div className="text-sm font-medium">
                            Subtotal: LKR {(getDiscountedPrice(item.bookId, item.book?.price || 0) * item.quantity).toFixed(2)}
                          </div>
                          {getBestPromotionForBook(item.bookId) && (
                            <div className="text-xs text-green-600">
                              You save: LKR {((item.book?.price || 0) - getDiscountedPrice(item.bookId, item.book?.price || 0)).toFixed(2)} per item
                            </div>
                          )}
                        </div>
                      </div>
                    </div>
                  </div>
                </CardContent>
              </Card>
            ))}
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
                    <span>Items ({getCartItemCount()})</span>
                    <span>LKR {getCartTotal().toFixed(2)}</span>
                  </div>
                  {/* Only show discount if there's an actual discount from promotions */}
                  {displayDiscount > 0 && (
                    <div className="flex justify-between text-sm">
                      <span>Discount Applied</span>
                      <span>-LKR {displayDiscount.toFixed(2)}</span>
                    </div>
                  )}
                </div>

                <Separator />

                <div className="flex justify-between font-semibold text-lg">
                  <span>Total</span>
                  <span>LKR {(getCartTotal() - displayDiscount).toFixed(2)}</span>
                </div>

                {/* Promotion Summary */}
                {promotionLoading ? (
                  <div className="bg-gray-50 p-4 rounded-lg">
                    <div className="flex items-center gap-2">
                      <Loader2 className="h-4 w-4 animate-spin" />
                      <span className="text-sm text-gray-600">Loading promotions...</span>
                    </div>
                  </div>
                ) : (applicablePromotions.length > 0 || displayDiscount > 0) ? (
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
                ) : (
                  <div className="bg-blue-50 p-4 rounded-lg">
                    <h4 className="font-semibold text-blue-900 mb-2">
                      Promotion Status
                    </h4>
                    <div className="text-sm text-blue-800">
                      <span>No active promotions found for your items</span>
                    </div>
                    <div className="mt-2 text-sm font-medium text-blue-900">
                      Current Discount: LKR {displayDiscount.toFixed(2)}
                    </div>
                  </div>
                )}

                <Button
                  className="w-full gap-2"
                  size="lg"
                  onClick={handleCheckout}
                  disabled={cartItems.length === 0 || isCreatingOrder}
                >
                  {isCreatingOrder ? (
                    <>
                      <Loader2 className="h-4 w-4 animate-spin" />
                      Creating Order...
                    </>
                  ) : (
                    <>
                      <CreditCard className="h-4 w-4" />
                      Proceed to Payment
                    </>
                  )}
                </Button>

                <p className="text-xs text-muted-foreground text-center">
                  By proceeding to checkout, you agree to our terms and conditions.
                </p>
              </CardContent>
            </Card>
          </div>
        </div>
      </div>
    </div>
  );
};

export default Cart;

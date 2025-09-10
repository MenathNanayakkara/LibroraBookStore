export interface OrderItem {
  id: number;
  book: {
    id: number;
    title: string;
    author: string;
    price: number;
    discountedPrice?: number;
    discountPercent?: number;
    imageUrl?: string;
  };
  quantity: number;
  price: number;
  originalPrice?: number;
  discountAmount?: number;
  discountPercentage?: number;
  appliedPromotionId?: number;
  subtotal: number;
}

export interface Order {
  id: number;
  customerId: number;
  customerName: string;
  totalAmount: number;
  originalTotalAmount?: number;
  totalDiscountAmount?: number;
  appliedPromotionIds?: string;
  status: OrderStatus;
  paymentStatus: PaymentStatus;
  orderDate: string;
  deliveryAddress: string;
  orderItems: OrderItem[];
}

export enum OrderStatus {
  PLACED = 'PLACED',
  PROCESSING = 'PROCESSING',
  READY = 'READY',
  DELIVERED = 'DELIVERED',
  CANCELLED = 'CANCELLED'
}

export enum PaymentStatus {
  UNPAID = 'UNPAID',
  PENDING = 'PENDING',
  PAID = 'PAID',
  REFUNDED = 'REFUNDED'
}

export const OrderStatusLabels = {
  [OrderStatus.PLACED]: 'Placed',
  [OrderStatus.PROCESSING]: 'Processing',
  [OrderStatus.READY]: 'Ready for Pickup',
  [OrderStatus.DELIVERED]: 'Delivered',
  [OrderStatus.CANCELLED]: 'Cancelled'
};

export const PaymentStatusLabels = {
  [PaymentStatus.UNPAID]: 'Unpaid',
  [PaymentStatus.PENDING]: 'Pending',
  [PaymentStatus.PAID]: 'Paid',
  [PaymentStatus.REFUNDED]: 'Refunded'
};

export const OrderStatusColors = {
  [OrderStatus.PLACED]: 'bg-blue-100 text-blue-800',
  [OrderStatus.PROCESSING]: 'bg-yellow-100 text-yellow-800',
  [OrderStatus.READY]: 'bg-green-100 text-green-800',
  [OrderStatus.DELIVERED]: 'bg-green-100 text-green-800',
  [OrderStatus.CANCELLED]: 'bg-red-100 text-red-800'
};

export const PaymentStatusColors = {
  [PaymentStatus.UNPAID]: 'bg-red-100 text-red-800',
  [PaymentStatus.PENDING]: 'bg-yellow-100 text-yellow-800',
  [PaymentStatus.PAID]: 'bg-green-100 text-green-800',
  [PaymentStatus.REFUNDED]: 'bg-gray-100 text-gray-800'
};

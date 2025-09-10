export interface Book {
  id: number;
  title: string;
  author: string;
  isbn: string;
  price: number;
  discountedPrice?: number;
  discountPercent?: number;
  stock: number;
  category: string;
  description?: string;
  coverImage?: string;
  publisher?: string;
  publishedDate?: string;
}

export interface Order {
  id: string;
  customerId: string;
  customerName: string;
  items: OrderItem[];
  total: number;
  status: 'placed' | 'processing' | 'ready' | 'delivered' | 'cancelled';
  paymentStatus: 'pending' | 'paid' | 'refunded';
  orderDate: string;
  deliveryAddress: string;
}

export interface OrderItem {
  bookId: string;
  bookTitle: string;
  quantity: number;
  price: number;
}

export interface User {
  id: number;
  username: string;
  email: string;
  password?: string;
  userType: 'customer' | 'admin' | 'super_admin' | 'manager' | 'inventory_staff' | 'sales_staff' | 'support_staff' | 'marketing_staff';
  isActive: boolean;
  lastLogin?: string;
  createdAt?: string;
  updatedAt?: string;
  customerName?: string; // Customer's full name if user is a customer
}

export interface SupportTicket {
  id: string;
  customerId: string;
  customerName: string;
  subject: string;
  message: string;
  status: 'open' | 'in-progress' | 'resolved' | 'closed';
  priority: 'low' | 'medium' | 'high';
  createdAt: string;
  updatedAt: string;
  adminReply?: string;
}

export interface Review {
  id: string;
  bookId: string;
  customerId: string;
  customerName: string;
  rating: number;
  comment: string;
  createdAt: string;
}

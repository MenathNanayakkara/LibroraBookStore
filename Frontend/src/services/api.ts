// API service for connecting to Spring Boot backend
import type { Book, SupportTicket, User } from '@/types/common';
import type { Order } from '@/types/order';
import type { Promotion } from '@/types/promotion';
import type { Payment } from '@/types/payment';

type SupportTicketResponse = Omit<SupportTicket, 'id' | 'customerId' | 'status'> & {
  id: number;
  customerId: number;
  status: 'open' | 'in_progress' | 'resolved' | 'closed';
};

const API_BASE_URL = 'http://localhost:8080/api';

class ApiService {
  private async request<T>(endpoint: string, options: RequestInit = {}): Promise<T> {
    const url = `${API_BASE_URL}${endpoint}`;
    const config: RequestInit = {
      headers: {
        'Content-Type': 'application/json',
        ...options.headers,
      },
      ...options,
    };

    console.log('Making API request:', url, config);

    try {
      const response = await fetch(url, config);
      console.log('API response status:', response.status);

      if (!response.ok) {
        const errorText = await response.text();
        console.error('API error response:', errorText);
        throw new Error(`HTTP error! status: ${response.status}, message: ${errorText}`);
      }

      // Handle responses with no content (like 204 No Content)
      if (response.status === 204 || response.headers.get('content-length') === '0') {
        return null as T;
      }

      // Check if response has content to parse
      const contentType = response.headers.get('content-type');
      if (contentType && contentType.includes('application/json')) {
        return await response.json();
      }

      // For other content types, return the response text
      return await response.text() as T;
    } catch (error) {
      console.error('API request failed:', error);
      throw error;
    }
  }

  // Books API
  async getBooks() {
    return this.request<Book[]>('/books');
  }

  async getAllBooks() {
    return this.request<Book[]>('/books');
  }

  // Users API
  async getUsers() {
    return this.request<User[]>('/users');
  }

  async getUser(id: number) {
    return this.request(`/users/${id}`);
  }

  async createUser(user: any) {
    return this.request<User>('/users', {
      method: 'POST',
      body: JSON.stringify(user),
    });
  }

  async updateUser(id: number, user: any) {
    return this.request<User>(`/users/${id}`, {
      method: 'PUT',
      body: JSON.stringify(user),
    });
  }

  async deleteUser(id: number) {
    return this.request<null>(`/users/${id}`, {
      method: 'DELETE',
    });
  }

  async getUsersByType(userType: string) {
    return this.request(`/users/type/${userType}`);
  }

  async getBooksPaginated(page = 0, size = 12, keyword = '', category?: string, minPrice?: number, maxPrice?: number, minStock?: number) {
    const params = new URLSearchParams({
      page: page.toString(),
      size: size.toString(),
      keyword,
      ...(category && { category }),
      ...(minPrice !== undefined && { minPrice: minPrice.toString() }),
      ...(maxPrice !== undefined && { maxPrice: maxPrice.toString() }),
      ...(minStock !== undefined && { minStock: minStock.toString() }),
    });
    return this.request(`/books/paginated?${params}`);
  }

  async getBookById(id: string) {
    return this.request(`/books/${id}`);
  }

  async createBook(book: any) {
    return this.request('/books', {
      method: 'POST',
      body: JSON.stringify(book),
    });
  }

  async updateBook(id: string, book: any) {
    return this.request(`/books/${id}`, {
      method: 'PUT',
      body: JSON.stringify(book),
    });
  }

  async deleteBook(id: string) {
    return this.request<null>(`/books/${id}`, {
      method: 'DELETE',
    });
  }

  async getCategories() {
    return this.request<string[]>('/books/categories');
  }

  // Customers API
  async getCustomers() {
    return this.request('/customers');
  }

  async getCustomersPaginated(page = 0, size = 10, keyword = '') {
    const params = new URLSearchParams({
      page: page.toString(),
      size: size.toString(),
      keyword,
    });
    return this.request(`/customers/paginated?${params}`);
  }

  async getCustomerById(id: string) {
    return this.request(`/customers/${id}`);
  }

  async getCustomerByEmail(email: string) {
    return this.request(`/customers/email/${email}`);
  }

  async createCustomer(customer: any) {
    return this.request('/customers', {
      method: 'POST',
      body: JSON.stringify(customer),
    });
  }

  async updateCustomer(id: string, customer: any) {
    return this.request(`/customers/${id}`, {
      method: 'PUT',
      body: JSON.stringify(customer),
    });
  }

  async deleteCustomer(id: string) {
    return this.request<null>(`/customers/${id}`, {
      method: 'DELETE',
    });
  }

  // Orders API
  async getOrders() {
    return this.request<Order[]>('/orders');
  }

  async getOrdersPaginated(page = 0, size = 10, keyword = '', status?: string, paymentStatus?: string) {
    const params = new URLSearchParams({
      page: page.toString(),
      size: size.toString(),
      keyword,
      ...(status && { status }),
      ...(paymentStatus && { paymentStatus }),
    });
    return this.request(`/orders/paginated?${params}`);
  }

  async getOrderById(id: string) {
    return this.request(`/orders/${id}`);
  }

  async getOrdersByCustomer(customerId: string) {
    return this.request(`/orders/customer/${customerId}`);
  }

  async getOrdersByUserId(userId: string) {
    return this.request<Order[]>(`/orders/user/${userId}`);
  }

  async createOrder(order: any) {
    return this.request('/orders', {
      method: 'POST',
      body: JSON.stringify(order),
    });
  }

  async createOrderFromCart(cartData: any) {
    return this.request<Order>('/orders/from-cart', {
      method: 'POST',
      body: JSON.stringify(cartData),
    });
  }

  async updateOrder(id: string, order: any) {
    return this.request(`/orders/${id}`, {
      method: 'PUT',
      body: JSON.stringify(order),
    });
  }

  async updateOrderStatus(id: string, status: string) {
    return this.request(`/orders/${id}/status?status=${status}`, {
      method: 'PUT',
    });
  }

  async updateOrderPaymentStatus(id: string, paymentStatus: string) {
    return this.request(`/orders/${id}/payment-status?paymentStatus=${paymentStatus}`, {
      method: 'PUT',
    });
  }

  async deleteOrder(id: string) {
    return this.request<null>(`/orders/${id}`, {
      method: 'DELETE',
    });
  }

  async getOrderStats() {
    return this.request<{ totalRevenue: number; totalOrders: number; processingOrders: number }>('/orders/revenue');
  }

  // Promotions API
  async getPromotions() {
    return this.request<Promotion[]>('/promotions');
  }

  async getPromotionsPaginated(page = 0, size = 12, keyword = '', active?: boolean) {
    const params = new URLSearchParams({
      page: page.toString(),
      size: size.toString(),
      keyword,
      ...(active !== undefined && { active: active.toString() }),
    });
    return this.request(`/promotions/paginated?${params}`);
  }

  async getActivePromotions() {
    return this.request('/promotions/active');
  }

  async getPromotionById(id: string) {
    return this.request(`/promotions/${id}`);
  }

  async createPromotion(promotion: any) {
    return this.request<Promotion>('/promotions', {
      method: 'POST',
      body: JSON.stringify(promotion),
    });
  }

  async updatePromotion(id: string, promotion: any) {
    return this.request<Promotion>(`/promotions/${id}`, {
      method: 'PUT',
      body: JSON.stringify(promotion),
    });
  }

  async deletePromotion(id: string) {
    return this.request<null>(`/promotions/${id}`, {
      method: 'DELETE',
    });
  }

  async incrementPromotionClick(id: string) {
    return this.request(`/promotions/${id}/click`, {
      method: 'POST',
    });
  }

  async getApplicablePromotions(request: { bookIds: number[] }) {
    return this.request<Promotion[]>('/promotions/applicable', {
      method: 'POST',
      body: JSON.stringify(request),
    });
  }

  async calculatePromotionDiscount(request: { bookQuantities: Record<string, number>, bookPrices: Record<string, number> }) {
    return this.request<{ totalDiscount: number; discountAmount: number }>('/promotions/calculate-discount', {
      method: 'POST',
      body: JSON.stringify(request),
    });
  }

  // Support Tickets API
  async getSupportTickets() {
    return this.request<SupportTicketResponse[]>('/support-tickets');
  }

  async getSupportTicketsPaginated(page = 0, size = 10, keyword = '', status?: string, priority?: string) {
    const params = new URLSearchParams({
      page: page.toString(),
      size: size.toString(),
      keyword,
      ...(status && { status }),
      ...(priority && { priority }),
    });
    return this.request(`/support-tickets/paginated?${params}`);
  }

  async getSupportTicketById(id: string) {
    return this.request(`/support-tickets/${id}`);
  }

  async getSupportTicketsByCustomer(customerId: string) {
    return this.request<SupportTicketResponse[]>(`/support-tickets/customer/${customerId}`);
  }

  async createSupportTicket(ticket: any) {
    return this.request<SupportTicketResponse>('/support-tickets', {
      method: 'POST',
      body: JSON.stringify(ticket),
    });
  }

  async updateSupportTicket(id: string, ticket: any) {
    return this.request(`/support-tickets/${id}`, {
      method: 'PUT',
      body: JSON.stringify(ticket),
    });
  }

  async updateSupportTicketStatus(id: string, status: string) {
    return this.request(`/support-tickets/${id}/status?status=${status}`, {
      method: 'PUT',
    });
  }

  async updateSupportTicketPriority(id: string, priority: string) {
    return this.request(`/support-tickets/${id}/priority?priority=${priority}`, {
      method: 'PUT',
    });
  }

  async updateSupportTicketReply(id: string, adminReply: string) {
    return this.request(`/support-tickets/${id}/reply`, {
      method: 'PUT',
      body: JSON.stringify({ adminReply }),
    });
  }

  async deleteSupportTicket(id: string) {
    return this.request<null>(`/support-tickets/${id}`, {
      method: 'DELETE',
    });
  }

  async getSupportTicketStats() {
    return this.request('/support-tickets/stats');
  }

  // Reviews API
  async getReviews() {
    return this.request('/reviews');
  }

  async getReviewsPaginated(page = 0, size = 10, keyword = '') {
    const params = new URLSearchParams({
      page: page.toString(),
      size: size.toString(),
      keyword,
    });
    return this.request(`/reviews/paginated?${params}`);
  }

  async getReviewById(id: string) {
    return this.request(`/reviews/${id}`);
  }

  async getReviewsByBook(bookId: string) {
    return this.request(`/reviews/book/${bookId}`);
  }

  async getReviewsByCustomer(customerId: string) {
    return this.request(`/reviews/customer/${customerId}`);
  }

  async getAverageRatingForBook(bookId: string) {
    return this.request(`/reviews/book/${bookId}/average-rating`);
  }

  async createReview(review: any) {
    return this.request('/reviews', {
      method: 'POST',
      body: JSON.stringify(review),
    });
  }

  async updateReview(id: string, review: any) {
    return this.request(`/reviews/${id}`, {
      method: 'PUT',
      body: JSON.stringify(review),
    });
  }

  async deleteReview(id: string) {
    return this.request<null>(`/reviews/${id}`, {
      method: 'DELETE',
    });
  }

  async getReviewStats() {
    return this.request('/reviews/stats');
  }

  // Test API
  async healthCheck() {
    return this.request('/test/health');
  }

  async getSystemStats() {
    return this.request('/test/stats');
  }

  async testDatabase() {
    return this.request('/test/database');
  }

  // Payment methods
  async getPayments() {
    return this.request('/payments');
  }

  async getPaymentsPaginated(page = 0, size = 10, sortBy = 'createdAt', sortDir = 'desc', keyword?: string) {
    const params = new URLSearchParams({
      page: page.toString(),
      size: size.toString(),
      sortBy,
      sortDir
    });
    if (keyword) params.append('keyword', keyword);
    return this.request(`/payments/paginated?${params}`);
  }

  async getPaymentById(id: string) {
    return this.request<Payment>(`/payments/${id}`);
  }

  async getPaymentsByCustomer(customerId: string) {
    return this.request(`/payments/customer/${customerId}`);
  }

  async getPaymentsByUserId(userId: string) {
    return this.request<Payment[]>(`/payments/user/${userId}`);
  }

  async createPayment(payment: any) {
    return this.request<Payment>('/payments', {
      method: 'POST',
      body: JSON.stringify(payment),
    });
  }

  async updatePaymentStatus(id: string, status: string, adminNotes?: string, adminId?: string, adminName?: string) {
    const body = {
      status,
      ...(adminNotes && { adminNotes }),
      ...(adminId && { adminId }),
      ...(adminName && { adminName })
    };
    return this.request(`/payments/${id}/status`, {
      method: 'PUT',
      body: JSON.stringify(body),
    });
  }

  async deletePayment(id: string) {
    return this.request(`/payments/${id}`, {
      method: 'DELETE',
    });
  }

  async getPaymentStats() {
    return this.request('/payments/stats');
  }

  async getPendingPayments() {
    return this.request('/payments/pending');
  }
}

export const apiService = new ApiService();

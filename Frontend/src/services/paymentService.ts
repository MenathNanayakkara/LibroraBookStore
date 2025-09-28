// Payment service for connecting to Spring Boot backend
import type { Payment } from '@/types/payment';

const API_BASE_URL = 'http://localhost:8080/api';

class PaymentService {
  private async request<T>(endpoint: string, options: RequestInit = {}): Promise<T> {
    const url = `${API_BASE_URL}${endpoint}`;
    const config: RequestInit = {
      headers: {
        'Content-Type': 'application/json',
        ...options.headers,
      },
      ...options,
    };

    console.log('Making Payment API request:', url, config);

    try {
      const response = await fetch(url, config);
      console.log('Payment API response status:', response.status);

      if (!response.ok) {
        const errorText = await response.text();
        console.error('Payment API error response:', errorText);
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
      console.error('Payment API request failed:', error);
      throw error;
    }
  }

  // Get all payments (admin only)
  async getAllPayments() {
    return this.request<Payment[]>('/payments');
  }

  // Get payments by customer ID
  async getPaymentsByCustomerId(customerId: number) {
    return this.request(`/customers/${customerId}/payments`);
  }

  // Get payment by ID
  async getPaymentById(paymentId: number) {
    return this.request(`/payments/${paymentId}`);
  }

  // Create payment
  async createPayment(paymentData: any) {
    return this.request('/payments/create', {
      method: 'POST',
      body: JSON.stringify(paymentData),
    });
  }

  // Update payment status (admin only)
  async updatePaymentStatus(paymentId: number, status: string, adminNotes?: string, adminId?: string, adminName?: string) {
    return this.request<Payment>(`/payments/${paymentId}/status`, {
      method: 'PUT',
      body: JSON.stringify({
        status,
        adminNotes,
        adminId,
        adminName
      }),
    });
  }

  // Get payment statistics (admin only)
  async getPaymentStatistics() {
    return this.request('/statistics');
  }

  // Get recent payments (admin only)
  async getRecentPayments(limit: number = 5) {
    return this.request(`/recent?limit=${limit}`);
  }

  // Get pending payments (admin only)
  async getPendingPayments() {
    return this.request('/pending');
  }

  // Delete payment (admin only - rejected payments only)
  async deletePayment(paymentId: number) {
    return this.request(`/payments/${paymentId}`, {
      method: 'DELETE',
    });
  }
}

export const paymentService = new PaymentService();

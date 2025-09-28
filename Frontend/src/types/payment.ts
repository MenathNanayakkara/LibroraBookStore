export interface Payment {
  id: number;
  orderId: number;
  customerId: number;
  customerName: string;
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

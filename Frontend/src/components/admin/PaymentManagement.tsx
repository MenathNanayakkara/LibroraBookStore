import { useState, useEffect } from "react";
import { Button } from "@/components/ui/button";
import { Card, CardContent, CardHeader, CardTitle } from "@/components/ui/card";
import { Badge } from "@/components/ui/badge";
import { Input } from "@/components/ui/input";
import { Label } from "@/components/ui/label";
import { Textarea } from "@/components/ui/textarea";
import {
  CreditCard,
  Search,
  CheckCircle,
  Clock,
  XCircle,
  Calendar,
  Clock as ClockIcon,
  Eye,
  Filter,
  Check,
  X,
  MessageSquare,
  RefreshCw,
  Trash2
} from "lucide-react";
import { toast } from "@/hooks/use-toast";
import { paymentService } from "@/services/paymentService";
import { useAuth } from "@/contexts/AuthContext";

interface Payment {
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

const PaymentManagement = () => {
  const { user } = useAuth();
  const [payments, setPayments] = useState<Payment[]>([]);
  const [loading, setLoading] = useState(true);
  const [searchTerm, setSearchTerm] = useState("");
  const [statusFilter, setStatusFilter] = useState<string>("PENDING");
  const [selectedPayment, setSelectedPayment] = useState<Payment | null>(null);
  const [adminNotes, setAdminNotes] = useState("");
  const [processingPayment, setProcessingPayment] = useState<number | null>(null);
  const [refreshTrigger, setRefreshTrigger] = useState(0);
  const [showDeleteConfirm, setShowDeleteConfirm] = useState(false);
  const [paymentToDelete, setPaymentToDelete] = useState<Payment | null>(null);

  // Fetch payments from API
  useEffect(() => {
    const fetchPayments = async () => {
      try {
        setLoading(true);
        const data = await paymentService.getAllPayments();
        setPayments(data);
      } catch (error) {
        console.error('Error fetching payments:', error);
        toast({
          title: "Error",
          description: `Failed to load payments: ${error.message}. Using sample data.`,
          variant: "destructive"
        });

        // Fallback to mock data if API fails
        const mockPayments: Payment[] = [
          {
            id: 1,
            orderId: 123,
            customerId: 1,
            customerName: "John Doe",
            amount: 2500.00,
            paymentReference: "REF123456789",
            paymentDate: "2024-01-15",
            paymentTime: "10:30",
            status: "APPROVED",
            adminNotes: "Payment verified successfully",
            approvedByName: "Admin User",
            approvedAt: "2024-01-15T11:00:00",
            createdAt: "2024-01-15T10:30:00",
            updatedAt: "2024-01-15T11:00:00"
          },
          {
            id: 2,
            orderId: 124,
            customerId: 2,
            customerName: "Jane Smith",
            amount: 1800.00,
            paymentReference: "TXN987654321",
            paymentDate: "2024-01-14",
            paymentTime: "14:45",
            status: "PENDING",
            createdAt: "2024-01-14T14:45:00",
            updatedAt: "2024-01-14T14:45:00"
          },
          {
            id: 3,
            orderId: 125,
            customerId: 3,
            customerName: "Bob Johnson",
            amount: 3200.00,
            paymentReference: "PAY456789123",
            paymentDate: "2024-01-13",
            paymentTime: "09:15",
            status: "REJECTED",
            adminNotes: "Payment reference could not be verified",
            approvedByName: "Admin User",
            approvedAt: "2024-01-13T16:30:00",
            createdAt: "2024-01-13T09:15:00",
            updatedAt: "2024-01-13T16:30:00"
          },
          {
            id: 4,
            orderId: 126,
            customerId: 4,
            customerName: "Alice Brown",
            amount: 1500.00,
            paymentReference: "TRF789123456",
            paymentDate: "2024-01-16",
            paymentTime: "16:20",
            status: "PENDING",
            createdAt: "2024-01-16T16:20:00",
            updatedAt: "2024-01-16T16:20:00"
          }
        ];
        setPayments(mockPayments);
      } finally {
        setLoading(false);
      }
    };

    fetchPayments();
  }, [refreshTrigger]);

  const handleRefresh = () => {
    setRefreshTrigger(prev => prev + 1);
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

  const filteredPayments = payments.filter(payment => {
    const matchesSearch = payment.paymentReference.toLowerCase().includes(searchTerm.toLowerCase()) ||
                         payment.orderId.toString().includes(searchTerm) ||
                         payment.customerName.toLowerCase().includes(searchTerm.toLowerCase()) ||
                         payment.amount.toString().includes(searchTerm);
    const matchesStatus = statusFilter === "ALL" || payment.status === statusFilter;
    return matchesSearch && matchesStatus;
  });

  const getStats = () => {
    const total = payments.length;
    const pending = payments.filter(p => p.status === 'PENDING').length;
    const approved = payments.filter(p => p.status === 'APPROVED').length;
    const rejected = payments.filter(p => p.status === 'REJECTED').length;
    return { total, pending, approved, rejected };
  };

  const stats = getStats();

  const formatDate = (dateString: string) => {
    return new Date(dateString).toLocaleDateString('en-US', {
      year: 'numeric',
      month: 'short',
      day: 'numeric'
    });
  };

  const formatDateTime = (dateString: string) => {
    return new Date(dateString).toLocaleString('en-US', {
      year: 'numeric',
      month: 'short',
      day: 'numeric',
      hour: '2-digit',
      minute: '2-digit'
    });
  };

  const handleApprovePayment = async (paymentId: number) => {
    setProcessingPayment(paymentId);
    try {
      // Call actual API endpoint with admin information
      const result = await paymentService.updatePaymentStatus(
        paymentId,
        'APPROVED',
        adminNotes || 'Payment approved by admin',
        user?.id?.toString(),
        user?.username || 'Admin'
      );

      setPayments(payments.map(p =>
        p.id === paymentId
          ? { ...p, status: 'APPROVED' as const, adminNotes, approvedByName: result.approvedByName || user?.username || 'Current Admin', approvedAt: new Date().toISOString() }
          : p
      ));

      toast({
        title: "Payment Approved",
        description: `Payment #${paymentId} has been approved successfully. Order payment status updated.`,
      });

      setSelectedPayment(null);
      setAdminNotes("");

      // Refresh the payments list
      handleRefresh();
    } catch (error) {
      console.error('Error approving payment:', error);
      toast({
        title: "Error",
        description: "Failed to approve payment. Please try again.",
        variant: "destructive"
      });
    } finally {
      setProcessingPayment(null);
    }
  };

  const handleRejectPayment = async (paymentId: number) => {
    setProcessingPayment(paymentId);
    try {
      // Call actual API endpoint with admin information
      const result = await paymentService.updatePaymentStatus(
        paymentId,
        'REJECTED',
        adminNotes || 'Payment rejected by admin',
        user?.id?.toString(),
        user?.username || 'Admin'
      );

      setPayments(payments.map(p =>
        p.id === paymentId
          ? { ...p, status: 'REJECTED' as const, adminNotes, approvedByName: result.approvedByName || user?.username || 'Current Admin', approvedAt: new Date().toISOString() }
          : p
      ));

      toast({
        title: "Payment Rejected",
        description: `Payment #${paymentId} has been rejected. Order payment status updated.`,
      });

      setSelectedPayment(null);
      setAdminNotes("");

      // Refresh the payments list
      handleRefresh();
    } catch (error) {
      console.error('Error rejecting payment:', error);
      toast({
        title: "Error",
        description: "Failed to reject payment. Please try again.",
        variant: "destructive"
      });
    } finally {
      setProcessingPayment(null);
    }
  };

  const handleDeletePayment = async (paymentId: number) => {
    setProcessingPayment(paymentId);
    try {
      await paymentService.deletePayment(paymentId);

      setPayments(payments.filter(p => p.id !== paymentId));

      toast({
        title: "Payment Deleted",
        description: `Payment #${paymentId} has been permanently deleted.`,
      });

      setShowDeleteConfirm(false);
      setPaymentToDelete(null);

      // Refresh the payments list
      handleRefresh();
    } catch (error) {
      console.error('Error deleting payment:', error);
      toast({
        title: "Error",
        description: "Failed to delete payment. Only rejected payments can be deleted.",
        variant: "destructive"
      });
    } finally {
      setProcessingPayment(null);
    }
  };

  const confirmDeletePayment = (payment: Payment) => {
    setPaymentToDelete(payment);
    setShowDeleteConfirm(true);
  };

  if (loading) {
    return (
      <div className="flex items-center justify-center py-12">
        <div className="text-center">
          <div className="animate-spin rounded-full h-8 w-8 border-b-2 border-primary mx-auto mb-4"></div>
          <p>Loading payment management...</p>
        </div>
      </div>
    );
  }

  return (
    <div className="space-y-6">
      <div className="flex justify-between items-start">
        <div>
          <h2 className="text-2xl font-bold flex items-center gap-2">
            <CreditCard className="h-6 w-6 text-primary" />
            Payment Management
          </h2>
          <p className="text-muted-foreground mt-1">
            Review and approve customer payment submissions
          </p>
        </div>
        <Button
          onClick={handleRefresh}
          variant="outline"
          size="sm"
          className="gap-2"
          disabled={loading}
        >
          <RefreshCw className={`h-4 w-4 ${loading ? 'animate-spin' : ''}`} />
          Refresh
        </Button>
      </div>

      {/* Statistics Cards */}
      <div className="grid grid-cols-1 md:grid-cols-4 gap-6">
        <Card>
          <CardContent className="pt-6">
            <div className="flex items-center justify-between">
              <div>
                <p className="text-sm text-muted-foreground">Total Payments</p>
                <h3 className="text-3xl font-bold mt-2">{stats.total}</h3>
              </div>
              <CreditCard className="h-12 w-12 text-blue-500" />
            </div>
          </CardContent>
        </Card>
        <Card>
          <CardContent className="pt-6">
            <div className="flex items-center justify-between">
              <div>
                <p className="text-sm text-muted-foreground">Pending Review</p>
                <h3 className="text-3xl font-bold mt-2">{stats.pending}</h3>
              </div>
              <Clock className="h-12 w-12 text-yellow-500" />
            </div>
          </CardContent>
        </Card>
        <Card>
          <CardContent className="pt-6">
            <div className="flex items-center justify-between">
              <div>
                <p className="text-sm text-muted-foreground">Approved</p>
                <h3 className="text-3xl font-bold mt-2">{stats.approved}</h3>
              </div>
              <CheckCircle className="h-12 w-12 text-green-500" />
            </div>
          </CardContent>
        </Card>
        <Card>
          <CardContent className="pt-6">
            <CardContent className="pt-6">
              <div className="flex items-center justify-between">
                <div>
                  <p className="text-sm text-muted-foreground">Rejected</p>
                  <h3 className="text-3xl font-bold mt-2">{stats.rejected}</h3>
                </div>
                <XCircle className="h-12 w-12 text-red-500" />
              </div>
            </CardContent>
          </CardContent>
        </Card>
      </div>

      {/* Filters */}
      <Card>
        <CardContent className="pt-6">
          <div className="flex flex-col md:flex-row gap-4">
            <div className="flex-1">
              <div className="relative">
                <Search className="absolute left-3 top-1/2 -translate-y-1/2 h-4 w-4 text-muted-foreground" />
                <Input
                  placeholder="Search by reference, order ID, customer, or amount..."
                  value={searchTerm}
                  onChange={(e) => setSearchTerm(e.target.value)}
                  className="pl-10"
                />
              </div>
            </div>
            <div className="flex items-center gap-2">
              <Filter className="h-4 w-4 text-muted-foreground" />
              <select
                value={statusFilter}
                onChange={(e) => setStatusFilter(e.target.value)}
                className="px-3 py-2 border border-input rounded-md bg-background"
              >
                <option value="ALL">All Status</option>
                <option value="PENDING">Pending</option>
                <option value="APPROVED">Approved</option>
                <option value="REJECTED">Rejected</option>
              </select>
            </div>
          </div>
        </CardContent>
      </Card>

      {/* Payment Management Table */}
      <Card>
        <CardHeader>
          <CardTitle>Payment Submissions</CardTitle>
        </CardHeader>
        <CardContent>
          {filteredPayments.length === 0 ? (
            <div className="text-center py-12">
              <CreditCard className="h-16 w-16 text-muted-foreground mx-auto mb-4" />
              <h3 className="text-lg font-semibold mb-2">No payments found</h3>
              <p className="text-muted-foreground">
                {searchTerm || statusFilter !== "ALL"
                  ? "No payments match your current filters."
                  : "No payment submissions available."
                }
              </p>
            </div>
          ) : (
            <div className="overflow-x-auto">
              <table className="w-full">
                <thead>
                  <tr className="border-b">
                    <th className="text-left py-3 px-4">Payment ID</th>
                    <th className="text-left py-3 px-4">Customer</th>
                    <th className="text-left py-3 px-4">Order ID</th>
                    <th className="text-left py-3 px-4">Amount</th>
                    <th className="text-left py-3 px-4">Reference</th>
                    <th className="text-left py-3 px-4">Payment Date</th>
                    <th className="text-left py-3 px-4">Status</th>
                    <th className="text-left py-3 px-4">Submitted</th>
                    <th className="text-left py-3 px-4">Actions</th>
                  </tr>
                </thead>
                <tbody>
                  {filteredPayments.map((payment) => (
                    <tr key={payment.id} className="border-b hover:bg-muted/50">
                      <td className="py-3 px-4 font-mono">#{payment.id}</td>
                      <td className="py-3 px-4 font-medium">{payment.customerName}</td>
                      <td className="py-3 px-4 font-mono">#{payment.orderId}</td>
                      <td className="py-3 px-4 font-semibold">LKR {payment.amount.toFixed(2)}</td>
                      <td className="py-3 px-4 font-mono text-sm">{payment.paymentReference}</td>
                      <td className="py-3 px-4">
                        <div>
                          <div className="flex items-center gap-1">
                            <Calendar className="h-3 w-3 text-muted-foreground" />
                            {formatDate(payment.paymentDate)}
                          </div>
                          <div className="flex items-center gap-1 text-sm text-muted-foreground">
                            <ClockIcon className="h-3 w-3" />
                            {payment.paymentTime}
                          </div>
                        </div>
                      </td>
                      <td className="py-3 px-4">
                        <div className="flex items-center gap-2">
                          {getStatusIcon(payment.status)}
                          {getStatusBadge(payment.status)}
                        </div>
                      </td>
                      <td className="py-3 px-4 text-sm text-muted-foreground">
                        {formatDateTime(payment.createdAt)}
                      </td>
                      <td className="py-3 px-4">
                        <div className="flex gap-2">
                          <Button
                            variant="outline"
                            size="sm"
                            onClick={() => setSelectedPayment(payment)}
                            className="gap-2"
                          >
                            <Eye className="h-3 w-3" />
                            Review
                          </Button>
                          {payment.status === 'PENDING' && (
                            <>
                              <Button
                                variant="outline"
                                size="sm"
                                onClick={() => handleApprovePayment(payment.id)}
                                disabled={processingPayment === payment.id}
                                className="gap-2 text-green-600 hover:text-green-700"
                              >
                                <Check className="h-3 w-3" />
                                Approve
                              </Button>
                              <Button
                                variant="outline"
                                size="sm"
                                onClick={() => handleRejectPayment(payment.id)}
                                disabled={processingPayment === payment.id}
                                className="gap-2 text-red-600 hover:text-red-700"
                              >
                                <X className="h-3 w-3" />
                                Reject
                              </Button>
                            </>
                          )}
                          {payment.status === 'REJECTED' && (
                            <Button
                              variant="outline"
                              size="sm"
                              onClick={() => confirmDeletePayment(payment)}
                              disabled={processingPayment === payment.id}
                              className="gap-2 text-red-600 hover:text-red-700 hover:bg-red-50"
                            >
                              <Trash2 className="h-3 w-3" />
                              Delete
                            </Button>
                          )}
                        </div>
                      </td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
          )}
        </CardContent>
      </Card>

      {/* Payment Review Modal */}
      {selectedPayment && (
        <Card className="fixed inset-0 bg-black/50 flex items-center justify-center z-50">
          <Card className="max-w-2xl w-full mx-4 max-h-[90vh] overflow-y-auto">
            <CardHeader>
              <CardTitle className="flex items-center gap-2">
                <MessageSquare className="h-5 w-5 text-primary" />
                Review Payment #{selectedPayment.id}
              </CardTitle>
            </CardHeader>
            <CardContent className="space-y-4">
              <div className="grid grid-cols-2 gap-4">
                <div>
                  <Label>Customer</Label>
                  <p className="font-medium">{selectedPayment.customerName}</p>
                </div>
                <div>
                  <Label>Order ID</Label>
                  <p className="font-mono">#{selectedPayment.orderId}</p>
                </div>
                <div>
                  <Label>Amount</Label>
                  <p className="font-semibold">LKR {selectedPayment.amount.toFixed(2)}</p>
                </div>
                <div>
                  <Label>Reference</Label>
                  <p className="font-mono">{selectedPayment.paymentReference}</p>
                </div>
                <div>
                  <Label>Payment Date</Label>
                  <p>{formatDate(selectedPayment.paymentDate)} at {selectedPayment.paymentTime}</p>
                </div>
                <div>
                  <Label>Status</Label>
                  <div className="flex items-center gap-2">
                    {getStatusIcon(selectedPayment.status)}
                    {getStatusBadge(selectedPayment.status)}
                  </div>
                </div>
              </div>

              {selectedPayment.status === 'PENDING' && (
                <div className="space-y-2">
                  <Label htmlFor="adminNotes">Admin Notes</Label>
                  <Textarea
                    id="adminNotes"
                    value={adminNotes}
                    onChange={(e) => setAdminNotes(e.target.value)}
                    placeholder="Add notes about your decision..."
                    rows={3}
                  />
                </div>
              )}

              {selectedPayment.adminNotes && (
                <div>
                  <Label>Admin Notes</Label>
                  <p className="text-sm bg-muted p-3 rounded">{selectedPayment.adminNotes}</p>
                </div>
              )}

              <div className="flex justify-end gap-2 pt-4">
                <Button variant="outline" onClick={() => setSelectedPayment(null)}>
                  Close
                </Button>
                {selectedPayment.status === 'PENDING' && (
                  <>
                    <Button
                      variant="outline"
                      onClick={() => handleRejectPayment(selectedPayment.id)}
                      disabled={processingPayment === selectedPayment.id}
                      className="text-red-600 hover:text-red-700"
                    >
                      <X className="h-4 w-4 mr-2" />
                      Reject
                    </Button>
                    <Button
                      onClick={() => handleApprovePayment(selectedPayment.id)}
                      disabled={processingPayment === selectedPayment.id}
                    >
                      <Check className="h-4 w-4 mr-2" />
                      Approve
                    </Button>
                  </>
                )}
              </div>
            </CardContent>
          </Card>
        </Card>
      )}

      {/* Delete Confirmation Dialog */}
      {showDeleteConfirm && paymentToDelete && (
        <div className="fixed inset-0 bg-black bg-opacity-50 flex items-center justify-center z-50">
          <Card className="w-full max-w-md mx-4">
            <CardHeader>
              <CardTitle className="text-red-600 flex items-center gap-2">
                <Trash2 className="h-5 w-5" />
                Delete Payment
              </CardTitle>
            </CardHeader>
            <CardContent>
              <div className="space-y-4">
                <p className="text-sm text-muted-foreground">
                  Are you sure you want to delete this rejected payment? This action cannot be undone.
                </p>
                <div className="bg-muted p-3 rounded">
                  <p><strong>Payment ID:</strong> #{paymentToDelete.id}</p>
                  <p><strong>Customer:</strong> {paymentToDelete.customerName}</p>
                  <p><strong>Amount:</strong> LKR {paymentToDelete.amount.toFixed(2)}</p>
                  <p><strong>Reference:</strong> {paymentToDelete.paymentReference}</p>
                </div>
                <div className="flex justify-end gap-2">
                  <Button
                    variant="outline"
                    onClick={() => {
                      setShowDeleteConfirm(false);
                      setPaymentToDelete(null);
                    }}
                  >
                    Cancel
                  </Button>
                  <Button
                    variant="destructive"
                    onClick={() => handleDeletePayment(paymentToDelete.id)}
                    disabled={processingPayment === paymentToDelete.id}
                  >
                    {processingPayment === paymentToDelete.id ? (
                      <>
                        <div className="animate-spin rounded-full h-4 w-4 border-b-2 border-white mr-2"></div>
                        Deleting...
                      </>
                    ) : (
                      <>
                        <Trash2 className="h-4 w-4 mr-2" />
                        Delete Payment
                      </>
                    )}
                  </Button>
                </div>
              </div>
            </CardContent>
          </Card>
        </div>
      )}
    </div>
  );
};

export default PaymentManagement;

import PaymentManagement from "@/components/admin/PaymentManagement";

const AdminPayments = () => {
  return (
    <div className="min-h-screen bg-background">
      <header className="border-b bg-card">
        <div className="container mx-auto px-6 py-6">
          <div>
            <h1 className="text-3xl font-bold">Payment Management</h1>
            <p className="text-muted-foreground mt-1">
              Review and approve customer payment submissions
            </p>
          </div>
        </div>
      </header>

      <main className="container mx-auto px-6 py-8">
        <PaymentManagement />
      </main>
    </div>
  );
};

export default AdminPayments;

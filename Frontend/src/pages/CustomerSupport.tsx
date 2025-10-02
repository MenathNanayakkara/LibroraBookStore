import { useState, useEffect } from "react";
import { Button } from "@/components/ui/button";
import { Card, CardContent, CardHeader, CardTitle } from "@/components/ui/card";
import { MessageSquare, Plus, Clock, CheckCircle, AlertTriangle, RefreshCw } from "lucide-react";
import { SupportTicket } from "@/types/common";
import { CustomerTicketTable } from "@/components/customer/CustomerTicketTable";
import { CustomerTicketDialog } from "@/components/customer/CustomerTicketDialog";
import { TicketViewDialog } from "@/components/customer/TicketViewDialog";
import { toast } from "@/hooks/use-toast";
import { useAuth } from "@/contexts/AuthContext";
import { useApi } from "@/hooks/useApi";
import { apiService } from "@/services/api";

const CustomerSupport = () => {
  const { user } = useAuth();
  const [tickets, setTickets] = useState<SupportTicket[]>([]);
  const [createDialogOpen, setCreateDialogOpen] = useState(false);
  const [viewDialogOpen, setViewDialogOpen] = useState(false);
  const [selectedTicket, setSelectedTicket] = useState<SupportTicket | null>(null);
  const [loading, setLoading] = useState(false);

  // Helper functions to convert backend enum values to frontend format
  const convertStatusToFrontend = (backendStatus: string): string => {
    switch (backendStatus?.toUpperCase()) {
      case 'OPEN':
        return 'open';
      case 'IN_PROGRESS':
        return 'in-progress';
      case 'RESOLVED':
        return 'resolved';
      case 'CLOSED':
        return 'closed';
      default:
        return backendStatus?.toLowerCase() || 'open';
    }
  };

  const convertPriorityToFrontend = (backendPriority: string): string => {
    switch (backendPriority?.toUpperCase()) {
      case 'LOW':
        return 'low';
      case 'MEDIUM':
        return 'medium';
      case 'HIGH':
        return 'high';
      default:
        return backendPriority?.toLowerCase() || 'medium';
    }
  };

  // Fetch customer tickets from backend
  const { data: fetchedTickets, loading: ticketsLoading, error: ticketsError, execute: fetchTickets } = useApi(
    () => {
      if (!user?.id) {
        throw new Error("User not authenticated");
      }
      const customerId = user.id.toString();
      return apiService.getSupportTicketsByCustomer(customerId);
    },
    { immediate: !!user?.id }
  );

  useEffect(() => {
    if (fetchedTickets) {
      // Convert backend format to frontend format
      const convertedTickets = fetchedTickets.map((ticket: any) => ({
        id: ticket.id?.toString() || "",
        customerId: ticket.customerId?.toString() || "",
        customerName: ticket.customerName || "",
        subject: ticket.subject || "",
        message: ticket.message || "",
        status: convertStatusToFrontend(ticket.status) as SupportTicket["status"],
        priority: convertPriorityToFrontend(ticket.priority) as SupportTicket["priority"],
        createdAt: ticket.createdAt || new Date().toISOString(),
        updatedAt: ticket.updatedAt || new Date().toISOString(),
        adminReply: ticket.adminReply || undefined,
      }));
      setTickets(convertedTickets);
    }
  }, [fetchedTickets]);

  // Debug user information
  useEffect(() => {
  }, [user]);

  const openTickets = tickets.filter((t) => t.status === "open").length;
  const inProgressTickets = tickets.filter((t) => t.status === "in-progress").length;
  const resolvedTickets = tickets.filter((t) => t.status === "resolved").length;

  const handleCreateTicket = async (ticketData: Omit<SupportTicket, 'id' | 'customerId' | 'customerName' | 'createdAt' | 'updatedAt'>) => {
    if (!user?.id) {
      toast({
        title: "Error",
        description: "You must be logged in to create support tickets.",
        variant: "destructive"
      });
      return;
    }

    setLoading(true);
    try {
      // Convert frontend format to backend format
      const customerId = user.id;
      const customerName = user.email || "Current User";


      const backendTicket = {
        customerId,
        customerName,
        subject: ticketData.subject,
        message: ticketData.message,
        status: ticketData.status, // Keep as lowercase with dashes
        priority: ticketData.priority, // Keep as lowercase
      };

      const createdTicket = await apiService.createSupportTicket(backendTicket);

      // Convert backend response to frontend format
      const newTicket: SupportTicket = {
        id: createdTicket.id?.toString() || "",
        customerId: createdTicket.customerId?.toString() || "",
        customerName: createdTicket.customerName || "",
        subject: createdTicket.subject || "",
        message: createdTicket.message || "",
        status: convertStatusToFrontend(createdTicket.status) as SupportTicket["status"],
        priority: convertPriorityToFrontend(createdTicket.priority) as SupportTicket["priority"],
        createdAt: createdTicket.createdAt || new Date().toISOString(),
        updatedAt: createdTicket.updatedAt || new Date().toISOString(),
      };

      setTickets([newTicket, ...tickets]);
      toast({
        title: "Ticket Created",
        description: "Your support ticket has been created successfully."
      });
    } catch (error) {
      toast({
        title: "Error",
        description: "Failed to create ticket. Please try again.",
        variant: "destructive"
      });
    } finally {
      setLoading(false);
    }
  };

  const handleViewTicket = (ticket: SupportTicket) => {
    setSelectedTicket(ticket);
    setViewDialogOpen(true);
  };

  const handleDeleteTicket = async (ticketId: string) => {
    if (!confirm("Are you sure you want to delete this support ticket? This action cannot be undone.")) {
      return;
    }

    setLoading(true);
    try {
      await apiService.deleteSupportTicket(ticketId);
      setTickets(tickets.filter((t) => t.id !== ticketId));
      toast({
        title: "Ticket Deleted",
        description: "Your support ticket has been deleted successfully."
      });
    } catch (error) {
      toast({
        title: "Error",
        description: "Failed to delete ticket. Please try again.",
        variant: "destructive"
      });
    } finally {
      setLoading(false);
    }
  };

  // Show login prompt if user is not authenticated
  if (!user) {
    return (
      <div className="min-h-screen bg-background flex items-center justify-center">
        <Card className="max-w-md mx-auto">
          <CardContent className="pt-6">
            <div className="text-center">
              <MessageSquare className="h-12 w-12 text-primary mx-auto mb-4" />
              <h2 className="text-2xl font-bold mb-2">Access Denied</h2>
              <p className="text-muted-foreground mb-4">
                You must be logged in to access customer support.
              </p>
              <Button onClick={() => window.location.href = '/auth'}>
                Go to Login
              </Button>
            </div>
          </CardContent>
        </Card>
      </div>
    );
  }

  return (
    <div className="min-h-screen bg-background">
      <header className="border-b bg-card">
        <div className="container mx-auto px-6 py-6">
          <div className="flex items-center justify-between">
            <div className="flex items-center gap-3">
              <MessageSquare className="h-8 w-8 text-primary" />
              <div>
                <h1 className="text-3xl font-bold">Customer Support</h1>
                <p className="text-muted-foreground mt-1">
                  Get help with your orders and account
                </p>
              </div>
            </div>
            <div className="flex gap-2">
              <Button onClick={fetchTickets} variant="outline" className="gap-2" disabled={ticketsLoading}>
                <RefreshCw className={`h-4 w-4 ${ticketsLoading ? 'animate-spin' : ''}`} />
                Refresh
              </Button>
              <Button onClick={() => setCreateDialogOpen(true)} className="gap-2">
                <Plus className="h-5 w-5" />
                Create Ticket
              </Button>
            </div>
          </div>
        </div>
      </header>

      <main className="container mx-auto px-6 py-8 space-y-8">
        {/* Quick Stats */}
        <section>
          <h2 className="text-2xl font-semibold mb-4">Your Support Tickets</h2>
          <div className="grid grid-cols-1 md:grid-cols-3 gap-6">
            <Card>
              <CardContent className="pt-6">
                <div className="flex items-center justify-between">
                  <div>
                    <p className="text-sm text-muted-foreground">Open Tickets</p>
                    <h3 className="text-3xl font-bold mt-2">{openTickets}</h3>
                  </div>
                  <AlertTriangle className="h-12 w-12 text-red-500" />
                </div>
              </CardContent>
            </Card>
            <Card>
              <CardContent className="pt-6">
                <div className="flex items-center justify-between">
                  <div>
                    <p className="text-sm text-muted-foreground">In Progress</p>
                    <h3 className="text-3xl font-bold mt-2">{inProgressTickets}</h3>
                  </div>
                  <Clock className="h-12 w-12 text-orange-500" />
                </div>
              </CardContent>
            </Card>
            <Card>
              <CardContent className="pt-6">
                <div className="flex items-center justify-between">
                  <div>
                    <p className="text-sm text-muted-foreground">Resolved</p>
                    <h3 className="text-3xl font-bold mt-2">{resolvedTickets}</h3>
                  </div>
                  <CheckCircle className="h-12 w-12 text-green-500" />
                </div>
              </CardContent>
            </Card>
          </div>
        </section>


        {/* Help Information */}
        <section>
          <Card className="bg-blue-50 border-blue-200">
            <CardHeader>
              <CardTitle className="text-blue-800">Need Help?</CardTitle>
            </CardHeader>
            <CardContent>
              <div className="grid grid-cols-1 md:grid-cols-2 gap-4 text-sm">
                <div>
                  <h4 className="font-medium text-blue-800 mb-2">Common Issues</h4>
                  <ul className="space-y-1 text-blue-700">
                    <li>• Order tracking and delivery</li>
                    <li>• Book availability and stock</li>
                    <li>• Payment and billing questions</li>
                    <li>• Account and profile issues</li>
                  </ul>
                </div>
                <div>
                  <h4 className="font-medium text-blue-800 mb-2">Response Times</h4>
                  <ul className="space-y-1 text-blue-700">
                    <li>• High Priority: Within 2 hours</li>
                    <li>• Medium Priority: Within 24 hours</li>
                    <li>• Low Priority: Within 48 hours</li>
                    <li>• Business days only</li>
                  </ul>
                </div>
              </div>
            </CardContent>
          </Card>
        </section>

        {/* Tickets Table */}
        <section>
          <h2 className="text-2xl font-semibold mb-4">Your Tickets</h2>
          {ticketsError && (
            <div className="mb-4 p-4 border border-red-200 rounded-lg bg-red-50 text-red-700">
              Error loading tickets: {ticketsError}
            </div>
          )}
          {ticketsLoading ? (
            <div className="flex items-center justify-center py-8">
              <RefreshCw className="h-6 w-6 animate-spin mr-2" />
              Loading tickets...
            </div>
          ) : (
            <CustomerTicketTable
              tickets={tickets}
              onViewTicket={handleViewTicket}
              onDeleteTicket={handleDeleteTicket}
            />
          )}
        </section>
      </main>

      {/* Dialogs */}
      <CustomerTicketDialog
        open={createDialogOpen}
        onOpenChange={setCreateDialogOpen}
        onSave={handleCreateTicket}
      />

      <TicketViewDialog
        open={viewDialogOpen}
        onOpenChange={setViewDialogOpen}
        ticket={selectedTicket}
      />
    </div>
  );
};

export default CustomerSupport;

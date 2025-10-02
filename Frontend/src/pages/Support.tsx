import { useState, useEffect } from "react";
import { Button } from "@/components/ui/button";
import { Card, CardContent } from "@/components/ui/card";
import { MessageSquare, Clock, CheckCircle, Plus, RefreshCw } from "lucide-react";
import { SupportTicket } from "@/types/common";
import { TicketTable } from "@/components/support/TicketTable";
import { TicketDialog } from "@/components/support/TicketDialog";
import { AdminReplyDialog } from "@/components/support/AdminReplyDialog";
import { toast } from "@/hooks/use-toast";
import { useApi } from "@/hooks/useApi";
import { apiService } from "@/services/api";

const Support = () => {
  const [tickets, setTickets] = useState<SupportTicket[]>([]);
  const [dialogOpen, setDialogOpen] = useState(false);
  const [replyDialogOpen, setReplyDialogOpen] = useState(false);
  const [selectedTicket, setSelectedTicket] = useState<SupportTicket | null>(null);
  const [loading, setLoading] = useState(false);

  // Fetch all support tickets from backend
  const { data: fetchedTickets, loading: ticketsLoading, error: ticketsError, execute: fetchTickets } = useApi(
    () => apiService.getSupportTickets(),
    { immediate: true }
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
        status: ticket.status?.toLowerCase().replace('_', '-') as SupportTicket["status"] || "open",
        priority: ticket.priority?.toLowerCase() as SupportTicket["priority"] || "medium",
        createdAt: ticket.createdAt || new Date().toISOString(),
        updatedAt: ticket.updatedAt || new Date().toISOString(),
        adminReply: ticket.adminReply || undefined,
      }));
      setTickets(convertedTickets);
    }
  }, [fetchedTickets]);

  const openTickets = tickets.filter((t) => t.status === "open").length;
  const inProgressTickets = tickets.filter((t) => t.status === "in-progress").length;
  const resolvedTickets = tickets.filter((t) => t.status === "resolved").length;

  const handleUpdateStatus = async (id: string, status: SupportTicket["status"]) => {
    setLoading(true);
    try {
      // Convert frontend status to backend format
      const backendStatus = status.toUpperCase().replace('-', '_');
      await apiService.updateSupportTicketStatus(id, backendStatus);

      setTickets(
        tickets.map((t) =>
          t.id === id ? { ...t, status, updatedAt: new Date().toISOString() } : t
        )
      );
      toast({ title: "Ticket Updated", description: `Ticket status changed to ${status}` });
    } catch (error) {
      console.error("Error updating ticket status:", error);
      toast({
        title: "Error",
        description: "Failed to update ticket status. Please try again.",
        variant: "destructive"
      });
    } finally {
      setLoading(false);
    }
  };

  const handleDeleteTicket = async (id: string) => {
    setLoading(true);
    try {
      await apiService.deleteSupportTicket(id);
      setTickets(tickets.filter((t) => t.id !== id));
      toast({ title: "Ticket Deleted", description: "Support ticket has been removed." });
    } catch (error) {
      console.error("Error deleting ticket:", error);
      toast({
        title: "Error",
        description: "Failed to delete ticket. Please try again.",
        variant: "destructive"
      });
    } finally {
      setLoading(false);
    }
  };

  const handleReply = (ticket: SupportTicket) => {
    setSelectedTicket(ticket);
    setReplyDialogOpen(true);
  };

  const handleSaveReply = async (ticketId: string, reply: string) => {
    try {
      await apiService.updateSupportTicketReply(ticketId, reply);

      setTickets(
        tickets.map((t) =>
          t.id === ticketId ? { ...t, adminReply: reply, updatedAt: new Date().toISOString() } : t
        )
      );

      toast({
        title: "Reply Sent",
        description: "Your reply has been saved and will be visible to the customer."
      });
    } catch (error) {
      console.error("Error saving reply:", error);
      toast({
        title: "Error",
        description: "Failed to save reply. Please try again.",
        variant: "destructive"
      });
      throw error;
    }
  };

  return (
    <div className="min-h-screen bg-background">
      <header className="border-b bg-card">
        <div className="container mx-auto px-6 py-6">
          <div className="flex items-center justify-between">
            <div>
              <h1 className="text-3xl font-bold">Customer Support</h1>
              <p className="text-muted-foreground mt-1">
                Manage customer inquiries and support tickets
              </p>
            </div>
            <div className="flex gap-2">
              <Button onClick={fetchTickets} variant="outline" className="gap-2" disabled={ticketsLoading}>
                <RefreshCw className={`h-4 w-4 ${ticketsLoading ? 'animate-spin' : ''}`} />
                Refresh
              </Button>
              <Button onClick={() => setDialogOpen(true)} className="gap-2">
                <Plus className="h-5 w-5" />
                Create Ticket
              </Button>
            </div>
          </div>
        </div>
      </header>

      <main className="container mx-auto px-6 py-8 space-y-8">
        <section>
          <h2 className="text-2xl font-semibold mb-4">Ticket Overview</h2>
          <div className="grid grid-cols-1 md:grid-cols-3 gap-6">
            <Card>
              <CardContent className="pt-6">
                <div className="flex items-center justify-between">
                  <div>
                    <p className="text-sm text-muted-foreground">Open Tickets</p>
                    <h3 className="text-3xl font-bold mt-2">{openTickets}</h3>
                  </div>
                  <MessageSquare className="h-12 w-12 text-red-500" />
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

        <section>
          <h2 className="text-2xl font-semibold mb-4">Support Tickets</h2>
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
            <TicketTable
              tickets={tickets}
              onUpdateStatus={handleUpdateStatus}
              onDelete={handleDeleteTicket}
              onReply={handleReply}
            />
          )}
        </section>
      </main>

      <TicketDialog open={dialogOpen} onOpenChange={setDialogOpen} />
      <AdminReplyDialog
        open={replyDialogOpen}
        onOpenChange={setReplyDialogOpen}
        ticket={selectedTicket}
        onSave={handleSaveReply}
      />
    </div>
  );
};

export default Support;

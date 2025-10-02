import {
  Dialog,
  DialogContent,
  DialogDescription,
  DialogHeader,
  DialogTitle,
} from "@/components/ui/dialog";
import { Button } from "@/components/ui/button";
import { Badge } from "@/components/ui/badge";
import { Card, CardContent } from "@/components/ui/card";
import { SupportTicket } from "@/types/common";
import { MessageSquare, Calendar, User, AlertTriangle } from "lucide-react";

interface TicketViewDialogProps {
  open: boolean;
  onOpenChange: (open: boolean) => void;
  ticket: SupportTicket | null;
}

export const TicketViewDialog = ({ open, onOpenChange, ticket }: TicketViewDialogProps) => {
  if (!ticket) return null;

  const getPriorityColor = (priority: string) => {
    const colors: Record<string, string> = {
      low: "bg-blue-100 text-blue-800 border-blue-200",
      medium: "bg-yellow-100 text-yellow-800 border-yellow-200",
      high: "bg-red-100 text-red-800 border-red-200",
    };
    return colors[priority] || "bg-gray-100 text-gray-800 border-gray-200";
  };

  const getStatusColor = (status: string) => {
    const colors: Record<string, string> = {
      open: "bg-red-100 text-red-800 border-red-200",
      "in-progress": "bg-orange-100 text-orange-800 border-orange-200",
      resolved: "bg-green-100 text-green-800 border-green-200",
      closed: "bg-gray-100 text-gray-800 border-gray-200",
    };
    return colors[status] || "bg-gray-100 text-gray-800 border-gray-200";
  };

  return (
    <Dialog open={open} onOpenChange={onOpenChange}>
      <DialogContent className="max-w-3xl">
        <DialogHeader>
          <DialogTitle className="flex items-center gap-2">
            <MessageSquare className="h-5 w-5" />
            Support Ticket: {ticket.id}
          </DialogTitle>
          <DialogDescription>
            View details of your support ticket
          </DialogDescription>
        </DialogHeader>

        <div className="space-y-6">
          {/* Ticket Header */}
          <div className="flex items-start justify-between">
            <div>
              <h3 className="text-lg font-semibold">{ticket.subject}</h3>
              <div className="flex items-center gap-4 mt-2">
                <Badge variant="outline" className={getPriorityColor(ticket.priority)}>
                  <AlertTriangle className="h-3 w-3 mr-1" />
                  {ticket.priority} priority
                </Badge>
                <Badge variant="outline" className={getStatusColor(ticket.status)}>
                  {ticket.status.replace('-', ' ')}
                </Badge>
              </div>
            </div>
            <div className="text-right text-sm text-muted-foreground">
              <div className="flex items-center gap-1">
                <Calendar className="h-4 w-4" />
                Created: {new Date(ticket.createdAt).toLocaleDateString()}
              </div>
              <div className="flex items-center gap-1 mt-1">
                <Calendar className="h-4 w-4" />
                Updated: {new Date(ticket.updatedAt).toLocaleDateString()}
              </div>
            </div>
          </div>

          {/* Customer Info */}
          <Card>
            <CardContent className="p-4">
              <div className="flex items-center gap-2 text-sm">
                <User className="h-4 w-4" />
                <span className="font-medium">Customer:</span>
                <span>{ticket.customerName}</span>
              </div>
            </CardContent>
          </Card>

          {/* Message */}
          <Card>
            <CardContent className="p-4">
              <h4 className="font-medium mb-2">Message</h4>
              <div className="bg-muted p-4 rounded-lg">
                <p className="whitespace-pre-wrap">{ticket.message}</p>
              </div>
            </CardContent>
          </Card>

          {/* Admin Reply */}
          {ticket.adminReply && (
            <Card className="border-green-200 bg-green-50">
              <CardContent className="p-4">
                <div className="flex items-start gap-3">
                  <MessageSquare className="h-5 w-5 text-green-600 mt-0.5" />
                  <div className="flex-1">
                    <h4 className="font-medium text-green-800 mb-2">Admin Response</h4>
                    <div className="bg-white p-4 rounded-lg border border-green-200">
                      <p className="whitespace-pre-wrap text-gray-800">{ticket.adminReply}</p>
                    </div>
                  </div>
                </div>
              </CardContent>
            </Card>
          )}

          {/* Status Information */}
          <Card className="bg-blue-50 border-blue-200">
            <CardContent className="p-4">
              <div className="flex items-start gap-3">
                <MessageSquare className="h-5 w-5 text-blue-600 mt-0.5" />
                <div>
                  <h4 className="font-medium text-blue-800">Ticket Status</h4>
                  <p className="text-sm text-blue-700 mt-1">
                    {ticket.status === 'open' && "Your ticket is open and waiting for review by our support team."}
                    {ticket.status === 'in-progress' && "Our support team is currently working on your ticket."}
                    {ticket.status === 'resolved' && "Your ticket has been resolved. Please let us know if you need any additional assistance."}
                    {ticket.status === 'closed' && "This ticket has been closed."}
                  </p>
                </div>
              </div>
            </CardContent>
          </Card>
        </div>

        <div className="flex justify-end pt-4">
          <Button onClick={() => onOpenChange(false)}>
            Close
          </Button>
        </div>
      </DialogContent>
    </Dialog>
  );
};

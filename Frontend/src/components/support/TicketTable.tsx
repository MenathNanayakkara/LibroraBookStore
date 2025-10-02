import { Button } from "@/components/ui/button";
import { Table, TableBody, TableCell, TableHead, TableHeader, TableRow } from "@/components/ui/table";
import { Badge } from "@/components/ui/badge";
import { Select, SelectContent, SelectItem, SelectTrigger, SelectValue } from "@/components/ui/select";
import { Trash2, MessageSquare } from "lucide-react";
import { SupportTicket } from "@/types/common";

interface TicketTableProps {
  tickets: SupportTicket[];
  onUpdateStatus: (id: string, status: SupportTicket["status"]) => void;
  onDelete: (id: string) => void;
  onReply?: (ticket: SupportTicket) => void;
}

export const TicketTable = ({ tickets, onUpdateStatus, onDelete, onReply }: TicketTableProps) => {
  const getPriorityColor = (priority: string) => {
    const colors: Record<string, string> = {
      low: "bg-blue-500",
      medium: "bg-yellow-500",
      high: "bg-red-500",
    };
    return colors[priority] || "bg-gray-500";
  };

  return (
    <div className="border rounded-lg">
      <Table>
        <TableHeader>
          <TableRow>
            <TableHead>Ticket ID</TableHead>
            <TableHead>Customer</TableHead>
            <TableHead>Subject</TableHead>
            <TableHead>Priority</TableHead>
            <TableHead>Status</TableHead>
            <TableHead>Created</TableHead>
            <TableHead className="text-right">Actions</TableHead>
          </TableRow>
        </TableHeader>
        <TableBody>
          {tickets.map((ticket) => (
            <TableRow key={ticket.id}>
              <TableCell className="font-mono">{ticket.id}</TableCell>
              <TableCell>{ticket.customerName}</TableCell>
              <TableCell className="max-w-xs truncate">{ticket.subject}</TableCell>
              <TableCell>
                <Badge className={getPriorityColor(ticket.priority)}>
                  {ticket.priority}
                </Badge>
              </TableCell>
              <TableCell>
                <Select
                  value={ticket.status}
                  onValueChange={(value: SupportTicket["status"]) =>
                    onUpdateStatus(ticket.id, value)
                  }
                >
                  <SelectTrigger className="w-[140px]">
                    <SelectValue />
                  </SelectTrigger>
                  <SelectContent>
                    <SelectItem value="open">Open</SelectItem>
                    <SelectItem value="in-progress">In Progress</SelectItem>
                    <SelectItem value="resolved">Resolved</SelectItem>
                    <SelectItem value="closed">Closed</SelectItem>
                  </SelectContent>
                </Select>
              </TableCell>
              <TableCell>
                {new Date(ticket.createdAt).toLocaleDateString()}
              </TableCell>
              <TableCell className="text-right">
                <div className="flex items-center justify-end gap-2">
                  {onReply && (
                    <Button
                      variant="ghost"
                      size="icon"
                      onClick={() => onReply(ticket)}
                      className="hover:bg-blue-100 hover:text-blue-600"
                      title={ticket.adminReply ? "Edit reply" : "Add reply"}
                    >
                      <MessageSquare className={`h-4 w-4 ${ticket.adminReply ? 'fill-blue-600' : ''}`} />
                    </Button>
                  )}
                  <Button
                    variant="ghost"
                    size="icon"
                    onClick={() => onDelete(ticket.id)}
                    className="hover:bg-destructive hover:text-destructive-foreground"
                  >
                    <Trash2 className="h-4 w-4" />
                  </Button>
                </div>
              </TableCell>
            </TableRow>
          ))}
        </TableBody>
      </Table>
    </div>
  );
};

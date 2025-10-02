import { useState, useEffect } from "react";
import {
  Dialog,
  DialogContent,
  DialogDescription,
  DialogFooter,
  DialogHeader,
  DialogTitle,
} from "@/components/ui/dialog";
import { Button } from "@/components/ui/button";
import { Label } from "@/components/ui/label";
import { Textarea } from "@/components/ui/textarea";
import { SupportTicket } from "@/types/common";
import { MessageSquare } from "lucide-react";

interface AdminReplyDialogProps {
  open: boolean;
  onOpenChange: (open: boolean) => void;
  ticket: SupportTicket | null;
  onSave: (ticketId: string, reply: string) => void;
}

export const AdminReplyDialog = ({ open, onOpenChange, ticket, onSave }: AdminReplyDialogProps) => {
  const [reply, setReply] = useState("");
  const [loading, setLoading] = useState(false);

  useEffect(() => {
    if (ticket && open) {
      setReply(ticket.adminReply || "");
    }
  }, [ticket, open]);

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault();

    if (!ticket || !reply.trim()) {
      return;
    }

    setLoading(true);
    try {
      await onSave(ticket.id, reply);
      onOpenChange(false);
    } catch (error) {
      console.error("Failed to save reply:", error);
    } finally {
      setLoading(false);
    }
  };

  if (!ticket) return null;

  return (
    <Dialog open={open} onOpenChange={onOpenChange}>
      <DialogContent className="max-w-2xl">
        <DialogHeader>
          <DialogTitle className="flex items-center gap-2">
            <MessageSquare className="h-5 w-5" />
            Reply to Ticket #{ticket.id}
          </DialogTitle>
          <DialogDescription>
            Add or update your reply to this support ticket
          </DialogDescription>
        </DialogHeader>

        <form onSubmit={handleSubmit} className="space-y-4">
          <div className="space-y-2">
            <div className="bg-muted p-3 rounded-lg">
              <p className="text-sm font-medium mb-1">Subject: {ticket.subject}</p>
              <p className="text-sm text-muted-foreground mb-2">Customer: {ticket.customerName}</p>
              <div className="bg-background p-2 rounded">
                <p className="text-sm whitespace-pre-wrap">{ticket.message}</p>
              </div>
            </div>
          </div>

          <div className="space-y-2">
            <Label htmlFor="reply">Admin Reply *</Label>
            <Textarea
              id="reply"
              value={reply}
              onChange={(e) => setReply(e.target.value)}
              placeholder="Type your reply here..."
              rows={6}
              required
              className="resize-none"
            />
            <p className="text-xs text-muted-foreground">
              This reply will be visible to the customer when they view this ticket.
            </p>
          </div>

          <DialogFooter>
            <Button
              type="button"
              variant="outline"
              onClick={() => onOpenChange(false)}
              disabled={loading}
            >
              Cancel
            </Button>
            <Button type="submit" disabled={loading || !reply.trim()}>
              {loading ? "Saving..." : ticket.adminReply ? "Update Reply" : "Send Reply"}
            </Button>
          </DialogFooter>
        </form>
      </DialogContent>
    </Dialog>
  );
};

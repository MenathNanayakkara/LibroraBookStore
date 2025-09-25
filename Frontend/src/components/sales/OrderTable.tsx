import { Button } from "@/components/ui/button";
import { Table, TableBody, TableCell, TableHead, TableHeader, TableRow } from "@/components/ui/table";
import { Badge } from "@/components/ui/badge";
import { Select, SelectContent, SelectItem, SelectTrigger, SelectValue } from "@/components/ui/select";
import { Trash2 } from "lucide-react";
import { Order, OrderStatus, PaymentStatus, OrderStatusLabels, PaymentStatusLabels, OrderStatusColors, PaymentStatusColors } from "@/types/order";

interface OrderTableProps {
  orders: Order[];
  onUpdateStatus: (id: number, status: OrderStatus) => void;
  onDelete: (id: number) => void;
}

export const OrderTable = ({ orders, onUpdateStatus, onDelete }: OrderTableProps) => {

  return (
    <div className="border rounded-lg">
      <Table>
        <TableHeader>
          <TableRow>
            <TableHead>Order ID</TableHead>
            <TableHead>Customer</TableHead>
            <TableHead>Items</TableHead>
            <TableHead>Total</TableHead>
            <TableHead>Status</TableHead>
            <TableHead>Payment</TableHead>
            <TableHead>Date</TableHead>
            <TableHead className="text-right">Actions</TableHead>
          </TableRow>
        </TableHeader>
        <TableBody>
          {orders.map((order) => (
            <TableRow key={order.id}>
              <TableCell className="font-mono">#{order.id}</TableCell>
              <TableCell>{order.customerName}</TableCell>
              <TableCell>{order.orderItems?.length || 0} items</TableCell>
              <TableCell className="font-bold">
                <div className="flex flex-col">
                  {order.originalTotalAmount && order.originalTotalAmount > order.totalAmount && (
                    <span className="text-xs text-muted-foreground line-through">
                      LKR {order.originalTotalAmount.toFixed(2)}
                    </span>
                  )}
                  <span>LKR {order.totalAmount.toFixed(2)}</span>
                  {order.totalDiscountAmount && order.totalDiscountAmount > 0 && (
                    <span className="text-xs text-green-600">
                      -LKR {order.totalDiscountAmount.toFixed(2)} discount
                    </span>
                  )}
                </div>
              </TableCell>
              <TableCell>
                <Select
                  value={order.status}
                  onValueChange={(value: string) =>
                    onUpdateStatus(order.id, value as OrderStatus)
                  }
                >
                  <SelectTrigger className="w-[140px]">
                    <SelectValue />
                  </SelectTrigger>
                  <SelectContent>
                    {Object.values(OrderStatus).map((status) => (
                      <SelectItem key={status} value={status}>
                        {OrderStatusLabels[status]}
                      </SelectItem>
                    ))}
                  </SelectContent>
                </Select>
              </TableCell>
              <TableCell>
                <Badge
                  className={PaymentStatusColors[order.paymentStatus]}
                >
                  {PaymentStatusLabels[order.paymentStatus]}
                </Badge>
              </TableCell>
              <TableCell>{new Date(order.orderDate).toLocaleDateString()}</TableCell>
              <TableCell className="text-right">
                <Button
                  variant="ghost"
                  size="icon"
                  onClick={() => onDelete(order.id)}
                  className="hover:bg-destructive hover:text-destructive-foreground"
                >
                  <Trash2 className="h-4 w-4" />
                </Button>
              </TableCell>
            </TableRow>
          ))}
        </TableBody>
      </Table>
    </div>
  );
};

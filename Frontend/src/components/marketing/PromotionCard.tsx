import { Card, CardContent, CardHeader, CardTitle } from "@/components/ui/card";
import { Badge } from "@/components/ui/badge";
import { Button } from "@/components/ui/button";
import { Edit, Trash2, Calendar } from "lucide-react";
import { Promotion } from "@/types/promotion";

interface PromotionCardProps {
  promotion: Promotion & { status: 'active' | 'scheduled' | 'expired' };
  onEdit: (promotion: Promotion) => void;
  onDelete: (id: number) => void;
}

export const PromotionCard = ({ promotion, onEdit, onDelete }: PromotionCardProps) => {
  const getStatusColor = (status: string) => {
    switch (status) {
      case 'active':
        return 'bg-green-100 text-green-800 dark:bg-green-900 dark:text-green-300';
      case 'scheduled':
        return 'bg-blue-100 text-blue-800 dark:bg-blue-900 dark:text-blue-300';
      case 'expired':
        return 'bg-gray-100 text-gray-800 dark:bg-gray-900 dark:text-gray-300';
      default:
        return 'bg-secondary text-secondary-foreground';
    }
  };

  return (
    <Card className="hover:shadow-xl transition-all duration-300 hover:-translate-y-1">
      <CardHeader>
        <div className="flex items-start justify-between">
          <div className="space-y-1 flex-1">
            <CardTitle className="text-xl">{promotion.title}</CardTitle>
            <Badge className={getStatusColor(promotion.status)}>
              {promotion.status}
            </Badge>
          </div>
          <div className="flex gap-2">
            <Button
              variant="ghost"
              size="icon"
              onClick={() => onEdit(promotion)}
              className="hover:bg-primary hover:text-primary-foreground"
            >
              <Edit className="h-4 w-4" />
            </Button>
            <Button
              variant="ghost"
              size="icon"
              onClick={() => onDelete(promotion.id)}
              className="hover:bg-destructive hover:text-destructive-foreground"
            >
              <Trash2 className="h-4 w-4" />
            </Button>
          </div>
        </div>
      </CardHeader>
      <CardContent className="space-y-4">
        <p className="text-sm text-muted-foreground line-clamp-2">
          {promotion.description}
        </p>

        <div className="space-y-2">
          <div className="flex items-center gap-2 text-sm">
            <span className="font-semibold text-accent text-2xl">
              {promotion.discountPercent}% OFF
            </span>
          </div>

          <div className="flex items-center gap-2 text-sm text-muted-foreground">
            <Calendar className="h-4 w-4" />
            <span>
              {new Date(promotion.startDate).toLocaleDateString()} -{' '}
              {new Date(promotion.endDate).toLocaleDateString()}
            </span>
          </div>
        </div>

      </CardContent>
    </Card>
  );
};

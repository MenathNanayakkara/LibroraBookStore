import { Card, CardContent, CardHeader, CardTitle } from "@/components/ui/card";
import { Badge } from "@/components/ui/badge";
import { Button } from "@/components/ui/button";
import { Calendar, Tag, ShoppingCart } from "lucide-react";
import { Promotion } from "@/types/promotion";
import { apiService } from "@/services/api";
import { toast } from "@/hooks/use-toast";

interface CustomerPromotionCardProps {
  promotion: Promotion;
  onShopNow?: (promotion: Promotion) => void;
}

export const CustomerPromotionCard = ({ promotion, onShopNow }: CustomerPromotionCardProps) => {
  // Helper function to calculate promotion status dynamically (same as admin view)
  const getPromotionStatus = (promotion: Promotion): 'active' | 'scheduled' | 'expired' => {
    const now = new Date();
    const startDate = new Date(promotion.startDate);
    const endDate = new Date(promotion.endDate);

    if (now < startDate) return 'scheduled';
    if (now > endDate) return 'expired';
    return 'active';
  };

  const status = getPromotionStatus(promotion);
  const isActive = status === 'active';
  const isExpired = status === 'expired';
  const isScheduled = status === 'scheduled';

  const getStatusBadge = () => {
    if (isExpired) {
      return <Badge variant="secondary" className="bg-gray-100 text-gray-800">Expired</Badge>;
    } else if (isScheduled) {
      return <Badge variant="secondary" className="bg-blue-100 text-blue-800">Coming Soon</Badge>;
    } else if (isActive) {
      return <Badge variant="secondary" className="bg-green-100 text-green-800">Active</Badge>;
    }
    return <Badge variant="secondary">Inactive</Badge>;
  };

  const handleShopNow = async () => {
    try {
      // Increment click count when customer clicks on promotion
      await apiService.incrementPromotionClick(promotion.id.toString());
      toast({
        title: "Promotion Applied!",
        description: `You're now viewing ${promotion.title} deals`,
      });

      if (onShopNow) {
        onShopNow(promotion);
      }
    } catch (error) {
      console.error('Error tracking promotion click:', error);
      // Still allow navigation even if tracking fails
      if (onShopNow) {
        onShopNow(promotion);
      }
    }
  };

  const daysRemaining = isActive ? Math.ceil((new Date(promotion.endDate).getTime() - new Date().getTime()) / (1000 * 60 * 60 * 24)) : 0;

  return (
    <Card className="hover:shadow-lg transition-all duration-300 hover:-translate-y-1 group">
      <CardHeader className="pb-3">
        <div className="flex items-start justify-between">
          <div className="space-y-2 flex-1">
            <CardTitle className="text-lg leading-tight">{promotion.title}</CardTitle>
            <div className="flex items-center gap-2">
              {getStatusBadge()}
              {isActive && daysRemaining > 0 && (
                <Badge variant="outline" className="text-orange-600 border-orange-300">
                  {daysRemaining} days left
                </Badge>
              )}
            </div>
          </div>
        </div>
      </CardHeader>

      <CardContent className="space-y-4">
        <p className="text-sm text-muted-foreground line-clamp-3">
          {promotion.description}
        </p>

        {/* Discount Display */}
        <div className="bg-gradient-to-r from-red-50 to-orange-50 p-4 rounded-lg border border-red-100">
          <div className="flex items-center justify-between">
            <div className="flex items-center gap-2">
              <Tag className="h-5 w-5 text-red-500" />
              <span className="font-semibold text-lg text-red-600">
                {promotion.discountPercent}% OFF
              </span>
            </div>
            <div className="text-right">
              <p className="text-xs text-muted-foreground">Valid until</p>
              <p className="text-sm font-medium">
                {new Date(promotion.endDate).toLocaleDateString()}
              </p>
            </div>
          </div>
        </div>

        {/* Date Range */}
        <div className="flex items-center gap-2 text-sm text-muted-foreground">
          <Calendar className="h-4 w-4" />
          <span>
            {new Date(promotion.startDate).toLocaleDateString()} - {new Date(promotion.endDate).toLocaleDateString()}
          </span>
        </div>

        {/* Target Books */}
        {promotion.targetBooks && (
          <div className="text-sm">
            <p className="text-muted-foreground mb-1">Applies to:</p>
            <div className="flex flex-wrap gap-1">
              {JSON.parse(promotion.targetBooks).map((book: string, index: number) => (
                <Badge key={index} variant="outline" className="text-xs">
                  {book}
                </Badge>
              ))}
            </div>
          </div>
        )}

        {/* Action Button */}
        <Button
          onClick={handleShopNow}
          className="w-full group-hover:bg-primary group-hover:text-primary-foreground transition-colors"
          disabled={!isActive}
        >
          <ShoppingCart className="h-4 w-4 mr-2" />
          {isActive ? "Shop Now" : isExpired ? "Expired" : "Coming Soon"}
        </Button>

      </CardContent>
    </Card>
  );
};

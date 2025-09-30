import { Card, CardContent } from "@/components/ui/card";
import { MetricCard as MetricCardType } from "@/types/promotion";

interface MetricsCardProps {
  metric: MetricCardType;
}

export const MetricsCard = ({ metric }: MetricsCardProps) => {
  return (
    <Card className="hover:shadow-lg transition-shadow duration-300">
      <CardContent className="pt-6">
        <div className="space-y-2">
          <p className="text-sm font-medium text-muted-foreground">
            {metric.label}
          </p>
          <div className="flex items-end justify-between">
            <h3 className="text-3xl font-bold text-foreground">
              {metric.value}
            </h3>
          </div>
        </div>
      </CardContent>
    </Card>
  );
};

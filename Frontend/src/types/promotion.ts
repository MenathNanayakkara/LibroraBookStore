export interface Promotion {
  id: number;
  title: string;
  description: string;
  discountPercent: number;
  startDate: string;
  endDate: string;
  isActive: boolean;
  targetBooks?: string;
  bannerImage?: string;
  clickCount: number;
  conversionRate: number;
  createdBy: string;
  createdAt: string;
}

export interface CreatePromotionRequest {
  title: string;
  description: string;
  discountPercent: number;
  startDate: string;
  endDate: string;
  targetBooks?: string;
  selectedBookIds?: number[];
  bannerImage?: string;
  createdBy?: string;
}

export interface MetricCard {
  label: string;
  value: string | number;
  change?: string;
  trend?: 'up' | 'down' | 'neutral';
}

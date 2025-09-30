import { useState, useEffect } from "react";
import { Button } from "@/components/ui/button";
import { Card, CardContent, CardHeader, CardTitle } from "@/components/ui/card";
import { Input } from "@/components/ui/input";
import { Badge } from "@/components/ui/badge";
import {
  Search,
  Filter,
  Calendar,
  TrendingUp,
  Gift,
  Clock,
  Star,
  User
} from "lucide-react";
import { CustomerPromotionCard } from "@/components/customer/PromotionCard";
import { Promotion } from "@/types/promotion";
import { apiService } from "@/services/api";
import { toast } from "@/hooks/use-toast";

const CustomerPromotions = () => {
  const [promotions, setPromotions] = useState<Promotion[]>([]);
  const [loading, setLoading] = useState(true);
  const [searchTerm, setSearchTerm] = useState("");
  const [filter, setFilter] = useState<'all' | 'active' | 'expired' | 'scheduled'>('all');

  useEffect(() => {
    loadPromotions();
  }, []);

  const loadPromotions = async () => {
    try {
      setLoading(true);
      const data = await apiService.getPromotions();
      setPromotions(data);
    } catch (error) {
      toast({
        title: "Error",
        description: "Failed to load promotions. Please try again.",
        variant: "destructive",
      });
    } finally {
      setLoading(false);
    }
  };

  // Helper function to calculate promotion status dynamically (same as admin view)
  const getPromotionStatus = (promotion: Promotion): 'active' | 'scheduled' | 'expired' => {
    const now = new Date();
    const startDate = new Date(promotion.startDate);
    const endDate = new Date(promotion.endDate);

    if (now < startDate) return 'scheduled';
    if (now > endDate) return 'expired';
    return 'active';
  };

  const filteredPromotions = promotions.filter(promotion => {
    const matchesSearch = promotion.title.toLowerCase().includes(searchTerm.toLowerCase()) ||
                         promotion.description.toLowerCase().includes(searchTerm.toLowerCase());

    const status = getPromotionStatus(promotion);

    let matchesFilter = true;
    switch (filter) {
      case 'active':
        matchesFilter = status === 'active';
        break;
      case 'expired':
        matchesFilter = status === 'expired';
        break;
      case 'scheduled':
        matchesFilter = status === 'scheduled';
        break;
      default:
        matchesFilter = true;
    }

    return matchesSearch && matchesFilter;
  });

  const getStats = () => {
    const active = promotions.filter(p => getPromotionStatus(p) === 'active');
    const expired = promotions.filter(p => getPromotionStatus(p) === 'expired');
    const scheduled = promotions.filter(p => getPromotionStatus(p) === 'scheduled');

    return { active: active.length, expired: expired.length, scheduled: scheduled.length, total: promotions.length };
  };

  const stats = getStats();

  const handleShopNow = (promotion: Promotion) => {
    // Navigate to customer page with promotion filter
    window.location.href = `/?promotion=${promotion.id}`;
  };

  if (loading) {
    return (
      <div className="min-h-screen bg-background">
        <header className="border-b bg-card">
          <div className="container mx-auto px-6 py-6">
            <div className="flex items-center gap-3">
              <Gift className="h-8 w-8 text-primary" />
              <div>
                <h1 className="text-3xl font-bold">Promotions & Deals</h1>
                <p className="text-muted-foreground mt-1">Discover amazing offers and discounts</p>
              </div>
            </div>
          </div>
        </header>
        <main className="container mx-auto px-6 py-8">
          <div className="flex items-center justify-center h-64">
            <div className="text-center">
              <div className="animate-spin rounded-full h-8 w-8 border-b-2 border-primary mx-auto mb-4"></div>
              <p className="text-muted-foreground">Loading promotions...</p>
            </div>
          </div>
        </main>
      </div>
    );
  }

  return (
    <div className="min-h-screen bg-background">
      <header className="border-b bg-card">
        <div className="container mx-auto px-6 py-6">
          <div className="flex items-center justify-between">
            <div className="flex items-center gap-3">
              <Gift className="h-8 w-8 text-primary" />
              <div>
                <h1 className="text-3xl font-bold">Promotions & Deals</h1>
                <p className="text-muted-foreground mt-1">Discover amazing offers and discounts</p>
              </div>
            </div>
            <Button
              variant="outline"
              onClick={() => window.location.href = '/profile'}
              className="flex items-center gap-2"
            >
              <User className="h-4 w-4" />
              My Profile
            </Button>
          </div>
        </div>
      </header>

      <main className="container mx-auto px-6 py-8">
        {/* Stats Cards */}
        <div className="grid grid-cols-1 md:grid-cols-4 gap-4 mb-8">
          <Card>
            <CardContent className="p-4">
              <div className="flex items-center gap-3">
                <div className="p-2 bg-green-100 rounded-lg">
                  <Star className="h-5 w-5 text-green-600" />
                </div>
                <div>
                  <p className="text-sm text-muted-foreground">Active Deals</p>
                  <p className="text-2xl font-bold">{stats.active}</p>
                </div>
              </div>
            </CardContent>
          </Card>

          <Card>
            <CardContent className="p-4">
              <div className="flex items-center gap-3">
                <div className="p-2 bg-blue-100 rounded-lg">
                  <Clock className="h-5 w-5 text-blue-600" />
                </div>
                <div>
                  <p className="text-sm text-muted-foreground">Coming Soon</p>
                  <p className="text-2xl font-bold">{stats.scheduled}</p>
                </div>
              </div>
            </CardContent>
          </Card>

          <Card>
            <CardContent className="p-4">
              <div className="flex items-center gap-3">
                <div className="p-2 bg-gray-100 rounded-lg">
                  <Calendar className="h-5 w-5 text-gray-600" />
                </div>
                <div>
                  <p className="text-sm text-muted-foreground">Expired</p>
                  <p className="text-2xl font-bold">{stats.expired}</p>
                </div>
              </div>
            </CardContent>
          </Card>

          <Card>
            <CardContent className="p-4">
              <div className="flex items-center gap-3">
                <div className="p-2 bg-purple-100 rounded-lg">
                  <TrendingUp className="h-5 w-5 text-purple-600" />
                </div>
                <div>
                  <p className="text-sm text-muted-foreground">Total Offers</p>
                  <p className="text-2xl font-bold">{stats.total}</p>
                </div>
              </div>
            </CardContent>
          </Card>
        </div>

        {/* Search and Filter */}
        <div className="flex flex-col sm:flex-row gap-4 mb-8">
          <div className="relative flex-1">
            <Search className="absolute left-3 top-1/2 transform -translate-y-1/2 h-4 w-4 text-muted-foreground" />
            <Input
              placeholder="Search promotions..."
              value={searchTerm}
              onChange={(e) => setSearchTerm(e.target.value)}
              className="pl-10"
            />
          </div>

          <div className="flex gap-2">
            <Button
              variant={filter === 'all' ? 'default' : 'outline'}
              size="sm"
              onClick={() => setFilter('all')}
              className="flex items-center gap-2"
            >
              <Filter className="h-4 w-4" />
              All ({stats.total})
            </Button>
            <Button
              variant={filter === 'active' ? 'default' : 'outline'}
              size="sm"
              onClick={() => setFilter('active')}
              className="flex items-center gap-2"
            >
              <Star className="h-4 w-4" />
              Active ({stats.active})
            </Button>
            <Button
              variant={filter === 'scheduled' ? 'default' : 'outline'}
              size="sm"
              onClick={() => setFilter('scheduled')}
              className="flex items-center gap-2"
            >
              <Clock className="h-4 w-4" />
              Coming Soon ({stats.scheduled})
            </Button>
          </div>
        </div>

        {/* Promotions Grid */}
        {filteredPromotions.length === 0 ? (
          <Card className="text-center py-12">
            <CardContent>
              <Gift className="h-12 w-12 text-muted-foreground mx-auto mb-4" />
              <h3 className="text-lg font-semibold mb-2">No promotions found</h3>
              <p className="text-muted-foreground">
                {searchTerm || filter !== 'all'
                  ? "Try adjusting your search or filter criteria."
                  : "Check back soon for new deals and promotions!"
                }
              </p>
            </CardContent>
          </Card>
        ) : (
          <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-6">
            {filteredPromotions.map((promotion) => (
              <CustomerPromotionCard
                key={promotion.id}
                promotion={promotion}
                onShopNow={handleShopNow}
              />
            ))}
          </div>
        )}

      </main>
    </div>
  );
};

export default CustomerPromotions;

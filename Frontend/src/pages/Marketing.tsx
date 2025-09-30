import { useState, useEffect } from "react";
import { Button } from "@/components/ui/button";
import {
  AlertDialog,
  AlertDialogAction,
  AlertDialogCancel,
  AlertDialogContent,
  AlertDialogDescription,
  AlertDialogFooter,
  AlertDialogHeader,
  AlertDialogTitle,
} from "@/components/ui/alert-dialog";
import { Plus, Sparkles, Loader2 } from "lucide-react";
import { MetricsCard } from "@/components/marketing/MetricsCard";
import { PromotionCard } from "@/components/marketing/PromotionCard";
import { PromotionDialog } from "@/components/marketing/PromotionDialog";
import { Promotion, MetricCard, CreatePromotionRequest } from "@/types/promotion";
import { toast } from "@/hooks/use-toast";
import { apiService } from "@/services/api";
import { useAuth } from "@/contexts/AuthContext";

const Marketing = () => {
  const { user } = useAuth();
  const [promotions, setPromotions] = useState<Promotion[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);

  // Load promotions from API
  useEffect(() => {
    loadPromotions();
  }, []);

  const loadPromotions = async () => {
    try {
      setLoading(true);
      setError(null);
      console.log('Loading promotions from API...');
      const data = await apiService.getPromotions();
      console.log('Promotions loaded:', data);
      setPromotions(data);
    } catch (err) {
      console.error('Failed to load promotions from API:', err);
      setError('Failed to load promotions. Please check if the backend is running.');
      setPromotions([]);

      toast({
        title: "Connection Error",
        description: "Unable to connect to the backend API. Please ensure the backend is running.",
        variant: "destructive",
      });
    } finally {
      setLoading(false);
    }
  };

  const getPromotionStatus = (promotion: Promotion): 'active' | 'scheduled' | 'expired' => {
    const now = new Date();
    const startDate = new Date(promotion.startDate);
    const endDate = new Date(promotion.endDate);

    if (now < startDate) return 'scheduled';
    if (now > endDate) return 'expired';
    return 'active';
  };

  const metrics: MetricCard[] = [
    {
      label: "Active Campaigns",
      value: promotions.filter((p) => getPromotionStatus(p) === "active").length,
      change: "+2",
      trend: "up",
    },
    {
      label: "Scheduled Campaigns",
      value: promotions.filter((p) => getPromotionStatus(p) === "scheduled").length,
      change: "1",
      trend: "neutral",
    },
  ];

  const [dialogOpen, setDialogOpen] = useState(false);
  const [editingPromotion, setEditingPromotion] = useState<Promotion | null>(null);
  const [deleteDialogOpen, setDeleteDialogOpen] = useState(false);
  const [deletingId, setDeletingId] = useState<number | null>(null);

  const handleCreatePromotion = async (data: CreatePromotionRequest) => {
    try {
      console.log('Creating promotion:', data);

      // Validate required fields
      if (!data.title || !data.description || !data.discountPercent || !data.startDate || !data.endDate) {
        toast({
          title: "Validation Error",
          description: "Please fill in all required fields.",
          variant: "destructive",
        });
        return;
      }

      // Validate discount percentage
      if (data.discountPercent <= 0 || data.discountPercent > 100) {
        toast({
          title: "Invalid Discount",
          description: "Discount percentage must be between 1 and 100.",
          variant: "destructive",
        });
        return;
      }

      // Validate dates
      const startDate = new Date(data.startDate);
      const endDate = new Date(data.endDate);
      const today = new Date();
      today.setHours(0, 0, 0, 0); // Reset time to start of day

      if (startDate < today) {
        toast({
          title: "Invalid Start Date",
          description: "Start date cannot be in the past.",
          variant: "destructive",
        });
        return;
      }

      if (endDate <= startDate) {
        toast({
          title: "Invalid End Date",
          description: "End date must be after start date.",
          variant: "destructive",
        });
        return;
      }

      const newPromotion = await apiService.createPromotion({
        title: data.title,
        description: data.description,
        discountPercent: data.discountPercent,
        startDate: data.startDate,
        endDate: data.endDate,
        targetBooks: data.targetBooks,
        createdBy: user?.username || "admin",
      });

      console.log('Promotion created:', newPromotion);
      setPromotions([...promotions, newPromotion]);

      // Trigger real-time update for all cart components
      window.dispatchEvent(new CustomEvent('promotionUpdated', {
        detail: { type: 'created', promotion: newPromotion }
      }));

      toast({
        title: "Campaign Created",
        description: "Your promotional campaign has been created successfully.",
      });
    } catch (err: any) {
      console.error('Failed to create promotion:', err);

      let errorMessage = "Failed to create the promotional campaign. Please try again.";

      if (err?.response?.data?.error) {
        errorMessage = err.response.data.error;
      } else if (err?.message) {
        errorMessage = err.message;
      }

      // Check for specific conflict error
      if (errorMessage.includes("Another active campaign is already running")) {
        errorMessage = "Campaign Conflict: Another active promotion is already running for the same books during this time period. Please adjust the dates or target different books.";
      }

      toast({
        title: "Creation Failed",
        description: errorMessage,
        variant: "destructive",
      });
    }
  };

  const handleEditPromotion = async (data: CreatePromotionRequest) => {
    if (!editingPromotion) return;

    try {
      const updatedPromotion = await apiService.updatePromotion(editingPromotion.id.toString(), data);

      setPromotions(promotions.map((p) =>
        p.id === editingPromotion.id ? updatedPromotion : p
      ));

      // Trigger real-time update for all cart components
      window.dispatchEvent(new CustomEvent('promotionUpdated', {
        detail: { type: 'updated', promotion: updatedPromotion }
      }));

      setEditingPromotion(null);
      toast({
        title: "Campaign Updated",
        description: "Your promotional campaign has been updated successfully.",
      });
    } catch (err: any) {
      console.error('Failed to update promotion:', err);

      let errorMessage = "Failed to update the promotional campaign. Please try again.";

      if (err?.response?.data?.error) {
        errorMessage = err.response.data.error;
      } else if (err?.message) {
        errorMessage = err.message;
      }

      // Check for specific conflict error
      if (errorMessage.includes("Another active campaign is already running")) {
        errorMessage = "Campaign Conflict: Another active promotion is already running for the same books during this time period. Please adjust the dates or target different books.";
      }

      toast({
        title: "Update Failed",
        description: errorMessage,
        variant: "destructive",
      });
    }
  };

  const handleDeletePromotion = async () => {
    if (!deletingId) return;

    try {
      await apiService.deletePromotion(deletingId.toString());
      setPromotions(promotions.filter((p) => p.id !== deletingId));

      // Trigger real-time update for all cart components
      window.dispatchEvent(new CustomEvent('promotionUpdated', {
        detail: { type: 'deleted', promotionId: deletingId }
      }));

      toast({
        title: "Campaign Deleted",
        description: "The promotional campaign has been removed.",
      });
      setDeletingId(null);
    } catch (err) {
      console.error('Failed to delete promotion:', err);
      toast({
        title: "Deletion Failed",
        description: "Failed to delete the promotional campaign. Please try again.",
        variant: "destructive",
      });
      setDeletingId(null);
    }
  };

  const openDeleteDialog = (id: number) => {
    setDeletingId(id);
    setDeleteDialogOpen(true);
  };

  return (
    <div className="min-h-screen bg-background">
      <header className="border-b bg-card">
        <div className="container mx-auto px-6 py-6">
          <div className="flex items-center justify-between">
            <div>
              <h1 className="text-3xl font-bold text-foreground flex items-center gap-2">
                <Sparkles className="h-8 w-8 text-primary" />
                Marketing Dashboard
              </h1>
              <p className="text-muted-foreground mt-1">
                Manage promotional campaigns and track performance
              </p>
            </div>
            <Button
              onClick={() => {
                setEditingPromotion(null);
                setDialogOpen(true);
              }}
              size="lg"
              className="gap-2"
            >
              <Plus className="h-5 w-5" />
              Create Campaign
            </Button>
          </div>
        </div>
      </header>

      <main className="container mx-auto px-6 py-8">
        <section className="mb-8">
          <h2 className="text-2xl font-semibold mb-4">Overview</h2>
          <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-4 gap-6">
            {metrics.map((metric, index) => (
              <MetricsCard key={index} metric={metric} />
            ))}
          </div>
        </section>

        <section>
          <h2 className="text-2xl font-semibold mb-4">Campaigns</h2>
          {loading ? (
            <div className="flex items-center justify-center py-12">
              <Loader2 className="h-8 w-8 animate-spin text-primary" />
              <span className="ml-2 text-muted-foreground">Loading campaigns...</span>
            </div>
          ) : error ? (
            <div className="text-center py-12">
              <p className="text-destructive mb-4">{error}</p>
              <Button onClick={loadPromotions} variant="outline">
                Try Again
              </Button>
            </div>
          ) : promotions.length === 0 ? (
            <div className="text-center py-12">
              <p className="text-muted-foreground mb-4">No campaigns found. Create your first campaign!</p>
              <Button onClick={() => {
                setEditingPromotion(null);
                setDialogOpen(true);
              }}>
                Create Campaign
              </Button>
            </div>
          ) : (
            <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-6">
              {promotions.map((promotion) => (
                <PromotionCard
                  key={promotion.id}
                  promotion={{
                    ...promotion,
                    status: getPromotionStatus(promotion)
                  }}
                  onEdit={(p) => {
                    setEditingPromotion(promotion);
                    setDialogOpen(true);
                  }}
                  onDelete={openDeleteDialog}
                />
              ))}
            </div>
          )}
        </section>
      </main>

      <PromotionDialog
        open={dialogOpen}
        onOpenChange={setDialogOpen}
        onSave={editingPromotion ? handleEditPromotion : handleCreatePromotion}
        promotion={editingPromotion}
      />

      <AlertDialog open={deleteDialogOpen} onOpenChange={setDeleteDialogOpen}>
        <AlertDialogContent>
          <AlertDialogHeader>
            <AlertDialogTitle>Delete Campaign</AlertDialogTitle>
            <AlertDialogDescription>
              Are you sure you want to delete this promotional campaign? This action cannot be undone.
            </AlertDialogDescription>
          </AlertDialogHeader>
          <AlertDialogFooter>
            <AlertDialogCancel>Cancel</AlertDialogCancel>
            <AlertDialogAction
              onClick={handleDeletePromotion}
              className="bg-destructive text-destructive-foreground hover:bg-destructive/90"
            >
              Delete
            </AlertDialogAction>
          </AlertDialogFooter>
        </AlertDialogContent>
      </AlertDialog>
    </div>
  );
};

export default Marketing;

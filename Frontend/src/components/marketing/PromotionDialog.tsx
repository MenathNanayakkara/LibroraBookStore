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
import { Input } from "@/components/ui/input";
import { Label } from "@/components/ui/label";
import { Textarea } from "@/components/ui/textarea";
import { BookSelector } from "./BookSelector";
import { Promotion } from "@/types/promotion";

interface PromotionDialogProps {
  open: boolean;
  onOpenChange: (open: boolean) => void;
  onSave: (promotion: Partial<Promotion>) => void;
  promotion?: Promotion | null;
}

export const PromotionDialog = ({
  open,
  onOpenChange,
  onSave,
  promotion,
}: PromotionDialogProps) => {
  const [formData, setFormData] = useState({
    title: "",
    description: "",
    discountPercent: 0,
    startDate: "",
    endDate: "",
    selectedBookIds: [] as number[],
  });

  const [errors, setErrors] = useState({
    discountPercent: "",
    startDate: "",
    endDate: "",
  });

  useEffect(() => {
    if (promotion) {
      setFormData({
        title: promotion.title,
        description: promotion.description,
        discountPercent: promotion.discountPercent,
        startDate: promotion.startDate,
        endDate: promotion.endDate,
        selectedBookIds: promotion.targetBooks ? JSON.parse(promotion.targetBooks) : [],
      });
    } else {
      setFormData({
        title: "",
        description: "",
        discountPercent: 0,
        startDate: "",
        endDate: "",
        selectedBookIds: [],
      });
    }
    // Clear errors when dialog opens
    setErrors({
      discountPercent: "",
      startDate: "",
      endDate: "",
    });
  }, [promotion, open]);

  const validateForm = () => {
    const newErrors = {
      discountPercent: "",
      startDate: "",
      endDate: "",
    };

    // Validate discount percentage
    if (formData.discountPercent <= 0) {
      newErrors.discountPercent = "Discount must be higher than 0%";
    }

    // Get today's date in YYYY-MM-DD format
    const today = new Date();
    today.setHours(0, 0, 0, 0); // Reset time to start of day
    const todayString = today.toISOString().split('T')[0];

    // Validate start date - allow today's date
    if (formData.startDate && formData.startDate < todayString) {
      newErrors.startDate = "Start date cannot be in the past";
    }

    // Validate end date
    if (formData.endDate && formData.endDate < todayString) {
      newErrors.endDate = "End date cannot be in the past";
    }

    // Validate end date is after start date
    if (formData.startDate && formData.endDate && formData.endDate <= formData.startDate) {
      newErrors.endDate = "End date must be after start date";
    }

    setErrors(newErrors);
    return !Object.values(newErrors).some(error => error !== "");
  };

  const handleSubmit = (e: React.FormEvent) => {
    e.preventDefault();

    if (validateForm()) {
      try {
        const promotionData = {
          title: formData.title,
          description: formData.description,
          discountPercent: formData.discountPercent,
          startDate: formData.startDate,
          endDate: formData.endDate,
          targetBooks: formData.selectedBookIds.length > 0
            ? JSON.stringify(formData.selectedBookIds)
            : null,
          createdBy: "admin"
        };
        onSave(promotionData);
        onOpenChange(false);
      } catch (error) {
        console.error('Error creating promotion:', error);
        // Don't close dialog on error
      }
    }
  };

  return (
    <Dialog open={open} onOpenChange={onOpenChange}>
      <DialogContent className="sm:max-w-[500px]">
        <form onSubmit={handleSubmit}>
          <DialogHeader>
            <DialogTitle>
              {promotion ? "Edit Promotion" : "Create New Promotion"}
            </DialogTitle>
            <DialogDescription>
              {promotion
                ? "Update the promotion details below."
                : "Fill in the details to create a new promotional campaign."}
            </DialogDescription>
          </DialogHeader>

          <div className="grid gap-4 py-4">
            <div className="space-y-2">
              <Label htmlFor="title">Campaign Title</Label>
              <Input
                id="title"
                value={formData.title}
                onChange={(e) =>
                  setFormData({ ...formData, title: e.target.value })
                }
                placeholder="Summer Sale 2025"
                required
              />
            </div>

            <div className="space-y-2">
              <Label htmlFor="description">Description</Label>
              <Textarea
                id="description"
                value={formData.description}
                onChange={(e) =>
                  setFormData({ ...formData, description: e.target.value })
                }
                placeholder="Describe your promotional campaign..."
                rows={3}
                required
              />
            </div>

            <div className="space-y-2">
              <Label htmlFor="discount">Discount Percentage</Label>
              <Input
                id="discount"
                type="number"
                min="1"
                max="100"
                value={formData.discountPercent}
                onChange={(e) =>
                  setFormData({
                    ...formData,
                    discountPercent: Number(e.target.value),
                  })
                }
                required
                className={errors.discountPercent ? "border-red-500" : ""}
              />
              {errors.discountPercent && (
                <p className="text-sm text-red-500">{errors.discountPercent}</p>
              )}
            </div>

            <div className="space-y-2">
              <Label>Target Books (Optional)</Label>
              <BookSelector
                selectedBooks={formData.selectedBookIds}
                onBooksChange={(bookIds) =>
                  setFormData({ ...formData, selectedBookIds: bookIds })
                }
                placeholder="Select specific books for this promotion..."
              />
              <p className="text-sm text-muted-foreground">
                Leave empty to apply promotion to all books, or select specific books for targeted promotion.
              </p>
            </div>

            <div className="grid grid-cols-2 gap-4">
              <div className="space-y-2">
                <Label htmlFor="startDate">Start Date</Label>
                <Input
                  id="startDate"
                  type="date"
                  min={new Date().toISOString().split('T')[0]}
                  value={formData.startDate}
                  onChange={(e) =>
                    setFormData({ ...formData, startDate: e.target.value })
                  }
                  required
                  className={errors.startDate ? "border-red-500" : ""}
                />
                {errors.startDate && (
                  <p className="text-sm text-red-500">{errors.startDate}</p>
                )}
              </div>

              <div className="space-y-2">
                <Label htmlFor="endDate">End Date</Label>
                <Input
                  id="endDate"
                  type="date"
                  min={formData.startDate || new Date().toISOString().split('T')[0]}
                  value={formData.endDate}
                  onChange={(e) =>
                    setFormData({ ...formData, endDate: e.target.value })
                  }
                  required
                  className={errors.endDate ? "border-red-500" : ""}
                />
                {errors.endDate && (
                  <p className="text-sm text-red-500">{errors.endDate}</p>
                )}
              </div>
            </div>
          </div>

          <DialogFooter>
            <Button
              type="button"
              variant="secondary"
              onClick={() => onOpenChange(false)}
            >
              Cancel
            </Button>
            <Button type="submit">
              {promotion ? "Update" : "Create"} Campaign
            </Button>
          </DialogFooter>
        </form>
      </DialogContent>
    </Dialog>
  );
};

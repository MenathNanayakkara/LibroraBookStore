import { useState, useEffect, useCallback } from 'react';
import { apiService } from '@/services/api';
import { Promotion } from '@/types/promotion';

interface PromotionCalculation {
  totalDiscount: number;
  applicablePromotions: Promotion[];
}

export const usePromotions = (bookIds: string[], bookPrices: Record<string, number>, bookQuantities?: Record<string, number>) => {
  const [promotionData, setPromotionData] = useState<PromotionCalculation>({
    totalDiscount: 0,
    applicablePromotions: []
  });
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState<string | null>(null);
  const [lastUpdateTime, setLastUpdateTime] = useState<number>(Date.now());

  useEffect(() => {
    if (bookIds.length === 0) {
      setPromotionData({
        totalDiscount: 0,
        applicablePromotions: []
      });
      return;
    }

    calculatePromotions();
  }, [bookIds.join(','), JSON.stringify(bookPrices), JSON.stringify(bookQuantities), lastUpdateTime]);

  // Listen for promotion updates from admin changes
  useEffect(() => {
    const handlePromotionUpdate = () => {
      console.log('🔄 Promotion update detected, recalculating...');
      setLastUpdateTime(Date.now());
    };

    // Listen for custom promotion update events
    window.addEventListener('promotionUpdated', handlePromotionUpdate);

    // Also poll for updates every 30 seconds as a fallback
    const pollInterval = setInterval(() => {
      if (bookIds.length > 0) {
        calculatePromotions();
      }
    }, 30000);

    return () => {
      window.removeEventListener('promotionUpdated', handlePromotionUpdate);
      clearInterval(pollInterval);
    };
  }, [bookIds.length]);

  const calculatePromotions = useCallback(async () => {
    try {
      setLoading(true);
      setError(null);

      // Get applicable promotions
      const applicablePromotions = await apiService.getApplicablePromotions({
        bookIds: bookIds.map(id => parseInt(id))
      });

      // Calculate total discount
      const quantities = bookQuantities || bookIds.reduce((acc, bookId) => {
        acc[bookId] = 1; // Default quantity if not provided
        return acc;
      }, {} as Record<string, number>);

      const discountResponse = await apiService.calculatePromotionDiscount({
        bookQuantities: quantities,
        bookPrices
      });

      console.log('Promotion calculation result:', {
        totalDiscount: discountResponse.totalDiscount,
        applicablePromotions: applicablePromotions,
        bookIds,
        bookPrices,
        bookQuantities: quantities
      });

      // NO FALLBACK: Only calculate discount from actual promotions
      let finalTotalDiscount = discountResponse.totalDiscount || 0;

      // If API returns 0 but we have active promotions, calculate directly from promotion data
      if (finalTotalDiscount === 0 && applicablePromotions.length > 0) {
        console.log('🔧 NO FALLBACK: API returned 0 discount but we have active promotions, calculating directly...');

        // Calculate discount for each book individually based on applicable promotions
        let calculatedDiscount = 0;

        Object.keys(quantities).forEach(bookId => {
          const quantity = quantities[bookId];
          const price = bookPrices[bookId] || 0;

          // Find the best promotion for this specific book
          const bestPromotion = applicablePromotions.find(promotion => {
            if (!promotion.targetBooks) {
              return true; // Applies to all books
            }

            try {
              const targetBookIds = JSON.parse(promotion.targetBooks);
              const bookIdNum = parseInt(bookId);
              return Array.isArray(targetBookIds) && targetBookIds.includes(bookIdNum);
            } catch (error) {
              console.log(`Error parsing target books for promotion "${promotion.title}": ${error}`);
              return false;
            }
          });

          if (bestPromotion && bestPromotion.discountPercent > 0) {
            const itemDiscount = price * (bestPromotion.discountPercent / 100);
            const totalItemDiscount = itemDiscount * quantity;
            calculatedDiscount += totalItemDiscount;
            console.log(`🔧 NO FALLBACK: Book ${bookId} - ${bestPromotion.discountPercent}% discount: ${price} x ${bestPromotion.discountPercent}% x ${quantity} = ${totalItemDiscount}`);
          }
        });

        finalTotalDiscount = calculatedDiscount;
        console.log(`🔧 NO FALLBACK: Total calculated discount: ${finalTotalDiscount}`);

      } else if (finalTotalDiscount === 0 && applicablePromotions.length === 0) {
        console.log('🔧 NO FALLBACK: No promotions found, applying 0% discount (no fallback)');
      }

      setPromotionData({
        totalDiscount: finalTotalDiscount,
        applicablePromotions: applicablePromotions || []
      });
    } catch (err) {
      console.error('Failed to calculate promotions:', err);
      setError('Failed to load promotion data');
      setPromotionData({
        totalDiscount: 0,
        applicablePromotions: []
      });
    } finally {
      setLoading(false);
    }
  }, [bookIds, bookPrices, bookQuantities]);

  const getBestPromotionForBook = (bookId: string): Promotion | null => {
    const bookIdNum = parseInt(bookId);
    const promotion = promotionData.applicablePromotions.find(promotion => {
      if (!promotion.targetBooks) {
        console.log(`Promotion "${promotion.title}" applies to all books (no target_books)`);
        return true; // Applies to all books
      }

      try {
        const targetBookIds = JSON.parse(promotion.targetBooks);
        const isApplicable = Array.isArray(targetBookIds) && targetBookIds.includes(bookIdNum);
        console.log(`Promotion "${promotion.title}" target books: ${promotion.targetBooks}, book ${bookIdNum} applicable: ${isApplicable}`);
        return isApplicable;
      } catch (error) {
        console.log(`Error parsing target books for promotion "${promotion.title}": ${error}, assuming applies to all books`);
        return true; // If parsing fails, assume it applies to all books
      }
    });

    if (promotion) {
      console.log(`Best promotion for book ${bookId}: ${promotion.title} (${promotion.discountPercent}% off)`);
    } else {
      console.log(`No promotion found for book ${bookId}`);
    }

    return promotion || null;
  };

  // Function to trigger promotion updates (can be called from admin components)
  const triggerPromotionUpdate = useCallback(() => {
    console.log('🔄 Manually triggering promotion update...');
    setLastUpdateTime(Date.now());
  }, []);

  return {
    ...promotionData,
    loading,
    error,
    getBestPromotionForBook,
    recalculate: calculatePromotions,
    triggerPromotionUpdate
  };
};

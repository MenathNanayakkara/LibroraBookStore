import { Button } from "@/components/ui/button";
import { ShoppingCart } from "lucide-react";
import { useCart } from "@/contexts/CartContext";
import { useNavigate } from "react-router-dom";

interface CartButtonProps {
  variant?: "default" | "destructive" | "outline" | "secondary" | "ghost" | "link";
  size?: "default" | "sm" | "lg" | "icon";
  className?: string;
}

export const CartButton: React.FC<CartButtonProps> = ({
  variant = "outline",
  size = "default",
  className = ""
}) => {
  const { getCartItemCount } = useCart();
  const navigate = useNavigate();
  const itemCount = getCartItemCount();

  const handleCartClick = () => {
    navigate("/cart");
  };

  return (
    <Button
      variant={variant}
      size={size}
      className={`gap-2 ${className}`}
      onClick={handleCartClick}
    >
      <ShoppingCart className="h-4 w-4" />
      <span>Cart</span>
      {itemCount > 0 && (
        <span className="bg-primary text-primary-foreground rounded-full px-2 py-1 text-xs font-semibold min-w-[20px] h-5 flex items-center justify-center">
          {itemCount}
        </span>
      )}
    </Button>
  );
};

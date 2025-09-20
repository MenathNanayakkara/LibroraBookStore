import React, { createContext, useContext, useState, useEffect, ReactNode } from 'react';
import { Book } from '@/types/common';

export interface CartItem {
  bookId: string;
  quantity: number;
  book?: Book; // Optional book details for display
}

export interface CartContextType {
  cartItems: CartItem[];
  addToCart: (bookId: string, book?: Book) => void;
  removeFromCart: (bookId: string) => void;
  updateQuantity: (bookId: string, quantity: number) => void;
  clearCart: () => void;
  getCartTotal: () => number;
  getCartItemCount: () => number;
  getCartItem: (bookId: string) => CartItem | undefined;
}

const CartContext = createContext<CartContextType | undefined>(undefined);

export const useCart = () => {
  const context = useContext(CartContext);
  if (!context) {
    throw new Error('useCart must be used within a CartProvider');
  }
  return context;
};

interface CartProviderProps {
  children: ReactNode;
}

export const CartProvider: React.FC<CartProviderProps> = ({ children }) => {
  const [cartItems, setCartItems] = useState<CartItem[]>([]);

  // Load cart from localStorage on mount
  useEffect(() => {
    const savedCart = localStorage.getItem('cart');
    if (savedCart) {
      try {
        setCartItems(JSON.parse(savedCart));
      } catch (error) {
        console.error('Failed to load cart from localStorage:', error);
      }
    }
  }, []);

  // Listen for localStorage changes (when cart is cleared externally)
  useEffect(() => {
    const handleStorageChange = (e: StorageEvent) => {
      if (e.key === 'cart') {
        if (e.newValue === null) {
          // Cart was cleared externally (e.g., on signout)
          setCartItems([]);
        } else if (e.newValue) {
          try {
            setCartItems(JSON.parse(e.newValue));
          } catch (error) {
            console.error('Failed to parse cart from storage event:', error);
          }
        }
      }
    };

    // Listen for storage events from other tabs/windows
    window.addEventListener('storage', handleStorageChange);

    // Also listen for custom events for same-tab changes
    const handleCustomStorageChange = (e: CustomEvent) => {
      if (e.detail.key === 'cart') {
        if (e.detail.newValue === null) {
          setCartItems([]);
        } else if (e.detail.newValue) {
          try {
            setCartItems(JSON.parse(e.detail.newValue));
          } catch (error) {
            console.error('Failed to parse cart from custom storage event:', error);
          }
        }
      }
    };

    window.addEventListener('localStorageChange', handleCustomStorageChange as EventListener);

    return () => {
      window.removeEventListener('storage', handleStorageChange);
      window.removeEventListener('localStorageChange', handleCustomStorageChange as EventListener);
    };
  }, []);

  // Save cart to localStorage whenever cart changes
  useEffect(() => {
    localStorage.setItem('cart', JSON.stringify(cartItems));
  }, [cartItems]);

  const addToCart = (bookId: string, book?: Book) => {
    try {
      setCartItems(prevItems => {
        const existingItem = prevItems.find(item => item.bookId === bookId);

        if (existingItem) {
          return prevItems.map(item =>
            item.bookId === bookId
              ? { ...item, quantity: item.quantity + 1, book: book || item.book }
              : item
          );
        } else {
          return [...prevItems, { bookId, quantity: 1, book }];
        }
      });
    } catch (error) {
      console.error('Error adding to cart:', error);
      throw error;
    }
  };

  const removeFromCart = (bookId: string) => {
    try {
      setCartItems(prevItems => prevItems.filter(item => item.bookId !== bookId));
    } catch (error) {
      console.error('Error removing from cart:', error);
      throw error;
    }
  };

  const updateQuantity = (bookId: string, quantity: number) => {
    try {
      if (quantity <= 0) {
        removeFromCart(bookId);
        return;
      }

      setCartItems(prevItems =>
        prevItems.map(item =>
          item.bookId === bookId ? { ...item, quantity } : item
        )
      );
    } catch (error) {
      console.error('Error updating quantity:', error);
      throw error;
    }
  };

  const clearCart = () => {
    try {
      setCartItems([]);
    } catch (error) {
      console.error('Error clearing cart:', error);
      throw error;
    }
  };

  const getCartTotal = () => {
    return cartItems.reduce((total, item) => {
      const price = item.book?.price || 0;
      return total + (price * item.quantity);
    }, 0);
  };

  const getCartItemCount = () => {
    return cartItems.reduce((count, item) => count + item.quantity, 0);
  };

  const getCartItem = (bookId: string) => {
    return cartItems.find(item => item.bookId === bookId);
  };

  const value: CartContextType = {
    cartItems,
    addToCart,
    removeFromCart,
    updateQuantity,
    clearCart,
    getCartTotal,
    getCartItemCount,
    getCartItem,
  };

  return (
    <CartContext.Provider value={value}>
      {children}
    </CartContext.Provider>
  );
};

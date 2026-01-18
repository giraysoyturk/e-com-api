import { createContext, useContext, useState, useEffect } from "react";

const CartContext = createContext(null);

export const useCart = () => {
  const context = useContext(CartContext);
  if (!context) {
    throw new Error("useCart must be used within CartProvider");
  }
  return context;
};

export const CartProvider = ({ children }) => {
  const [cart, setCart] = useState([]);
  const [currentUserId, setCurrentUserId] = useState(null);

  // Load cart for current user
  useEffect(() => {
    const user = localStorage.getItem("user");
    if (user) {
      try {
        const userData = JSON.parse(user);
        setCurrentUserId(userData.userId || userData.id);

        const cartKey = `cart_${userData.userId || userData.id}`;
        const savedCart = localStorage.getItem(cartKey);
        if (savedCart) {
          setCart(JSON.parse(savedCart));
        } else {
          setCart([]);
        }
      } catch (error) {
        console.error("Failed to load cart:", error);
        setCart([]);
      }
    } else {
      // No user logged in - use guest cart
      const guestCart = localStorage.getItem("cart_guest");
      if (guestCart) {
        try {
          setCart(JSON.parse(guestCart));
        } catch (error) {
          setCart([]);
        }
      } else {
        setCart([]);
      }
      setCurrentUserId(null);
    }
  }, []);

  // Listen for user changes from AuthContext
  useEffect(() => {
    const handleUserChange = (event) => {
      const userId = event.detail?.userId;
      switchUserCart(userId);
    };

    window.addEventListener("userChanged", handleUserChange);
    return () => window.removeEventListener("userChanged", handleUserChange);
  }, []);

  // Save cart whenever it changes
  useEffect(() => {
    const user = localStorage.getItem("user");
    if (user) {
      try {
        const userData = JSON.parse(user);
        const cartKey = `cart_${userData.userId || userData.id}`;
        localStorage.setItem(cartKey, JSON.stringify(cart));
      } catch (error) {
        console.error("Failed to save cart:", error);
      }
    } else {
      // Guest cart
      localStorage.setItem("cart_guest", JSON.stringify(cart));
    }
  }, [cart]);

  const addToCart = (product, quantity = 1) => {
    setCart((prevCart) => {
      const existingItem = prevCart.find((item) => item.id === product.id);

      if (existingItem) {
        return prevCart.map((item) =>
          item.id === product.id
            ? { ...item, quantity: item.quantity + quantity }
            : item,
        );
      }

      return [...prevCart, { ...product, quantity }];
    });
  };

  const removeFromCart = (productId) => {
    setCart((prevCart) => prevCart.filter((item) => item.id !== productId));
  };

  const updateQuantity = (productId, quantity) => {
    if (quantity <= 0) {
      removeFromCart(productId);
      return;
    }

    setCart((prevCart) =>
      prevCart.map((item) =>
        item.id === productId ? { ...item, quantity } : item,
      ),
    );
  };

  const clearCart = () => {
    setCart([]);
  };

  // Switch cart when user changes (login/logout)
  const switchUserCart = (userId) => {
    if (userId) {
      const cartKey = `cart_${userId}`;
      const savedCart = localStorage.getItem(cartKey);
      if (savedCart) {
        try {
          setCart(JSON.parse(savedCart));
        } catch (error) {
          setCart([]);
        }
      } else {
        setCart([]);
      }
      setCurrentUserId(userId);
    } else {
      // Switching to guest
      const guestCart = localStorage.getItem("cart_guest");
      if (guestCart) {
        try {
          setCart(JSON.parse(guestCart));
        } catch (error) {
          setCart([]);
        }
      } else {
        setCart([]);
      }
      setCurrentUserId(null);
    }
  };

  const getTotal = () => {
    return cart.reduce((total, item) => total + item.price * item.quantity, 0);
  };

  const getItemsCount = () => {
    return cart.reduce((count, item) => count + item.quantity, 0);
  };

  const value = {
    cart,
    addToCart,
    removeFromCart,
    updateQuantity,
    clearCart,
    switchUserCart,
    getTotal,
    getItemsCount,
  };

  return <CartContext.Provider value={value}>{children}</CartContext.Provider>;
};

import { Outlet, Link } from "react-router-dom";
import { useAuth } from "../context/AuthContext";
import { useCart } from "../context/CartContext";
import "./Layout.css";

export default function Layout() {
  const { user, logout, isAdmin } = useAuth();
  const { getItemsCount } = useCart();

  return (
    <div className="layout">
      <header className="header">
        <div className="container">
          <Link to="/" className="logo">
            <h1>🛒 E-Commerce Store</h1>
          </Link>

          <nav className="nav">
            <Link to="/products" className="nav-link">
              Products
            </Link>

            {user ? (
              <>
                <Link to="/orders" className="nav-link">
                  My Orders
                </Link>
                <Link to="/cart" className="nav-link cart-link">
                  Cart
                  {getItemsCount() > 0 && (
                    <span className="cart-badge">{getItemsCount()}</span>
                  )}
                </Link>
                {isAdmin() && (
                  <>
                    <Link to="/admin/products" className="nav-link">
                      Admin Products
                    </Link>
                    <Link to="/admin/users" className="nav-link">
                      Admin Users
                    </Link>
                  </>
                )}
                <Link to="/profile" className="nav-link">
                  Profile
                </Link>
                <button onClick={logout} className="btn btn-secondary">
                  Logout
                </button>
              </>
            ) : (
              <>
                <Link to="/login" className="btn btn-primary">
                  Login
                </Link>
                <Link to="/register" className="btn btn-secondary">
                  Register
                </Link>
              </>
            )}
          </nav>
        </div>
      </header>

      <main className="main">
        <Outlet />
      </main>

      <footer className="footer">
        <div className="container">
          <p>&copy; 2026 E-Commerce Store. All rights reserved.</p>
        </div>
      </footer>
    </div>
  );
}

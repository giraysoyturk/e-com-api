import { Link } from "react-router-dom";
import "./Home.css";

export default function Home() {
  return (
    <div className="container">
      <div className="hero">
        <h1 className="hero-title">Welcome to E-Commerce Store</h1>
        <p className="hero-subtitle">
          Discover amazing products at great prices
        </p>
        <div className="hero-actions">
          <Link to="/products" className="btn btn-primary btn-lg">
            Shop Now
          </Link>
          <Link to="/register" className="btn btn-outline btn-lg">
            Create Account
          </Link>
        </div>
      </div>

      <div className="features">
        <div className="feature-card">
          <div className="feature-icon">🚚</div>
          <h3>Fast Delivery</h3>
          <p>Quick and reliable shipping to your door</p>
        </div>
        <div className="feature-card">
          <div className="feature-icon">🔒</div>
          <h3>Secure Payment</h3>
          <p>Your transactions are safe and secure</p>
        </div>
        <div className="feature-card">
          <div className="feature-icon">💯</div>
          <h3>Quality Products</h3>
          <p>Only the best products for you</p>
        </div>
        <div className="feature-card">
          <div className="feature-icon">🎧</div>
          <h3>24/7 Support</h3>
          <p>We're here to help anytime</p>
        </div>
      </div>
    </div>
  );
}

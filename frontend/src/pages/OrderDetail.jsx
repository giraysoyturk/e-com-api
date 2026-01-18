import { useState, useEffect } from "react";
import { useParams, useNavigate } from "react-router-dom";
import { ordersAPI } from "../services/api";
import "./OrderDetail.css";

export default function OrderDetail() {
  const { id } = useParams();
  const navigate = useNavigate();
  const [order, setOrder] = useState(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");
  const [cancelling, setCancelling] = useState(false);

  useEffect(() => {
    fetchOrder();
  }, [id]);

  const fetchOrder = async () => {
    try {
      setLoading(true);
      const response = await ordersAPI.getById(id);
      setOrder(response.data.order);
      setError("");
    } catch (err) {
      setError("Failed to load order details");
      console.error(err);
    } finally {
      setLoading(false);
    }
  };

  const handleCancelOrder = async () => {
    if (!window.confirm("Are you sure you want to cancel this order?")) {
      return;
    }

    try {
      setCancelling(true);
      await ordersAPI.cancel(id);
      await fetchOrder();
      alert("Order cancelled successfully");
    } catch (err) {
      alert(err.response?.data?.error || "Failed to cancel order");
    } finally {
      setCancelling(false);
    }
  };

  if (loading) {
    return (
      <div className="container">
        <div className="loading">Loading order details...</div>
      </div>
    );
  }

  if (error || !order) {
    return (
      <div className="container">
        <div className="alert alert-error">{error || "Order not found"}</div>
        <button onClick={() => navigate("/orders")} className="btn btn-primary">
          Back to Orders
        </button>
      </div>
    );
  }

  const getStatusClass = (status) => {
    const statusClasses = {
      PENDING: "status-pending",
      CONFIRMED: "status-confirmed",
      PROCESSING: "status-processing",
      SHIPPED: "status-shipped",
      DELIVERED: "status-delivered",
      CANCELLED: "status-cancelled",
    };
    return statusClasses[status] || "status-default";
  };

  return (
    <div className="container">
      <button
        onClick={() => navigate("/orders")}
        className="btn btn-outline back-btn"
      >
        ← Back to Orders
      </button>

      <div className="order-detail">
        <div className="order-detail-header">
          <div>
            <h1 className="order-detail-title">
              Order #{order.id?.substring(0, 8)}
            </h1>
            <p className="order-detail-date">
              Placed on {new Date(order.createdAt).toLocaleString()}
            </p>
          </div>
          <span className={`order-status ${getStatusClass(order.status)}`}>
            {order.status}
          </span>
        </div>

        <div className="order-detail-grid">
          <div className="order-section">
            <h2 className="section-title">Order Items</h2>
            <div className="order-items-detail">
              {order.items?.map((item, index) => (
                <div key={index} className="order-item-detail">
                  <div className="item-info">
                    <h3>{item.productName || `Product ${item.productId}`}</h3>
                    <p className="item-quantity">Quantity: {item.quantity}</p>
                  </div>
                  <div className="item-price">
                    ${(item.price * item.quantity).toFixed(2)}
                  </div>
                </div>
              ))}
            </div>

            <div className="order-total-detail">
              <div className="total-row">
                <span>Subtotal:</span>
                <span>${order.totalAmount.toFixed(2)}</span>
              </div>
              <div className="total-row">
                <span>Shipping:</span>
                <span>$0.00</span>
              </div>
              <div className="total-row total-final">
                <span>Total:</span>
                <span>${order.totalAmount.toFixed(2)}</span>
              </div>
            </div>
          </div>

          <div className="order-section">
            <h2 className="section-title">Shipping Address</h2>
            <div className="address-info">
              <p>{order.shippingAddress?.street}</p>
              <p>
                {order.shippingAddress?.city}, {order.shippingAddress?.state}{" "}
                {order.shippingAddress?.zipCode}
              </p>
              <p>{order.shippingAddress?.country}</p>
            </div>

            <h2 className="section-title">Payment Method</h2>
            <div className="payment-info">
              <p>{order.paymentMethod?.replace("_", " ")}</p>
            </div>

            {order.status !== "CANCELLED" && order.status !== "DELIVERED" && (
              <button
                onClick={handleCancelOrder}
                disabled={cancelling}
                className="btn btn-danger btn-block"
              >
                {cancelling ? "Cancelling..." : "Cancel Order"}
              </button>
            )}
          </div>
        </div>
      </div>
    </div>
  );
}

import { useEffect, useState } from "react";
import { api } from "../api/client";
import EmailReveal from "./EmailReveal";

export default function OrdersPage({ user, setError, setMessage }) {
  const [orders, setOrders] = useState([]);
  const [loading, setLoading] = useState(true);
  const [updatingId, setUpdatingId] = useState(null);
  const wholesaler = user.role === "WHOLESALER";

  async function loadOrders() {
    setLoading(true);
    try {
      const result = await api("/orders/mine");
      setOrders(result.data || []);
      setError("");
    } catch (failure) {
      setError(failure.message);
    } finally {
      setLoading(false);
    }
  }

  useEffect(() => { loadOrders(); }, []);

  async function updateOrder(orderId, action) {
    setError("");
    setUpdatingId(orderId);
    try {
      const path = action === "CANCELLED"
        ? `/orders/${orderId}/cancel`
        : `/orders/${orderId}/status`;
      await api(path, {
        method: "PATCH",
        ...(action === "CANCELLED" ? {} : { body: JSON.stringify({ status: action }) }),
      });
      setMessage(action === "CANCELLED" ? "Order request cancelled." : `Order ${action.toLowerCase()}.`);
      await loadOrders();
    } catch (failure) {
      setError(failure.message);
    } finally {
      setUpdatingId(null);
    }
  }

  return (
    <section className={`role-page orders-page ${wholesaler ? "role-wholesaler" : "role-pharmacy_owner"}`}>
      <div className="role-page-heading">
        <p className="eyebrow dark">{wholesaler ? "SUPPLIER WORKSPACE" : "PHARMACY WORKSPACE"}</p>
        <h1>{wholesaler ? "Incoming order requests" : "My medicine orders"}</h1>
        <p>{wholesaler ? "Review pharmacy requests and respond to each one." : "Track supplier responses to your medicine requests."}</p>
      </div>
      {loading ? <div className="empty-state">Loading orders…</div> : orders.length === 0 ? (
        <div className="empty-state">{wholesaler ? "No pharmacies have sent order requests yet." : "You have not placed an order yet. Browse medicines to get started."}</div>
      ) : (
        <div className="orders-list">
          {orders.map((order) => (
            <article className="order-card" key={order.id}>
              <div className="order-card-heading">
                <div>
                  <p className="eyebrow dark">ORDER #{order.id}</p>
                  <h2>{order.genericName}{order.strength ? ` · ${order.strength}` : ""}</h2>
                  <p>{order.brandName || "Generic product"} · Requested {order.quantity} {order.unit}</p>
                </div>
                <span className={`order-status status-${order.status.toLowerCase()}`}>{order.status}</span>
              </div>
              <div className="order-meta">
                <span><small>{wholesaler ? "Requested by" : "Supplier"}</small><strong>{wholesaler ? `${order.pharmacyContactName} · ${order.pharmacyName}` : order.wholesalerName}</strong></span>
                <span><small>Indicative unit price</small><strong>{order.currency} {order.unitPrice}</strong></span>
                <span><small>Requested</small><strong>{new Date(order.createdAt).toLocaleDateString()}</strong></span>
              </div>
              {order.notes && <p className="order-customer-note">“{order.notes}”</p>}
              <div className="order-contact">
                {order.status === "ACCEPTED" ? (wholesaler ? <>
                  {order.pharmacyEmail && <EmailReveal email={order.pharmacyEmail} label="Show pharmacy email" />}
                  {order.pharmacyPhone && <a href={`tel:${order.pharmacyPhone}`}>Call {order.pharmacyPhone}</a>}
                </> : <>
                  {order.wholesalerEmail && <EmailReveal email={order.wholesalerEmail} label="Show supplier email" />}
                  {order.wholesalerPhone && <a href={`tel:${order.wholesalerPhone}`}>Call {order.wholesalerPhone}</a>}
                </>) : <span className="contact-pending">{order.status === "PENDING" ? (wholesaler ? "Pharmacy contact details appear after you accept this request." : "Supplier contact details appear after the wholesaler accepts this request.") : "Contact details are shared only for accepted requests."}</span>}
              </div>
              {order.status === "PENDING" && (
                <div className="order-actions">
                  {wholesaler ? <>
                    <button type="button" disabled={updatingId !== null} onClick={() => updateOrder(order.id, "ACCEPTED")}>{updatingId === order.id ? "Saving…" : "Accept request"}</button>
                    <button type="button" className="danger-button" disabled={updatingId !== null} onClick={() => updateOrder(order.id, "REJECTED")}>Decline</button>
                  </> : <button type="button" className="secondary-button" disabled={updatingId !== null} onClick={() => updateOrder(order.id, "CANCELLED")}>{updatingId === order.id ? "Cancelling…" : "Cancel request"}</button>}
                </div>
              )}
            </article>
          ))}
        </div>
      )}
    </section>
  );
}

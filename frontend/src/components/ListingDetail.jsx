import { useState } from "react";
import { api } from "../api/client";

export default function ListingDetail({ listing, user, onBack, onOrderComplete, setError, setMessage }) {
  const [quantity, setQuantity] = useState("1");
  const [notes, setNotes] = useState("");
  const [sending, setSending] = useState(false);

  async function placeOrder(event) {
    event.preventDefault();
    setSending(true);
    setError("");
    try {
      await api("/orders", {
        method: "POST",
        body: JSON.stringify({ listingId: listing.id, quantity: Number(quantity), notes }),
      });
      setMessage("Order request sent. The supplier will respond to your request.");
      onOrderComplete();
    } catch (failure) {
      setError(failure.message);
    } finally {
      setSending(false);
    }
  }

  return (
    <section className="detail-shell">
      <button className="text-button" type="button" onClick={onBack}>← Back to results</button>
      <article className="detail-card">
        <p className="eyebrow dark">MEDICINE LISTING</p>
        <h2>{listing.genericName}</h2>
        <p className="muted">{listing.brandName || "Brand not specified"} · {listing.strength || "Strength not specified"} · {listing.dosageForm || "Dosage form not specified"}</p>
        <div className="detail-grid">
          <div><span>Available quantity</span><strong>{listing.quantity} {listing.unit}</strong></div>
          <div><span>Indicative price</span><strong>{listing.currency} {listing.price}</strong></div>
          <div><span>Expiry date</span><strong>{listing.expiryDate}</strong></div>
          <div><span>Last updated</span><strong>{listing.updatedAt ? listing.updatedAt.slice(0, 10) : "Recently"}</strong></div>
        </div>
        <p>{listing.description || "No additional description supplied."}</p>
        <aside>
          <strong>{listing.companyName}</strong>
          <p>Place an order request to see the supplier’s contact details after they accept.</p>
        </aside>
        {user?.role === "PHARMACY_OWNER" ? (
          <form className="order-request-form" onSubmit={placeOrder}>
            <div>
              <p className="eyebrow dark">SEND A REQUEST</p>
              <h3>Request this medicine</h3>
              <p>Choose the quantity you need and send your request to the supplier.</p>
            </div>
            <label>Quantity ({listing.unit})<input type="number" min="0.01" max={listing.quantity} step="0.01" value={quantity} onChange={(event) => setQuantity(event.target.value)} required /></label>
            <label>Note to supplier<textarea value={notes} onChange={(event) => setNotes(event.target.value)} maxLength={2000} placeholder="Optional details for the supplier" /></label>
            <button type="submit" disabled={sending}>{sending ? "Sending…" : "Send order request"}</button>
          </form>
        ) : user?.role !== "WHOLESALER" && (
          <div className="order-login-prompt">Log in as a pharmacy owner to send this supplier an order request.</div>
        )}
      </article>
    </section>
  );
}

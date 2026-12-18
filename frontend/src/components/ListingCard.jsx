export default function ListingCard({ listing, onView }) {
  return (
    <article className="listing-card">
      <div className="listing-status">Active</div>
      <h3>{listing.genericName}</h3>
      <p>{listing.brandName || "Brand not specified"} · {listing.strength || "Strength not specified"}</p>
      <div className="listing-facts">
        <span><strong>{listing.quantity}</strong> {listing.unit}</span>
        <span><strong>{listing.currency} {listing.price}</strong></span>
      </div>
      <button type="button" onClick={() => onView(listing.id)}>View listing</button>
    </article>
  );
}

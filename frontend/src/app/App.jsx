import { useEffect, useState } from "react";
import { api } from "../api/client";
import AuthPanel from "../components/AuthPanel";
import ListingCard from "../components/ListingCard";
import ListingDetail from "../components/ListingDetail";
import OrdersPage from "../components/OrdersPage";
import Notice from "../components/Notice";
import SettingsPage from "../components/SettingsPage";
import SiteHeader from "../components/SiteHeader";

function App() {
  const [view, setView] = useState("discover");
  const [user, setUser] = useState(null);
  const [listings, setListings] = useState([]);
  const [selectedListing, setSelectedListing] = useState(null);
  const [search, setSearch] = useState("");
  const [filters, setFilters] = useState({ strength: "", dosageForm: "", location: "" });
  const [page, setPage] = useState(1);
  const [pages, setPages] = useState(0);
  const [loading, setLoading] = useState(false);
  const [message, setMessage] = useState("");
  const [error, setError] = useState("");

  useEffect(() => {
    loadListings();
    api("/users/me")
      .then((body) => setUser(body.data))
      .catch(() => setUser(null));
  }, []);

  async function loadListings(value = search, nextPage = 1, nextFilters = filters) {
    setError("");
    setLoading(true);
    try {
      const params = new URLSearchParams({ page: String(nextPage), size: "12" });
      if (value.trim()) params.set("search", value.trim());
      Object.entries(nextFilters).forEach(([key, filter]) => {
        if (filter.trim()) params.set(key, filter.trim());
      });
      const body = await api(`/listings?${params.toString()}`);
      setListings(body.data || []);
      setPage(body.meta?.page || nextPage);
      setPages(body.meta?.totalPages || 0);
    } catch (failure) {
      setError(failure.message);
    } finally {
      setLoading(false);
    }
  }

  async function openListing(id) {
    setError("");
    try {
      const body = await api(`/listings/${id}`);
      setSelectedListing(body.data);
      setView("detail");
    } catch (failure) {
      setError(failure.message);
    }
  }

  async function logout() {
    try {
      await api("/auth/logout", { method: "POST", body: "{}" });
      setUser(null);
      setView("discover");
      setMessage("You have been logged out.");
    } catch (failure) {
      setError(failure.message);
    }
  }

  return (
    <main className={`app-shell ${user ? `role-${user.role.toLowerCase()}` : "role-guest"}`}>
      <SiteHeader user={user} activeView={view} onNavigate={setView} onLogout={logout} />
      <Notice error={error} message={message} />

      {view === "discover" && (
        <>
          <section className="hero">
            <div>
              <p className="eyebrow">WHOLESALE MEDICINE DISCOVERY</p>
              <h1>{user?.role === "PHARMACY_OWNER" ? "Your medicine sourcing desk." : "Find medicines. Connect directly."}</h1>
              <p>{user?.role === "PHARMACY_OWNER" ? "Explore approved suppliers, send order requests, and track their replies." : "Search active medicine listings published by approved pharmaceutical wholesalers."}</p>
              <form className="search" onSubmit={(event) => {
                event.preventDefault();
                loadListings(search, 1);
              }}>
                <label htmlFor="medicine-search">Medicine name</label>
                <input
                  id="medicine-search"
                  value={search}
                  onChange={(event) => setSearch(event.target.value)}
                  placeholder="Try Paracetamol"
                />
                <button type="submit">Search</button>
              </form>
              <form className="filter-row" onSubmit={(event) => {
                event.preventDefault();
                loadListings(search, 1);
              }}>
                <input aria-label="Strength" placeholder="Strength (e.g. 500 mg)" value={filters.strength} onChange={(event) => setFilters({ ...filters, strength: event.target.value })} />
                <input aria-label="Dosage form" placeholder="Dosage form" value={filters.dosageForm} onChange={(event) => setFilters({ ...filters, dosageForm: event.target.value })} />
                <input aria-label="Supplier location" placeholder="Supplier location" value={filters.location} onChange={(event) => setFilters({ ...filters, location: event.target.value })} />
                <button type="submit">Apply filters</button>
              </form>
            </div>
          </section>

          <section className="content">
            <div className="section-heading">
              <div>
                <p className="eyebrow dark">AVAILABLE LISTINGS</p>
                <h2>Active medicines</h2>
              </div>
              <span>{loading ? "Loading listings…" : `${listings.length} result(s)`}</span>
            </div>

            {loading ? <div className="empty-state">Finding available medicines…</div> : listings.length === 0 ? (
              <div className="empty-state">No active listings match this search.</div>
            ) : (
              <div className="listing-grid">
                {listings.map((listing) => <ListingCard key={listing.id} listing={listing} onView={openListing} />)}
              </div>
            )}
            {pages > 1 && <div className="pagination"><button disabled={page <= 1 || loading} onClick={() => loadListings(search, page - 1)}>Previous</button><span>Page {page} of {pages}</span><button disabled={page >= pages || loading} onClick={() => loadListings(search, page + 1)}>Next</button></div>}
          </section>
        </>
      )}

      {view === "login" && (
        <AuthPanel
          title="Log in"
          mode="login"
          setView={setView}
          setUser={setUser}
          setMessage={setMessage}
          setError={setError}
        />
      )}

      {view === "register" && (
        <AuthPanel
          title="Create account"
          mode="register"
          setView={setView}
          setUser={setUser}
          setMessage={setMessage}
          setError={setError}
        />
      )}

      {view === "detail" && selectedListing && (
        <ListingDetail
          listing={selectedListing}
          user={user}
          onBack={() => setView("discover")}
          onOrderComplete={() => setView("orders")}
          setError={setError}
          setMessage={setMessage}
        />
      )}

      {view === "orders" && user && (user.role === "PHARMACY_OWNER" || user.role === "WHOLESALER") && (
        <OrdersPage user={user} setError={setError} setMessage={setMessage} />
      )}

      {view === "settings" && user && (
        <SettingsPage user={user} setUser={setUser} setError={setError} setMessage={setMessage} />
      )}

      {view === "dashboard" && user && (
        <WholesalerDashboard
          user={user}
          setUser={setUser}
          setView={setView}
          setError={setError}
          setMessage={setMessage}
        />
      )}

      {view === "admin" && user?.role === "ADMINISTRATOR" && (
        <AdminDashboard setError={setError} setMessage={setMessage} />
      )}

      <footer>
        <span>PharmaConnect</span>
      </footer>
    </main>
  );
}

function WholesalerDashboard({ user, setUser, setView, setError, setMessage }) {
  const [listings, setListings] = useState([]);
  const [incomingOrders, setIncomingOrders] = useState([]);
  const [editingId, setEditingId] = useState(null);
  const [form, setForm] = useState({
    genericName: "",
    brandName: "",
    strength: "",
    dosageForm: "",
    manufacturer: "",
    quantity: "",
    unit: "boxes",
    price: "",
    currency: "ETB",
    expiryDate: "",
    description: "",
  });

  async function load() {
    try {
      const listingBody = await api("/listings/mine");
      setListings(listingBody.data || []);
    } catch (failure) {
      setError(failure.message);
      return;
    }
    try {
      const orderBody = await api("/orders/mine");
      setIncomingOrders(orderBody.data || []);
    } catch (failure) {
      setError(failure.message);
    }
  }

  useEffect(() => {
    if (user.status === "ACTIVE") load();
  }, [user.status]);

  async function refreshStatus() {
    try {
      const body = await api("/users/me");
      setUser(body.data);
      setMessage(`Account status: ${body.data.status}`);
      setError("");
    } catch (failure) {
      setError(failure.message);
    }
  }

  function update(event) {
    setForm({ ...form, [event.target.name]: event.target.value });
  }

  async function createListing(event) {
    event.preventDefault();
    setError("");
    try {
      const payload = {
        ...form,
        quantity: Number(form.quantity),
        price: Number(form.price),
        ...(editingId ? { status: listings.find((item) => item.id === editingId)?.status || "ACTIVE" } : {}),
      };
      await api(editingId ? `/listings/${editingId}` : "/listings", {
        method: editingId ? "PUT" : "POST",
        body: JSON.stringify(payload),
      });
      setMessage(editingId ? "Listing updated successfully." : "Listing created successfully.");
      setEditingId(null);
      setForm({ ...form, genericName: "", brandName: "", quantity: "", price: "", description: "" });
      load();
    } catch (failure) {
      setError(failure.message);
    }
  }

  function editListing(listing) {
    setEditingId(listing.id);
    setForm({ genericName: listing.genericName || "", brandName: listing.brandName || "", strength: listing.strength || "", dosageForm: listing.dosageForm || "", manufacturer: listing.manufacturer || "", quantity: String(listing.quantity), unit: listing.unit || "boxes", price: String(listing.price), currency: listing.currency || "ETB", expiryDate: listing.expiryDate || "", description: listing.description || "" });
    window.scrollTo({ top: 0, behavior: "smooth" });
  }

  async function changeListingStatus(listing, status) {
    try {
      await api(`/listings/${listing.id}/status`, { method: "PATCH", body: JSON.stringify({ status }) });
      setMessage(`Listing marked ${status.toLowerCase()}.`);
      await load();
    } catch (failure) { setError(failure.message); }
  }

  async function removeListing(listing) {
    if (!window.confirm(`Delete ${listing.genericName} listing?`)) return;
    try {
      await api(`/listings/${listing.id}`, { method: "DELETE" });
      setMessage("Listing deleted.");
      await load();
    } catch (failure) { setError(failure.message); }
  }

  return (
    <section className="dashboard">
      <div className="dashboard-heading">
        <div>
          <p className="eyebrow dark">WHOLESALER DASHBOARD</p>
          <h2>{user.fullName}</h2>
        </div>
        <button type="button" className="dashboard-quick-link" onClick={() => setView("orders")}>View order requests</button>
      </div>

      {user.status === "ACTIVE" && <div className="dashboard-metrics">
        <article><span>Active listings</span><strong>{listings.filter((item) => item.status === "ACTIVE").length}</strong></article>
        <article><span>Other listings</span><strong>{listings.filter((item) => item.status !== "ACTIVE").length}</strong></article>
        <article><span>Requests to review</span><strong>{incomingOrders.filter((item) => item.status === "PENDING").length}</strong></article>
      </div>}

      {user.status !== "ACTIVE" ? (
        <div className="review-state">
          <h3>Application status: {user.status}</h3>
          <p>
            Listing tools are available after an administrator approves your
            wholesaler account.
          </p>
          <button type="button" onClick={refreshStatus}>Refresh application status</button>
        </div>
      ) : (
      <div className="dashboard-grid">
        <form className="listing-form" onSubmit={createListing}>
          <h3>{editingId ? "Edit listing" : "Create listing"}</h3>
          <label>Generic name<input name="genericName" value={form.genericName} onChange={update} required /></label>
          <label>Brand name<input name="brandName" value={form.brandName} onChange={update} /></label>
          <label>Strength<input name="strength" value={form.strength} onChange={update} placeholder="500 mg" /></label>
          <label>Dosage form<input name="dosageForm" value={form.dosageForm} onChange={update} placeholder="Tablet" /></label>
          <label>Manufacturer<input name="manufacturer" value={form.manufacturer} onChange={update} /></label>
          <div className="form-row">
            <label>Quantity<input type="number" name="quantity" value={form.quantity} onChange={update} min="0.01" step="0.01" required /></label>
            <label>Unit<input name="unit" value={form.unit} onChange={update} required /></label>
          </div>
          <div className="form-row">
            <label>Price<input type="number" name="price" value={form.price} onChange={update} min="0" step="0.01" required /></label>
            <label>Currency<input name="currency" value={form.currency} onChange={update} maxLength="3" required /></label>
          </div>
          <label>Expiry date<input type="date" name="expiryDate" value={form.expiryDate} onChange={update} required /></label>
          <label>Description<textarea name="description" value={form.description} onChange={update} /></label>
          <button type="submit">{editingId ? "Save changes" : "Publish listing"}</button>
          {editingId && <button type="button" className="secondary-button" onClick={() => { setEditingId(null); setForm({ ...form, genericName: "", brandName: "", quantity: "", price: "", description: "" }); }}>Cancel edit</button>}
        </form>

        <div className="owned-listings">
          <div className="panel-heading"><h3>My listings</h3><span>{listings.length} total</span></div>
          {listings.length === 0 ? (
            <div className="empty-state">No listings yet.</div>
          ) : listings.map((listing) => (
            <article className="owned-card" key={listing.id}>
              <div>
                <strong>{listing.genericName}</strong>
                <p>{listing.quantity} {listing.unit} · {listing.currency} {listing.price}</p>
              </div>
              <span>{listing.status}</span>
              <div className="owned-actions">
                <button type="button" onClick={() => editListing(listing)}>Edit</button>
                {listing.status === "ACTIVE" ? <button type="button" onClick={() => changeListingStatus(listing, "UNAVAILABLE")}>Mark unavailable</button> : <button type="button" onClick={() => changeListingStatus(listing, "ACTIVE")}>Reactivate</button>}
                <button type="button" className="danger-button" onClick={() => removeListing(listing)}>Delete</button>
              </div>
            </article>
          ))}
        </div>
      </div>
      )}

      {user.status === "ACTIVE" && incomingOrders.some((item) => item.status === "PENDING") && (
        <section className="dashboard-inbox">
          <div className="panel-heading"><div><p className="eyebrow dark">INBOX</p><h3>New pharmacy requests</h3></div><button type="button" className="text-button" onClick={() => setView("orders")}>Open inbox →</button></div>
          {incomingOrders.filter((item) => item.status === "PENDING").slice(0, 3).map((order) => (
            <div className="inbox-row" key={order.id}><strong>{order.pharmacyContactName} · {order.pharmacyName}</strong><span>{order.genericName} · {order.quantity} {order.unit}</span><span className="order-status status-pending">PENDING</span></div>
          ))}
        </section>
      )}
    </section>
  );
}

function AdminDashboard({ setError, setMessage }) {
  const [applications, setApplications] = useState([]);
  const [accounts, setAccounts] = useState([]);
  const [users, setUsers] = useState([]);
  const [notes, setNotes] = useState({});
  const [blockReasons, setBlockReasons] = useState({});
  const [userRoleFilter, setUserRoleFilter] = useState("ALL");
  const [userSearch, setUserSearch] = useState("");

  async function loadDashboard() {
    try {
      const [pending, all, userList] = await Promise.all([
        api("/admin/wholesalers/pending"),
        api("/admin/wholesalers"),
        api("/admin/users"),
      ]);
      setApplications(pending.data || []);
      setAccounts(all.data || []);
      setUsers(userList.data || []);
      setError("");
    } catch (failure) {
      setError(failure.message);
    }
  }

  useEffect(() => { loadDashboard(); }, []);

  async function decide(id, status) {
    setError("");
    setMessage("");
    try {
      await api(`/admin/wholesalers/${id}/verification`, {
        method: "PATCH",
        body: JSON.stringify({ status, notes: notes[id] || "" }),
      });
      setMessage(`Wholesaler ${status.toLowerCase()}.`);
      await loadDashboard();
    } catch (failure) {
      setError(failure.message);
    }
  }

  async function moderateUser(account, blocked) {
    setError("");
    setMessage("");
    try {
      await api(`/admin/users/${account.id}/status`, {
        method: "PATCH",
        body: JSON.stringify({ blocked, reason: blockReasons[account.id] || "" }),
      });
      setMessage(`${account.fullName}'s account ${blocked ? "blocked" : "restored"}.`);
      await loadDashboard();
    } catch (failure) {
      setError(failure.message);
    }
  }

  const visibleUsers = users.filter((account) => {
    const matchesRole = userRoleFilter === "ALL" || account.role === userRoleFilter;
    const searchText = `${account.fullName} ${account.email} ${account.phone || ""}`.toLowerCase();
    return matchesRole && searchText.includes(userSearch.trim().toLowerCase());
  });

  return (
    <section className="dashboard">
      <div className="dashboard-heading">
        <div>
          <p className="eyebrow dark">ADMIN CONTROL CENTER</p>
          <h2>Good day, administrator</h2>
        </div>
        <button type="button" className="dashboard-quick-link" onClick={loadDashboard}>Refresh overview</button>
      </div>
      <div className="dashboard-metrics admin-metrics">
        <article><span>Awaiting review</span><strong>{applications.length}</strong></article>
        <article><span>Approved suppliers</span><strong>{accounts.filter((item) => item.verificationStatus === "APPROVED").length}</strong></article>
        <article><span>Suspended accounts</span><strong>{users.filter((item) => item.status === "SUSPENDED").length}</strong></article>
        <article><span>Total suppliers</span><strong>{accounts.length}</strong></article>
      </div>
      <div className="dashboard-section-heading">
        <div><p className="eyebrow dark">ACTION REQUIRED</p><h3>Wholesaler applications</h3></div>
        <span>{applications.length} pending</span>
      </div>
      {applications.length === 0 ? (
        <div className="empty-state">No wholesaler applications are waiting for review.</div>
      ) : applications.map((application) => (
        <article className="application-card" key={application.id}>
          <div className="application-details">
            <h3>{application.companyName}</h3>
            <p>{application.fullName} · {application.email}</p>
            <p>{application.phone || "No phone"} · {application.address || "No address"}</p>
            <p>License: {application.licenseNumber || "Not provided"}</p>
          </div>
          <label>
            Review note (required to reject/suspend)
            <textarea
              value={notes[application.id] || ""}
              onChange={(event) => setNotes({ ...notes, [application.id]: event.target.value })}
              maxLength={2000}
            />
          </label>
          <div className="application-actions">
            <button type="button" onClick={() => decide(application.id, "APPROVED")}>Approve</button>
            <button type="button" className="reject" disabled={!notes[application.id]?.trim()} onClick={() => decide(application.id, "REJECTED")}>Reject</button>
          </div>
        </article>
      ))}

      <section className="admin-account-management">
        <div className="dashboard-section-heading"><div><p className="eyebrow dark">ACCOUNT MANAGEMENT</p><h3>Supplier accounts</h3></div><span>{accounts.length} total</span></div>
        {accounts.length === 0 ? <div className="empty-state">No supplier accounts found.</div> : accounts.map((account) => (
          <article className="supplier-account-card" key={account.id}>
            <div className="application-details">
              <h4>{account.companyName}</h4>
              <p>{account.fullName} · {account.email}</p>
              <p>{account.phone || "No phone"} · {account.address || "No address"}</p>
            </div>
            <span className={`order-status status-${account.verificationStatus.toLowerCase()}`}>{account.verificationStatus}</span>
            {account.verificationStatus === "APPROVED" ? <div className="account-action">
              <textarea aria-label={`Reason to suspend ${account.companyName}`} value={notes[account.id] || ""} onChange={(event) => setNotes({ ...notes, [account.id]: event.target.value })} maxLength={2000} placeholder="Reason required to suspend" />
              <button type="button" className="danger-button" disabled={!notes[account.id]?.trim()} onClick={() => decide(account.id, "SUSPENDED")}>Suspend supplier</button>
            </div> : account.verificationStatus === "SUSPENDED" || account.verificationStatus === "REJECTED" ? (
              <button type="button" onClick={() => decide(account.id, "APPROVED")}>Restore access</button>
            ) : <span>Application is awaiting review.</span>}
          </article>
        ))}
      </section>

      <section className="admin-account-management admin-user-management">
        <div className="dashboard-section-heading">
          <div><p className="eyebrow dark">USER MANAGEMENT</p><h3>Pharmacy and wholesaler accounts</h3></div>
          <span>{users.length} users</span>
        </div>
        <div className="admin-user-tools">
          <input aria-label="Search user accounts" value={userSearch} onChange={(event) => setUserSearch(event.target.value)} placeholder="Search by name, email, or phone" />
          <select aria-label="Filter users by role" value={userRoleFilter} onChange={(event) => setUserRoleFilter(event.target.value)}>
            <option value="ALL">All roles</option>
            <option value="PHARMACY_OWNER">Pharmacy owners</option>
            <option value="WHOLESALER">Wholesalers</option>
          </select>
        </div>
        {visibleUsers.length === 0 ? <div className="empty-state">No user accounts match this filter.</div> : visibleUsers.map((account) => (
          <article className="admin-user-card" key={account.id}>
            <div className="admin-user-identity">
              <span className="profile-avatar">{account.fullName?.trim()?.charAt(0)?.toUpperCase() || "U"}</span>
              <div><h4>{account.fullName}</h4><p>{account.email}{account.phone ? ` · ${account.phone}` : ""}</p><small>{account.role === "PHARMACY_OWNER" ? "Pharmacy owner" : "Wholesaler"} · Joined {account.createdAt ? new Date(account.createdAt).toLocaleDateString() : "—"}</small></div>
            </div>
            <span className={`order-status status-${account.status.toLowerCase()}`}>{account.status}</span>
            {account.status === "SUSPENDED" ? (
              <button type="button" onClick={() => moderateUser(account, false)}>Restore account</button>
            ) : account.status === "ACTIVE" || account.status === "PENDING" ? (
              <div className="account-action">
                <textarea aria-label={`Reason to block ${account.fullName}`} value={blockReasons[account.id] || ""} onChange={(event) => setBlockReasons({ ...blockReasons, [account.id]: event.target.value })} maxLength={2000} placeholder="Reason required to block" />
                <button type="button" className="danger-button" disabled={!blockReasons[account.id]?.trim()} onClick={() => moderateUser(account, true)}>Block account</button>
              </div>
            ) : <span className="admin-user-locked">Access is already restricted</span>}
          </article>
        ))}
      </section>
    </section>
  );
}

export default App;

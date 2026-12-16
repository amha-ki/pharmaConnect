import { useEffect, useState } from "react";

const API_URL = import.meta.env.VITE_API_URL || "http://localhost:8080/api/v1";

async function api(path, options = {}) {
  const response = await fetch(`${API_URL}${path}`, {
    ...options,
    credentials: "include",
    headers: {
      "Content-Type": "application/json",
      ...options.headers,
    },
  });
  const body = await response.json().catch(() => ({}));
  if (!response.ok) {
    throw new Error(body.message || "Request failed");
  }
  return body;
}

function App() {
  const [view, setView] = useState("discover");
  const [user, setUser] = useState(null);
  const [health, setHealth] = useState(null);
  const [listings, setListings] = useState([]);
  const [selectedListing, setSelectedListing] = useState(null);
  const [search, setSearch] = useState("");
  const [message, setMessage] = useState("");
  const [error, setError] = useState("");

  useEffect(() => {
    api("/health").then(setHealth).catch(() => setHealth({
      success: false,
      message: "API is not reachable",
    }));
    api("/listings").then((body) => setListings(body.data || []))
      .catch((failure) => setError(failure.message));
    api("/users/me")
      .then((body) => setUser(body.data))
      .catch(() => setUser(null));
  }, []);

  async function loadListings(value = "") {
    setError("");
    try {
      const query = value ? `?search=${encodeURIComponent(value)}` : "";
      const body = await api(`/listings${query}`);
      setListings(body.data || []);
    } catch (failure) {
      setError(failure.message);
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
    <main>
      <header className="topbar">
        <button className="brand" type="button" onClick={() => setView("discover")}>
          <span className="brand-mark">P+</span>
          <span>PharmaConnect</span>
        </button>
        <nav aria-label="Main navigation">
          <button type="button" onClick={() => setView("discover")}>Discover</button>
          {user ? (
            <>
              {user.role === "WHOLESALER" ? (
                <button type="button" onClick={() => setView("dashboard")}>My listings</button>
              ) : null}
              {user.role === "ADMINISTRATOR" ? (
                <button type="button" onClick={() => setView("admin")}>Admin review</button>
              ) : null}
              <button type="button" onClick={logout}>Log out</button>
            </>
          ) : (
            <>
              <button type="button" onClick={() => setView("login")}>Log in</button>
              <button className="nav-register" type="button" onClick={() => setView("register")}>Register</button>
            </>
          )}
        </nav>
      </header>

      {(message || error) && (
        <div className={error ? "notice error" : "notice"} role="status">
          {error || message}
        </div>
      )}

      {view === "discover" && (
        <>
          <section className="hero">
            <div>
              <p className="eyebrow">WHOLSALE MEDICINE DISCOVERY</p>
              <h1>Find medicines. Connect directly.</h1>
              <p>Search active medicine listings published by approved pharmaceutical wholesalers.</p>
              <form className="search" onSubmit={(event) => {
                event.preventDefault();
                loadListings(search);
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
            </div>
          </section>

          <section className="content">
            <div className="section-heading">
              <div>
                <p className="eyebrow dark">AVAILABLE LISTINGS</p>
                <h2>Active medicines</h2>
              </div>
              <span>{listings.length} result(s)</span>
            </div>

            {listings.length === 0 ? (
              <div className="empty-state">No active listings match this search.</div>
            ) : (
              <div className="listing-grid">
                {listings.map((listing) => (
                  <article className="listing-card" key={listing.id}>
                    <div className="listing-status">Active</div>
                    <h3>{listing.genericName}</h3>
                    <p>{listing.brandName || "Brand not specified"} · {listing.strength || "Strength not specified"}</p>
                    <div className="listing-facts">
                      <span><strong>{listing.quantity}</strong> {listing.unit}</span>
                      <span><strong>{listing.currency} {listing.price}</strong></span>
                    </div>
                    <button type="button" onClick={() => openListing(listing.id)}>View listing</button>
                  </article>
                ))}
              </div>
            )}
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
        <ListingDetail listing={selectedListing} setView={setView} />
      )}

      {view === "dashboard" && user && (
        <WholesalerDashboard
          user={user}
          setUser={setUser}
          setError={setError}
          setMessage={setMessage}
        />
      )}

      {view === "admin" && user?.role === "ADMINISTRATOR" && (
        <AdminDashboard setError={setError} setMessage={setMessage} />
      )}

      <footer>
        <span>PharmaConnect</span>
        <span className={health?.success ? "api-up" : "api-down"}>
          API: {health?.message || "Checking"}
        </span>
      </footer>
    </main>
  );
}

function AuthPanel({ title, mode, setView, setUser, setMessage, setError }) {
  const [form, setForm] = useState({
    fullName: "",
    email: "",
    phone: "",
    password: "",
    role: "PHARMACY_OWNER",
    businessName: "",
    address: "",
    licenseNumber: "",
  });

  function update(event) {
    setForm({ ...form, [event.target.name]: event.target.value });
  }

  async function submit(event) {
    event.preventDefault();
    setError("");
    setMessage("");
    try {
      const path = mode === "register" ? "/auth/register" : "/auth/login";
      const body = mode === "register"
        ? form
        : { email: form.email, password: form.password };
      const result = await api(path, {
        method: "POST",
        body: JSON.stringify(body),
      });
      setUser(result.data);
      setMessage(mode === "register" ? "Account created successfully." : "Login successful.");
      setView(result.data.role === "WHOLESALER" ? "dashboard" : "discover");
    } catch (failure) {
      setError(failure.message);
    }
  }

  return (
    <section className="auth-shell">
      <div className="auth-card">
        <p className="eyebrow dark">PHARMACONNECT ACCOUNT</p>
        <h2>{title}</h2>
        <form onSubmit={submit}>
          {mode === "register" && (
            <>
              <label>Full name<input name="fullName" value={form.fullName} onChange={update} required /></label>
              <label>Account type
                <select name="role" value={form.role} onChange={update}>
                  <option value="PHARMACY_OWNER">Pharmacy owner</option>
                  <option value="WHOLESALER">Wholesaler</option>
                </select>
              </label>
              {form.role === "WHOLESALER" && (
                <label>Company name<input name="businessName" value={form.businessName} onChange={update} required /></label>
              )}
              {form.role === "PHARMACY_OWNER" && (
                <label>Pharmacy name<input name="businessName" value={form.businessName} onChange={update} /></label>
              )}
              <label>Address<input name="address" value={form.address} onChange={update} /></label>
              <label>License number<input name="licenseNumber" value={form.licenseNumber} onChange={update} /></label>
              <label>Phone<input name="phone" value={form.phone} onChange={update} /></label>
            </>
          )}
          <label>Email<input type="email" name="email" value={form.email} onChange={update} required /></label>
          <label>Password<input type="password" name="password" value={form.password} onChange={update} required minLength={mode === "register" ? 8 : 1} /></label>
          <button type="submit">{mode === "register" ? "Register" : "Log in"}</button>
        </form>
        <button className="text-button" type="button" onClick={() => setView(mode === "register" ? "login" : "register")}>
          {mode === "register" ? "Already have an account?" : "Create an account"}
        </button>
      </div>
    </section>
  );
}

function ListingDetail({ listing, setView }) {
  return (
    <section className="detail-shell">
      <button className="text-button" type="button" onClick={() => setView("discover")}>← Back to results</button>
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
          <p>Availability is supplied by the wholesaler and must be confirmed directly.</p>
        </aside>
      </article>
    </section>
  );
}

function WholesalerDashboard({ user, setUser, setError, setMessage }) {
  const [listings, setListings] = useState([]);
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
      const body = await api("/listings/mine");
      setListings(body.data || []);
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
      await api("/listings", {
        method: "POST",
        body: JSON.stringify({
          ...form,
          quantity: Number(form.quantity),
          price: Number(form.price),
        }),
      });
      setMessage("Listing created successfully.");
      setForm({ ...form, genericName: "", brandName: "", quantity: "", price: "", description: "" });
      load();
    } catch (failure) {
      setError(failure.message);
    }
  }

  return (
    <section className="dashboard">
      <div className="dashboard-heading">
        <div>
          <p className="eyebrow dark">WHOLESALER DASHBOARD</p>
          <h2>{user.fullName}</h2>
        </div>
        <span>{listings.length} listing(s)</span>
      </div>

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
          <h3>Create listing</h3>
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
          <button type="submit">Publish listing</button>
        </form>

        <div className="owned-listings">
          <h3>My listings</h3>
          {listings.length === 0 ? (
            <div className="empty-state">No listings yet.</div>
          ) : listings.map((listing) => (
            <article className="owned-card" key={listing.id}>
              <div>
                <strong>{listing.genericName}</strong>
                <p>{listing.quantity} {listing.unit} · {listing.currency} {listing.price}</p>
              </div>
              <span>{listing.status}</span>
            </article>
          ))}
        </div>
      </div>
      )}
    </section>
  );
}

function AdminDashboard({ setError, setMessage }) {
  const [applications, setApplications] = useState([]);
  const [notes, setNotes] = useState({});

  async function loadApplications() {
    setError("");
    try {
      const body = await api("/admin/wholesalers/pending");
      setApplications(body.data || []);
    } catch (failure) {
      setError(failure.message);
    }
  }

  useEffect(() => { loadApplications(); }, []);

  async function decide(id, status) {
    setError("");
    setMessage("");
    try {
      await api(`/admin/wholesalers/${id}/verification`, {
        method: "PATCH",
        body: JSON.stringify({ status, notes: notes[id] || "" }),
      });
      setMessage(`Wholesaler ${status.toLowerCase()}.`);
      await loadApplications();
    } catch (failure) {
      setError(failure.message);
    }
  }

  return (
    <section className="dashboard">
      <div className="dashboard-heading">
        <div>
          <p className="eyebrow dark">ADMINISTRATOR</p>
          <h2>Wholesaler applications</h2>
        </div>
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
            <button type="button" className="reject" onClick={() => decide(application.id, "REJECTED")}>Reject</button>
          </div>
        </article>
      ))}
    </section>
  );
}

export default App;

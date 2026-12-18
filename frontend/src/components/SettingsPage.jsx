import { useState } from "react";
import { api } from "../api/client";

export default function SettingsPage({ user, setUser, setError, setMessage }) {
  const [fullName, setFullName] = useState(user.fullName || "");
  const [phone, setPhone] = useState(user.phone || "");
  const [saving, setSaving] = useState(false);

  async function save(event) {
    event.preventDefault();
    setSaving(true);
    setError("");
    setMessage("");
    try {
      const result = await api("/users/me", {
        method: "PUT",
        body: JSON.stringify({ fullName, phone }),
      });
      setUser(result.data);
      setFullName(result.data.fullName);
      setPhone(result.data.phone || "");
      setMessage("Your account settings have been saved.");
    } catch (failure) {
      setError(failure.message);
    } finally {
      setSaving(false);
    }
  }

  return (
    <section className={`role-page settings-page role-${user.role.toLowerCase()}`}>
      <div className="role-page-heading">
        <p className="eyebrow dark">ACCOUNT PREFERENCES</p>
        <h1>Settings</h1>
        <p>Manage the contact details other members use to reach you.</p>
      </div>
      <div className="settings-layout">
        <aside className="settings-summary">
          <span className="profile-avatar">{user.fullName?.slice(0, 1).toUpperCase() || "P"}</span>
          <h2>{user.fullName}</h2>
          <p>{user.role.replaceAll("_", " ").toLowerCase()}</p>
          <span className="account-state">{user.status}</span>
        </aside>
        <form className="settings-form" onSubmit={save}>
          <h2>Profile information</h2>
          <label>Full name<input value={fullName} onChange={(event) => setFullName(event.target.value)} maxLength={150} required /></label>
          <label>Email address<input value={user.email} readOnly /></label>
          <label>Phone number<input value={phone} onChange={(event) => setPhone(event.target.value)} maxLength={30} /></label>
          <p className="form-hint">Email changes are not available here. Your password remains private and is never shown.</p>
          <button type="submit" disabled={saving}>{saving ? "Saving…" : "Save settings"}</button>
        </form>
      </div>
    </section>
  );
}

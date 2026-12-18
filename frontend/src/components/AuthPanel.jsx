import { useState } from "react";
import { api } from "../api/client";

export default function AuthPanel({ title, mode, setView, setUser, setMessage, setError }) {
  const [form, setForm] = useState({
    fullName: "", email: "", phone: "", password: "", role: "PHARMACY_OWNER",
    businessName: "", address: "", licenseNumber: "",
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
      const body = mode === "register" ? form : { email: form.email, password: form.password };
      await api(path, { method: "POST", body: JSON.stringify(body) });
      const session = await api("/users/me");
      if (!session.data) {
        throw new Error("Login succeeded, but the server did not keep your session. Restart the backend and try again.");
      }
      setUser(session.data);
      setMessage(mode === "register" ? "Account created successfully." : "Login successful.");
      setView(session.data.role === "WHOLESALER" ? "dashboard" : session.data.role === "ADMINISTRATOR" ? "admin" : "discover");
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
          {mode === "register" && <>
            <label>Full name<input name="fullName" value={form.fullName} onChange={update} required /></label>
            <label>Account type<select name="role" value={form.role} onChange={update}>
              <option value="PHARMACY_OWNER">Pharmacy owner</option>
              <option value="WHOLESALER">Wholesaler</option>
            </select></label>
            {form.role === "WHOLESALER" && <label>Company name<input name="businessName" value={form.businessName} onChange={update} required /></label>}
            {form.role === "PHARMACY_OWNER" && <label>Pharmacy name<input name="businessName" value={form.businessName} onChange={update} /></label>}
            <label>Address<input name="address" value={form.address} onChange={update} /></label>
            <label>License number<input name="licenseNumber" value={form.licenseNumber} onChange={update} /></label>
            <label>Phone<input name="phone" value={form.phone} onChange={update} /></label>
          </>}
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

import { useState } from "react";

export default function EmailReveal({ email, label = "Show email" }) {
  const [visible, setVisible] = useState(false);

  return (
    <span className="email-reveal">
      <button
        type="button"
        aria-expanded={visible}
        onClick={() => setVisible((current) => !current)}
      >
        {visible ? "Hide email" : label}
      </button>
      {visible && <span className="email-address">{email}</span>}
    </span>
  );
}

const API_URL = (import.meta.env.VITE_API_URL || "/api/v1").replace(/\/$/, "");

export async function api(path, options = {}) {
  const response = await fetch(`${API_URL}${path}`, {
    ...options,
    credentials: "include",
    headers: {
      ...(options.body ? { "Content-Type": "application/json" } : {}),
      ...options.headers,
    },
  });
  const body = await response.json().catch(() => ({}));
  if (!response.ok) {
    const fieldError = body.errors?.[0];
    const message = fieldError
      ? `${fieldError.field}: ${fieldError.message}`
      : body.message || (response.status === 401
        ? "Your session has expired. Please log in again."
        : "Request failed. Please try again.");
    throw new Error(message);
  }
  return body;
}

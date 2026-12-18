export default function Notice({ error, message }) {
  const content = error || message;
  if (!content) return null;
  return <div className={error ? "notice error" : "notice"} role={error ? "alert" : "status"}>{content}</div>;
}

import { CUSTOMER_STATUS_META, DELIVERY_STATUS_META } from "../utils/formatters";

export default function StatusBadge({ status, type = "delivery" }) {
  const map = type === "customer" ? CUSTOMER_STATUS_META : DELIVERY_STATUS_META;
  const meta = map[status] || { label: status || "—", className: "badge-info" };
  return <span className={`badge ${meta.className}`}>{meta.label}</span>;
}

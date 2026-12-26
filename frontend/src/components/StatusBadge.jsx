import {
  ASSIGNMENT_STATUS_META,
  CUSTOMER_STATUS_META,
  DELIVERY_STATUS_META,
  DRIVER_STATUS_META,
  PAYMENT_STATUS_META,
} from "../utils/formatters";

const MAPS = {
  delivery: DELIVERY_STATUS_META,
  customer: CUSTOMER_STATUS_META,
  driver: DRIVER_STATUS_META,
  assignment: ASSIGNMENT_STATUS_META,
  payment: PAYMENT_STATUS_META,
};

export default function StatusBadge({ status, type = "delivery" }) {
  const map = MAPS[type] || DELIVERY_STATUS_META;
  const meta = map[status] || { label: status || "—", className: "badge-info" };
  return <span className={`badge ${meta.className}`}>{meta.label}</span>;
}

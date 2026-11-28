import { formatCurrency } from "../utils/formatters";

export default function ServiceTypeCard({ serviceType, selected, onSelect }) {
  return (
    <div
      className="card"
      style={{
        borderColor: selected ? "#1d4ed8" : "#e2e8f0",
        background: selected ? "#eff6ff" : "#ffffff",
        cursor: onSelect ? "pointer" : "default",
      }}
      onClick={() => onSelect && onSelect(serviceType)}
    >
      <div style={{ display: "flex", justifyContent: "space-between", alignItems: "center", marginBottom: 8 }}>
        <strong>{serviceType.name}</strong>
        <span className="badge badge-primary">{serviceType.code}</span>
      </div>
      <p style={{ color: "#64748b", fontSize: "0.9rem", marginBottom: 12 }}>
        {serviceType.description || "Dịch vụ vận chuyển toàn quốc"}
      </p>
      <div style={{ fontSize: "0.9rem" }}>
        <div>Phí cơ bản: <strong>{formatCurrency(serviceType.baseFee)}</strong></div>
        <div>Phụ phí mỗi kg: <strong>{formatCurrency(serviceType.feePerKg)}/kg</strong></div>
        <div>Dự kiến: <strong>{serviceType.estimatedHours} giờ</strong></div>
      </div>
    </div>
  );
}

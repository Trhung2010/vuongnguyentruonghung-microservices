import { Link, useLocation } from "react-router-dom";
import StatusBadge from "../../components/StatusBadge";
import { formatCurrency, formatDateTime } from "../../utils/formatters";

export default function DeliverySuccessPage() {
  const location = useLocation();
  const delivery = location.state?.delivery;

  if (!delivery) {
    return (
      <div className="card">
        <h2>Không có thông tin đơn vừa tạo</h2>
        <p style={{ margin: "10px 0 16px", color: "#64748b" }}>
          Bạn có thể tạo đơn giao hàng mới hoặc tra cứu bằng mã vận đơn.
        </p>
        <div style={{ display: "flex", gap: 10 }}>
          <Link to="/create-delivery" className="btn btn-primary">
            Tạo đơn giao hàng
          </Link>
          <Link to="/tracking" className="btn btn-secondary">
            Tra cứu vận đơn
          </Link>
        </div>
      </div>
    );
  }

  return (
    <div className="card" style={{ maxWidth: 760, margin: "0 auto" }}>
      <div className="alert alert-success">
        Tạo đơn giao hàng thành công! Mã vận đơn của bạn là <strong>{delivery.trackingCode}</strong>.
      </div>

      <div style={{ display: "flex", justifyContent: "space-between", alignItems: "center", marginBottom: 16 }}>
        <h2>Chi tiết vận đơn #{delivery.id}</h2>
        <StatusBadge status={delivery.status} />
      </div>

      <div className="summary-row">
        <span>Mã vận đơn:</span>
        <strong>{delivery.trackingCode}</strong>
      </div>
      <div className="summary-row">
        <span>Người gửi (từ Customer Service):</span>
        <span>{delivery.customerName} ({delivery.customerPhone})</span>
      </div>
      <div className="summary-row">
        <span>Địa chỉ lấy hàng:</span>
        <span>{delivery.pickupAddress}</span>
      </div>
      <div className="summary-row">
        <span>Người nhận:</span>
        <span>{delivery.receiverName} ({delivery.receiverPhone})</span>
      </div>
      <div className="summary-row">
        <span>Địa chỉ giao hàng:</span>
        <span>{delivery.deliveryAddress}</span>
      </div>
      <div className="summary-row">
        <span>Gói dịch vụ:</span>
        <span>{delivery.serviceTypeName} ({delivery.estimatedHours} giờ)</span>
      </div>
      <div className="summary-row">
        <span>Khối lượng:</span>
        <span>{delivery.weightKg} kg</span>
      </div>
      <div className="summary-row">
        <span>Phí vận chuyển:</span>
        <strong>{formatCurrency(delivery.shippingFee)}</strong>
      </div>
      <div className="summary-row">
        <span>Tiền thu hộ COD:</span>
        <span>{formatCurrency(delivery.codAmount)}</span>
      </div>
      <div className="summary-total">
        <span>Tổng tiền thu người nhận:</span>
        <span>{formatCurrency(delivery.totalAmount)}</span>
      </div>
      <div style={{ marginTop: 8, color: "#64748b", fontSize: "0.88rem" }}>
        Thời gian tạo: {formatDateTime(delivery.createdAt)}
      </div>

      <div style={{ display: "flex", gap: 12, marginTop: 22, flexWrap: "wrap" }}>
        <Link to="/create-delivery" className="btn btn-primary">
          + Tạo thêm đơn mới
        </Link>
        <Link to={`/tracking?code=${encodeURIComponent(delivery.trackingCode)}`} className="btn btn-secondary">
          Tra cứu vận đơn này
        </Link>
        <Link to="/admin/deliveries" className="btn btn-secondary">
          Xem trong Admin
        </Link>
      </div>
    </div>
  );
}

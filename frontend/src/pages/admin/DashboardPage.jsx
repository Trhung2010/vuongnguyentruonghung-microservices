import { useEffect, useState } from "react";
import { Link } from "react-router-dom";
import { customerService } from "../../services/customerService";
import { serviceTypeService } from "../../services/serviceTypeService";
import { deliveryService } from "../../services/deliveryService";
import StatusBadge from "../../components/StatusBadge";
import { extractApiError, formatCurrency, formatDateTime } from "../../utils/formatters";

export default function DashboardPage() {
  const [customers, setCustomers] = useState([]);
  const [serviceTypes, setServiceTypes] = useState([]);
  const [deliveries, setDeliveries] = useState([]);
  const [error, setError] = useState("");
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    async function loadStats() {
      try {
        setLoading(true);
        const [custs, types, delivs] = await Promise.all([
          customerService.getAll(),
          serviceTypeService.getAll(),
          deliveryService.getAll(),
        ]);
        setCustomers(custs);
        setServiceTypes(types);
        setDeliveries(delivs);
      } catch (err) {
        setError(extractApiError(err, "Không thể tải dữ liệu thống kê từ các Microservices."));
      } finally {
        setLoading(false);
      }
    }
    loadStats();
  }, []);

  const totalShippingRevenue = deliveries
    .filter((d) => d.status !== "CANCELLED")
    .reduce((sum, d) => sum + Number(d.shippingFee || 0), 0);

  return (
    <div>
      <div className="page-header">
        <div>
          <h1 className="page-title">Tổng quan Hệ thống (Admin)</h1>
          <p className="page-subtitle">Theo dõi dữ liệu từ Customer Service (8081) & Delivery Service (8082)</p>
        </div>
        <Link to="/create-delivery" className="btn btn-primary">
          + Tạo đơn giao hàng
        </Link>
      </div>

      {error && <div className="alert alert-error">{error}</div>}

      <div className="grid-4" style={{ marginBottom: 24 }}>
        <div className="stat-card">
          <div className="stat-label">Tổng khách hàng</div>
          <div className="stat-value">{customers.length}</div>
        </div>
        <div className="stat-card">
          <div className="stat-label">Gói dịch vụ vận chuyển</div>
          <div className="stat-value">{serviceTypes.length}</div>
        </div>
        <div className="stat-card">
          <div className="stat-label">Tổng đơn giao hàng</div>
          <div className="stat-value">{deliveries.length}</div>
        </div>
        <div className="stat-card">
          <div className="stat-label">Doanh thu phí vận chuyển</div>
          <div className="stat-value" style={{ color: "#1d4ed8", fontSize: "1.35rem" }}>
            {formatCurrency(totalShippingRevenue)}
          </div>
        </div>
      </div>

      <div className="card">
        <div style={{ display: "flex", justifyContent: "space-between", alignItems: "center", marginBottom: 14 }}>
          <h2 style={{ fontSize: "1.15rem" }}>Đơn giao hàng mới nhất</h2>
          <Link to="/admin/deliveries" className="btn btn-secondary btn-sm">
            Xem tất cả
          </Link>
        </div>

        {loading ? (
          <p>Đang tải...</p>
        ) : (
          <div className="table-wrap">
            <table>
              <thead>
                <tr>
                  <th>Mã vận đơn</th>
                  <th>Khách hàng gửi</th>
                  <th>Người nhận</th>
                  <th>Gói dịch vụ</th>
                  <th>Phí ship</th>
                  <th>Trạng thái</th>
                  <th>Ngày tạo</th>
                </tr>
              </thead>
              <tbody>
                {deliveries.slice(0, 8).map((d) => (
                  <tr key={d.id}>
                    <td><strong>{d.trackingCode}</strong></td>
                    <td>{d.customerName}</td>
                    <td>{d.receiverName}</td>
                    <td>{d.serviceTypeName}</td>
                    <td>{formatCurrency(d.shippingFee)}</td>
                    <td><StatusBadge status={d.status} /></td>
                    <td>{formatDateTime(d.createdAt)}</td>
                  </tr>
                ))}
                {deliveries.length === 0 && (
                  <tr>
                    <td colSpan={7} style={{ textAlign: "center", color: "#64748b" }}>
                      Chưa có đơn giao hàng nào.
                    </td>
                  </tr>
                )}
              </tbody>
            </table>
          </div>
        )}
      </div>
    </div>
  );
}

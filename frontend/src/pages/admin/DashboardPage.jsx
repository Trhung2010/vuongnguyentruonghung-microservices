import { useEffect, useState } from "react";
import { Link } from "react-router-dom";
import { customerService } from "../../services/customerService";
import { serviceTypeService } from "../../services/serviceTypeService";
import { deliveryService } from "../../services/deliveryService";
import { driverService } from "../../services/driverService";
import { assignmentService } from "../../services/assignmentService";
import { paymentService } from "../../services/paymentService";
import StatusBadge from "../../components/StatusBadge";
import { extractApiError, formatCurrency, formatDateTime } from "../../utils/formatters";

export default function DashboardPage() {
  const [customers, setCustomers] = useState([]);
  const [serviceTypes, setServiceTypes] = useState([]);
  const [deliveries, setDeliveries] = useState([]);
  const [drivers, setDrivers] = useState([]);
  const [assignments, setAssignments] = useState([]);
  const [payments, setPayments] = useState([]);
  const [error, setError] = useState("");
  const [schedulerMessage, setSchedulerMessage] = useState("");
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    async function loadStats() {
      try {
        setLoading(true);
        const results = await Promise.allSettled([
          customerService.getAll(),
          serviceTypeService.getAll(),
          deliveryService.getAll(),
          driverService.getAll(),
          assignmentService.getAll(),
          paymentService.getAll(),
        ]);

        if (results[0].status === "fulfilled") setCustomers(results[0].value);
        if (results[1].status === "fulfilled") setServiceTypes(results[1].value);
        if (results[2].status === "fulfilled") setDeliveries(results[2].value);
        if (results[3].status === "fulfilled") setDrivers(results[3].value);
        if (results[4].status === "fulfilled") setAssignments(results[4].value);
        if (results[5].status === "fulfilled") setPayments(results[5].value);

        const failedCount = results.filter((r) => r.status === "rejected").length;
        if (failedCount > 0) {
          setError(`Một số Microservices (${failedCount}/6 API) chưa phản hồi. Hãy kiểm tra tất cả 5 Services (8081–8085).`);
        }
      } catch (err) {
        setError(extractApiError(err, "Không thể tải dữ liệu thống kê từ các Microservices."));
      } finally {
        setLoading(false);
      }
    }
    loadStats();
  }, []);

  async function handleRunScheduler() {
    setError("");
    setSchedulerMessage("");
    try {
      const res = await deliveryService.triggerReminderScheduler();
      setSchedulerMessage(`${res.message} (Số đơn PENDING: ${res.pendingCount})`);
    } catch (err) {
      setError(extractApiError(err, "Không thể kích hoạt Scheduler trên Delivery Service."));
    }
  }

  const totalShippingRevenue = deliveries
    .filter((d) => d.status !== "CANCELLED")
    .reduce((sum, d) => sum + Number(d.shippingFee || 0), 0);

  const collectedRevenue = payments
    .filter((p) => p.status === "PAID")
    .reduce((sum, p) => sum + Number(p.totalAmount || 0), 0);

  const waitingAssignments = assignments.filter((a) => a.status === "WAITING_ASSIGNMENT").length;
  const availableDrivers = drivers.filter((d) => d.status === "AVAILABLE").length;

  return (
    <div>
      <div className="page-header">
        <div>
          <h1 className="page-title">Tổng quan Hệ thống (Admin)</h1>
          <p className="page-subtitle">
            5 Microservices: Customer (8081) · Delivery (8082) · Driver (8083) · Assignment (8084) · Payment (8085)
          </p>
        </div>
        <div style={{ display: "flex", gap: 10, flexWrap: "wrap" }}>
          <button type="button" className="btn btn-secondary" onClick={handleRunScheduler}>
            ⏱ Chạy Scheduler nhắc đơn
          </button>
          <Link to="/create-delivery" className="btn btn-primary">
            + Tạo đơn giao hàng
          </Link>
        </div>
      </div>

      {error && <div className="alert alert-error">{error}</div>}
      {schedulerMessage && <div className="alert alert-success">{schedulerMessage}</div>}

      <div className="grid-4" style={{ marginBottom: 16 }}>
        <div className="stat-card">
          <div className="stat-label">Tổng khách hàng (8081)</div>
          <div className="stat-value">{customers.length}</div>
        </div>
        <div className="stat-card">
          <div className="stat-label">Gói dịch vụ (8082)</div>
          <div className="stat-value">{serviceTypes.length}</div>
        </div>
        <div className="stat-card">
          <div className="stat-label">Tổng đơn giao hàng (8082)</div>
          <div className="stat-value">{deliveries.length}</div>
        </div>
        <div className="stat-card">
          <div className="stat-label">Doanh thu phí ship</div>
          <div className="stat-value" style={{ color: "#1d4ed8", fontSize: "1.35rem" }}>
            {formatCurrency(totalShippingRevenue)}
          </div>
        </div>
      </div>

      <div className="grid-4" style={{ marginBottom: 24 }}>
        <div className="stat-card">
          <div className="stat-label">Tài xế sẵn sàng (8083)</div>
          <div className="stat-value">{availableDrivers} / {drivers.length}</div>
        </div>
        <div className="stat-card">
          <div className="stat-label">Đơn chờ phân công (8084)</div>
          <div className="stat-value" style={{ color: "#d97706" }}>{waitingAssignments}</div>
        </div>
        <div className="stat-card">
          <div className="stat-label">Hóa đơn thanh toán (8085)</div>
          <div className="stat-value">{payments.length}</div>
        </div>
        <div className="stat-card">
          <div className="stat-label">Đã thu (PAID)</div>
          <div className="stat-value" style={{ color: "#16a34a", fontSize: "1.35rem" }}>
            {formatCurrency(collectedRevenue)}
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
          <p>Đang tải dữ liệu...</p>
        ) : (
          <div className="table-wrap">
            <table>
              <thead>
                <tr>
                  <th>Mã vận đơn</th>
                  <th>Người gửi</th>
                  <th>Người nhận</th>
                  <th>Gói dịch vụ</th>
                  <th>Tổng thu</th>
                  <th>Trạng thái</th>
                  <th>Ngày tạo</th>
                </tr>
              </thead>
              <tbody>
                {deliveries.slice(0, 6).map((d) => (
                  <tr key={d.id}>
                    <td><strong>{d.trackingCode}</strong></td>
                    <td>{d.customerName}</td>
                    <td>{d.receiverName}</td>
                    <td>{d.serviceTypeName}</td>
                    <td>{formatCurrency(d.totalAmount)}</td>
                    <td><StatusBadge status={d.status} /></td>
                    <td>{formatDateTime(d.createdAt)}</td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        )}
      </div>
    </div>
  );
}

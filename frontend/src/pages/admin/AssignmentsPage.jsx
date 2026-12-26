import { useEffect, useState } from "react";
import { assignmentService } from "../../services/assignmentService";
import { deliveryService } from "../../services/deliveryService";
import { driverService } from "../../services/driverService";
import StatusBadge from "../../components/StatusBadge";
import { extractApiError, formatDateTime } from "../../utils/formatters";

const STATUS_OPTIONS = ["WAITING_ASSIGNMENT", "ASSIGNED", "IN_TRANSIT", "COMPLETED", "CANCELLED"];

export default function AssignmentsPage() {
  const [assignments, setAssignments] = useState([]);
  const [deliveries, setDeliveries] = useState([]);
  const [availableDrivers, setAvailableDrivers] = useState([]);
  const [statusFilter, setStatusFilter] = useState("");
  const [form, setForm] = useState({ deliveryId: "", driverId: "", note: "" });
  const [loading, setLoading] = useState(true);
  const [submitting, setSubmitting] = useState(false);
  const [error, setError] = useState("");
  const [success, setSuccess] = useState("");

  async function loadAll() {
    try {
      setLoading(true);
      const [assignPage, deliveryList, driverList] = await Promise.all([
        assignmentService.search({ status: statusFilter || undefined, page: 0, size: 50 }),
        deliveryService.getAll(),
        driverService.getAvailable(),
      ]);
      setAssignments(assignPage.items || []);
      setDeliveries(deliveryList.filter((d) => d.status !== "DELIVERED" && d.status !== "CANCELLED"));
      setAvailableDrivers(driverList);
    } catch (err) {
      setError(extractApiError(err, "Không thể tải dữ liệu phân công từ Assignment / Delivery / Driver Service."));
    } finally {
      setLoading(false);
    }
  }

  useEffect(() => {
    loadAll();
  }, [statusFilter]);

  async function handleAssign(e) {
    e.preventDefault();
    setError("");
    setSuccess("");
    try {
      setSubmitting(true);
      const created = await assignmentService.createOrAssign({
        deliveryId: Number(form.deliveryId),
        driverId: Number(form.driverId),
        note: form.note,
      });
      setSuccess(
        `Đã phân công tài xế ${created.driverName} cho vận đơn ${created.trackingCode} (đã đồng bộ RestClient & gửi RabbitMQ tới Delivery Service)!`
      );
      setForm({ deliveryId: "", driverId: "", note: "" });
      await loadAll();
    } catch (err) {
      setError(extractApiError(err, "Không thể phân công tài xế."));
    } finally {
      setSubmitting(false);
    }
  }

  async function handleQuickAssign(assignmentId, driverId) {
    if (!driverId) return;
    setError("");
    setSuccess("");
    try {
      const updated = await assignmentService.assignDriver(assignmentId, {
        driverId: Number(driverId),
        note: "Điều phối nhanh từ trang Admin",
      });
      setSuccess(`Đã gán tài xế ${updated.driverName} cho vận đơn ${updated.trackingCode}!`);
      await loadAll();
    } catch (err) {
      setError(extractApiError(err, "Không thể gán tài xế."));
    }
  }

  async function handleStatusChange(id, newStatus) {
    setError("");
    setSuccess("");
    try {
      const updated = await assignmentService.updateStatus(id, newStatus);
      setSuccess(`Đã cập nhật phân công ${updated.trackingCode} → ${newStatus}`);
      await loadAll();
    } catch (err) {
      setError(extractApiError(err, "Không thể cập nhật trạng thái phân công."));
    }
  }

  return (
    <div>
      <div className="page-header">
        <div>
          <h1 className="page-title">Điều phối & Phân công Tài xế</h1>
          <p className="page-subtitle">
            Assignment Service (8084) gọi RestClient sang Delivery (8082) & Driver (8083), đồng thời đồng bộ bất đồng bộ qua RabbitMQ.
          </p>
        </div>
      </div>

      {error && <div className="alert alert-error">{error}</div>}
      {success && <div className="alert alert-success">{success}</div>}

      <div className="card" style={{ marginBottom: 22 }}>
        <h2 style={{ fontSize: "1.1rem", marginBottom: 14 }}>Phân công tài xế cho đơn giao hàng</h2>
        <form onSubmit={handleAssign}>
          <div className="form-grid">
            <div className="form-group">
              <label>Đơn giao hàng *</label>
              <select
                className="form-control"
                value={form.deliveryId}
                onChange={(e) => setForm({ ...form, deliveryId: e.target.value })}
                required
              >
                <option value="">-- Chọn vận đơn --</option>
                {deliveries.map((d) => (
                  <option key={d.id} value={d.id}>
                    {d.trackingCode} — {d.receiverName} ({d.status})
                  </option>
                ))}
              </select>
            </div>

            <div className="form-group">
              <label>Tài xế sẵn sàng (AVAILABLE) *</label>
              <select
                className="form-control"
                value={form.driverId}
                onChange={(e) => setForm({ ...form, driverId: e.target.value })}
                required
              >
                <option value="">-- Chọn tài xế --</option>
                {availableDrivers.map((drv) => (
                  <option key={drv.id} value={drv.id}>
                    {drv.fullName} — {drv.vehiclePlate} ({drv.zone})
                  </option>
                ))}
              </select>
            </div>

            <div className="form-group">
              <label>Ghi chú điều phối</label>
              <input
                type="text"
                className="form-control"
                placeholder="Ưu tiên giao sớm..."
                value={form.note}
                onChange={(e) => setForm({ ...form, note: e.target.value })}
              />
            </div>
          </div>

          <button type="submit" className="btn btn-primary" disabled={submitting}>
            {submitting ? "Đang điều phối..." : "Xác nhận phân công"}
          </button>
        </form>
      </div>

      <div className="card">
        <div className="page-header" style={{ marginBottom: 14 }}>
          <h2 style={{ fontSize: "1.1rem" }}>Danh sách phiếu phân công ({assignments.length})</h2>
          <select
            className="form-control"
            style={{ width: 220 }}
            value={statusFilter}
            onChange={(e) => setStatusFilter(e.target.value)}
          >
            <option value="">Tất cả trạng thái</option>
            {STATUS_OPTIONS.map((st) => (
              <option key={st} value={st}>{st}</option>
            ))}
          </select>
        </div>

        {loading ? (
          <p>Đang tải danh sách phân công...</p>
        ) : (
          <div className="table-wrap">
            <table>
              <thead>
                <tr>
                  <th>Mã vận đơn</th>
                  <th>Tài xế phụ trách</th>
                  <th>Tuyến lấy → giao</th>
                  <th>Trạng thái</th>
                  <th>Gán nhanh / Đổi trạng thái</th>
                  <th>Cập nhật</th>
                </tr>
              </thead>
              <tbody>
                {assignments.map((a) => (
                  <tr key={a.id}>
                    <td>
                      <strong>{a.trackingCode}</strong>
                      <div><small style={{ color: "#64748b" }}>Delivery #{a.deliveryId}</small></div>
                    </td>
                    <td>
                      {a.driverName ? (
                        <>
                          <strong>{a.driverName}</strong>
                          <div><small style={{ color: "#64748b" }}>{a.driverPhone} · {a.vehiclePlate}</small></div>
                        </>
                      ) : (
                        <span style={{ color: "#d97706", fontWeight: 600 }}>Chưa gán tài xế</span>
                      )}
                    </td>
                    <td style={{ maxWidth: 260 }}>
                      <div style={{ fontSize: "0.85rem" }}><strong>Lấy:</strong> {a.pickupAddress}</div>
                      <div style={{ fontSize: "0.85rem", color: "#475569" }}><strong>Giao:</strong> {a.deliveryAddress}</div>
                    </td>
                    <td><StatusBadge status={a.status} type="assignment" /></td>
                    <td>
                      {a.status === "WAITING_ASSIGNMENT" ? (
                        <select
                          className="form-control"
                          style={{ minWidth: 165, padding: "4px 8px", fontSize: "0.85rem" }}
                          defaultValue=""
                          onChange={(e) => handleQuickAssign(a.id, e.target.value)}
                        >
                          <option value="">-- Gán tài xế --</option>
                          {availableDrivers.map((drv) => (
                            <option key={drv.id} value={drv.id}>
                              {drv.fullName} ({drv.vehiclePlate})
                            </option>
                          ))}
                        </select>
                      ) : (
                        <select
                          className="form-control"
                          style={{ minWidth: 150, padding: "4px 8px", fontSize: "0.85rem" }}
                          value={a.status}
                          onChange={(e) => handleStatusChange(a.id, e.target.value)}
                        >
                          {STATUS_OPTIONS.map((st) => (
                            <option key={st} value={st}>{st}</option>
                          ))}
                        </select>
                      )}
                    </td>
                    <td>{formatDateTime(a.updatedAt)}</td>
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

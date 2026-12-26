import { useEffect, useState } from "react";
import { deliveryService } from "../../services/deliveryService";
import StatusBadge from "../../components/StatusBadge";
import { extractApiError, formatCurrency, formatDateTime } from "../../utils/formatters";

const STATUS_OPTIONS = ["PENDING", "CONFIRMED", "IN_TRANSIT", "DELIVERED", "CANCELLED"];

export default function DeliveriesPage() {
  const [deliveries, setDeliveries] = useState([]);
  const [keyword, setKeyword] = useState("");
  const [statusFilter, setStatusFilter] = useState("ALL");
  const [page, setPage] = useState(0);
  const [totalPages, setTotalPages] = useState(1);
  const [totalElements, setTotalElements] = useState(0);
  const [selectedDelivery, setSelectedDelivery] = useState(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");
  const [success, setSuccess] = useState("");

  async function loadDeliveries(targetPage = page) {
    try {
      setLoading(true);
      const res = await deliveryService.search({
        keyword: keyword.trim() || undefined,
        status: statusFilter === "ALL" ? undefined : statusFilter,
        page: targetPage,
        size: 10,
      });
      setDeliveries(res.items || []);
      setPage(res.page ?? 0);
      setTotalPages(Math.max(res.totalPages ?? 1, 1));
      setTotalElements(res.totalElements ?? 0);
    } catch (err) {
      setError(extractApiError(err, "Không thể tải danh sách đơn giao hàng."));
    } finally {
      setLoading(false);
    }
  }

  useEffect(() => {
    loadDeliveries(0);
  }, [statusFilter]);

  async function handleStatusChange(id, newStatus) {
    setError("");
    setSuccess("");
    try {
      const updated = await deliveryService.updateStatus(id, newStatus);
      setDeliveries((prev) => prev.map((d) => (d.id === id ? updated : d)));
      if (selectedDelivery?.id === id) {
        setSelectedDelivery(updated);
      }
      setSuccess(`Đã cập nhật trạng thái vận đơn ${updated.trackingCode} → ${newStatus} (đã đồng bộ RabbitMQ)`);
    } catch (err) {
      setError(extractApiError(err, "Không thể cập nhật trạng thái đơn."));
    }
  }

  async function handleDelete(id, trackingCode) {
    if (!window.confirm(`Xác nhận xóa đơn giao hàng ${trackingCode}?`)) return;
    setError("");
    setSuccess("");
    try {
      await deliveryService.remove(id);
      if (selectedDelivery?.id === id) {
        setSelectedDelivery(null);
      }
      setSuccess(`Đã xóa đơn ${trackingCode}.`);
      await loadDeliveries(page);
    } catch (err) {
      setError(extractApiError(err, "Không thể xóa đơn giao hàng."));
    }
  }

  return (
    <div>
      <div className="page-header">
        <div>
          <h1 className="page-title">Quản lý Đơn giao hàng ({totalElements})</h1>
          <p className="page-subtitle">Tìm kiếm, lọc, phân trang và đồng bộ trạng thái sang Assignment & Payment Service</p>
        </div>

        <div style={{ display: "flex", gap: 10, flexWrap: "wrap" }}>
          <form
            onSubmit={(e) => {
              e.preventDefault();
              loadDeliveries(0);
            }}
            style={{ display: "flex", gap: 8 }}
          >
            <input
              type="text"
              className="form-control"
              style={{ width: 230 }}
              placeholder="Tìm mã vận đơn, người gửi/nhận..."
              value={keyword}
              onChange={(e) => setKeyword(e.target.value)}
            />
            <button type="submit" className="btn btn-secondary btn-sm">
              Tìm
            </button>
          </form>

          <select
            className="form-control"
            style={{ width: 200 }}
            value={statusFilter}
            onChange={(e) => setStatusFilter(e.target.value)}
          >
            <option value="ALL">Tất cả trạng thái</option>
            {STATUS_OPTIONS.map((st) => (
              <option key={st} value={st}>{st}</option>
            ))}
          </select>
        </div>
      </div>

      {error && <div className="alert alert-error">{error}</div>}
      {success && <div className="alert alert-success">{success}</div>}

      <div className="card" style={{ marginBottom: 22 }}>
        {loading ? (
          <p>Đang tải danh sách đơn...</p>
        ) : (
          <>
            <div className="table-wrap">
              <table>
                <thead>
                  <tr>
                    <th>Mã vận đơn</th>
                    <th>Người gửi</th>
                    <th>Người nhận</th>
                    <th>Gói dịch vụ</th>
                    <th>KL (kg)</th>
                    <th>Phí ship</th>
                    <th>COD</th>
                    <th>Trạng thái</th>
                    <th>Thao tác</th>
                  </tr>
                </thead>
                <tbody>
                  {deliveries.map((d) => (
                    <tr key={d.id}>
                      <td><strong>{d.trackingCode}</strong></td>
                      <td>
                        <div>{d.customerName}</div>
                        <small style={{ color: "#64748b" }}>{d.customerPhone}</small>
                      </td>
                      <td>
                        <div>{d.receiverName}</div>
                        <small style={{ color: "#64748b" }}>{d.receiverPhone}</small>
                      </td>
                      <td>{d.serviceTypeName}</td>
                      <td>{d.weightKg}</td>
                      <td>{formatCurrency(d.shippingFee)}</td>
                      <td>{formatCurrency(d.codAmount)}</td>
                      <td>
                        <select
                          className="form-control"
                          style={{ minWidth: 140, padding: "5px 8px", fontSize: "0.84rem" }}
                          value={d.status}
                          onChange={(e) => handleStatusChange(d.id, e.target.value)}
                        >
                          {STATUS_OPTIONS.map((st) => (
                            <option key={st} value={st}>{st}</option>
                          ))}
                        </select>
                      </td>
                      <td>
                        <div style={{ display: "flex", gap: 6 }}>
                          <button
                            type="button"
                            className="btn btn-secondary btn-sm"
                            onClick={() => setSelectedDelivery(d)}
                          >
                            Chi tiết
                          </button>
                          <button
                            type="button"
                            className="btn btn-danger btn-sm"
                            onClick={() => handleDelete(d.id, d.trackingCode)}
                          >
                            Xóa
                          </button>
                        </div>
                      </td>
                    </tr>
                  ))}
                  {deliveries.length === 0 && (
                    <tr>
                      <td colSpan={9} style={{ textAlign: "center", color: "#64748b" }}>
                        Không có đơn giao hàng nào phù hợp.
                      </td>
                    </tr>
                  )}
                </tbody>
              </table>
            </div>

            {totalPages > 1 && (
              <div style={{ display: "flex", justifyContent: "flex-end", alignItems: "center", gap: 10, marginTop: 14 }}>
                <button
                  type="button"
                  className="btn btn-secondary btn-sm"
                  disabled={page <= 0}
                  onClick={() => loadDeliveries(page - 1)}
                >
                  ← Trước
                </button>
                <span style={{ fontSize: "0.9rem", color: "#475569" }}>
                  Trang {page + 1} / {totalPages}
                </span>
                <button
                  type="button"
                  className="btn btn-secondary btn-sm"
                  disabled={page + 1 >= totalPages}
                  onClick={() => loadDeliveries(page + 1)}
                >
                  Sau →
                </button>
              </div>
            )}
          </>
        )}
      </div>

      {selectedDelivery && (
        <div className="card">
          <div style={{ display: "flex", justifyContent: "space-between", alignItems: "center", marginBottom: 14 }}>
            <div style={{ display: "flex", alignItems: "center", gap: 12 }}>
              <h2 style={{ fontSize: "1.15rem" }}>Chi tiết vận đơn: {selectedDelivery.trackingCode}</h2>
              <StatusBadge status={selectedDelivery.status} />
            </div>
            <button type="button" className="btn btn-secondary btn-sm" onClick={() => setSelectedDelivery(null)}>
              Đóng
            </button>
          </div>
          <div className="grid-2">
            <div>
              <p><strong>Khách hàng ID:</strong> #{selectedDelivery.customerId}</p>
              <p><strong>Người gửi:</strong> {selectedDelivery.customerName} ({selectedDelivery.customerPhone})</p>
              <p><strong>Địa chỉ lấy hàng:</strong> {selectedDelivery.pickupAddress}</p>
              <p><strong>Mô tả hàng:</strong> {selectedDelivery.packageDescription || "—"}</p>
              <p><strong>Ghi chú:</strong> {selectedDelivery.note || "—"}</p>
            </div>
            <div>
              <p><strong>Người nhận:</strong> {selectedDelivery.receiverName} ({selectedDelivery.receiverPhone})</p>
              <p><strong>Địa chỉ giao:</strong> {selectedDelivery.deliveryAddress}</p>
              <p><strong>Gói dịch vụ:</strong> {selectedDelivery.serviceTypeName} ({selectedDelivery.serviceTypeCode})</p>
              <p><strong>Phí ship:</strong> {formatCurrency(selectedDelivery.shippingFee)} | <strong>COD:</strong> {formatCurrency(selectedDelivery.codAmount)}</p>
              <p><strong>Tổng thu:</strong> <strong>{formatCurrency(selectedDelivery.totalAmount)}</strong></p>
              <p><strong>Ngày tạo:</strong> {formatDateTime(selectedDelivery.createdAt)}</p>
            </div>
          </div>
        </div>
      )}
    </div>
  );
}

import { useEffect, useState } from "react";
import { paymentService } from "../../services/paymentService";
import StatusBadge from "../../components/StatusBadge";
import { extractApiError, formatCurrency, formatDateTime, PAYMENT_METHOD_LABELS } from "../../utils/formatters";

export default function PaymentsPage() {
  const [payments, setPayments] = useState([]);
  const [keyword, setKeyword] = useState("");
  const [statusFilter, setStatusFilter] = useState("");
  const [methodById, setMethodById] = useState({});
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");
  const [success, setSuccess] = useState("");

  async function loadPayments() {
    try {
      setLoading(true);
      const data = await paymentService.search({
        keyword: keyword.trim() || undefined,
        status: statusFilter || undefined,
        page: 0,
        size: 50,
      });
      setPayments(data.items || []);
    } catch (err) {
      setError(extractApiError(err, "Không thể tải danh sách thanh toán từ Payment Service."));
    } finally {
      setLoading(false);
    }
  }

  useEffect(() => {
    loadPayments();
  }, [statusFilter]);

  async function handleConfirmPaid(payment) {
    setError("");
    setSuccess("");
    const selectedMethod = methodById[payment.id] || payment.paymentMethod || "COD";
    try {
      const updated = await paymentService.confirmPaid(payment.id, {
        paymentMethod: selectedMethod,
        note: "Đã xác nhận thanh toán từ Admin",
      });
      setSuccess(`Đã xác nhận thanh toán hóa đơn ${updated.paymentCode} (${updated.trackingCode})!`);
      await loadPayments();
    } catch (err) {
      setError(extractApiError(err, "Không thể xác nhận thanh toán."));
    }
  }

  const paidTotal = payments
    .filter((p) => p.status === "PAID")
    .reduce((sum, p) => sum + Number(p.totalAmount || 0), 0);

  return (
    <div>
      <div className="page-header">
        <div>
          <h1 className="page-title">Quản lý Thanh toán & Đối soát COD</h1>
          <p className="page-subtitle">
            Payment Service (Port 8085 - MySQL) tự động tạo hóa đơn từ RabbitMQ và xác thực đơn qua RestClient.
          </p>
        </div>
        <div className="stat-card" style={{ padding: "10px 16px" }}>
          <div className="stat-label">Tổng tiền đã thu</div>
          <div className="stat-value" style={{ fontSize: "1.2rem", color: "#16a34a" }}>
            {formatCurrency(paidTotal)}
          </div>
        </div>
      </div>

      {error && <div className="alert alert-error">{error}</div>}
      {success && <div className="alert alert-success">{success}</div>}

      <div className="card">
        <div className="page-header" style={{ marginBottom: 14 }}>
          <h2 style={{ fontSize: "1.1rem" }}>Danh sách hóa đơn ({payments.length})</h2>
          <div style={{ display: "flex", gap: 10, flexWrap: "wrap" }}>
            <form
              onSubmit={(e) => {
                e.preventDefault();
                loadPayments();
              }}
              style={{ display: "flex", gap: 8 }}
            >
              <input
                type="text"
                className="form-control"
                style={{ width: 220 }}
                placeholder="Tìm mã thanh toán, vận đơn..."
                value={keyword}
                onChange={(e) => setKeyword(e.target.value)}
              />
              <button type="submit" className="btn btn-secondary btn-sm">
                Tìm
              </button>
            </form>
            <select
              className="form-control"
              style={{ width: 185 }}
              value={statusFilter}
              onChange={(e) => setStatusFilter(e.target.value)}
            >
              <option value="">Tất cả trạng thái</option>
              <option value="UNPAID">Chưa thanh toán</option>
              <option value="PAID">Đã thanh toán</option>
              <option value="REFUNDED">Đã hoàn tiền</option>
              <option value="CANCELLED">Đã hủy</option>
            </select>
          </div>
        </div>

        {loading ? (
          <p>Đang tải danh sách thanh toán...</p>
        ) : (
          <div className="table-wrap">
            <table>
              <thead>
                <tr>
                  <th>Mã hóa đơn</th>
                  <th>Mã vận đơn</th>
                  <th>Khách hàng</th>
                  <th>Phí ship</th>
                  <th>COD</th>
                  <th>Tổng thu</th>
                  <th>Phương thức</th>
                  <th>Trạng thái</th>
                  <th>Thao tác</th>
                </tr>
              </thead>
              <tbody>
                {payments.map((p) => (
                  <tr key={p.id}>
                    <td><strong>{p.paymentCode}</strong></td>
                    <td>{p.trackingCode}</td>
                    <td>{p.customerName}</td>
                    <td>{formatCurrency(p.shippingFee)}</td>
                    <td>{formatCurrency(p.codAmount)}</td>
                    <td><strong>{formatCurrency(p.totalAmount)}</strong></td>
                    <td>
                      {p.status === "UNPAID" ? (
                        <select
                          className="form-control"
                          style={{ minWidth: 140, padding: "4px 8px", fontSize: "0.85rem" }}
                          value={methodById[p.id] || p.paymentMethod}
                          onChange={(e) => setMethodById({ ...methodById, [p.id]: e.target.value })}
                        >
                          <option value="COD">Thu hộ COD</option>
                          <option value="BANK_TRANSFER">Chuyển khoản</option>
                          <option value="EWALLET">Ví điện tử</option>
                        </select>
                      ) : (
                        PAYMENT_METHOD_LABELS[p.paymentMethod] || p.paymentMethod
                      )}
                    </td>
                    <td>
                      <StatusBadge status={p.status} type="payment" />
                      {p.paidAt && (
                        <div><small style={{ color: "#64748b" }}>{formatDateTime(p.paidAt)}</small></div>
                      )}
                    </td>
                    <td>
                      {p.status === "UNPAID" ? (
                        <button
                          type="button"
                          className="btn btn-success btn-sm"
                          onClick={() => handleConfirmPaid(p)}
                        >
                          Xác nhận thu tiền
                        </button>
                      ) : (
                        <span style={{ color: "#64748b", fontSize: "0.85rem" }}>—</span>
                      )}
                    </td>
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

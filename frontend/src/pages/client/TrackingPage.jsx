import { useEffect, useState } from "react";
import { useSearchParams } from "react-router-dom";
import { deliveryService } from "../../services/deliveryService";
import { customerService } from "../../services/customerService";
import StatusBadge from "../../components/StatusBadge";
import { extractApiError, formatCurrency, formatDateTime } from "../../utils/formatters";

export default function TrackingPage() {
  const [searchParams] = useSearchParams();
  const [trackingCode, setTrackingCode] = useState(searchParams.get("code") || "");
  const [delivery, setDelivery] = useState(null);
  const [customers, setCustomers] = useState([]);
  const [selectedCustomerId, setSelectedCustomerId] = useState("");
  const [customerDeliveries, setCustomerDeliveries] = useState([]);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState("");

  useEffect(() => {
    customerService.getAll().then(setCustomers).catch(() => {});
  }, []);

  useEffect(() => {
    const initialCode = searchParams.get("code");
    if (initialCode) {
      lookupByCode(initialCode);
    }
  }, [searchParams]);

  async function lookupByCode(code) {
    if (!code.trim()) return;
    setError("");
    setDelivery(null);
    try {
      setLoading(true);
      const data = await deliveryService.getByTrackingCode(code.trim());
      setDelivery(data);
    } catch (err) {
      setError(extractApiError(err, "Không tìm thấy vận đơn."));
    } finally {
      setLoading(false);
    }
  }

  async function handleSearchByCustomer(customerId) {
    setSelectedCustomerId(customerId);
    setError("");
    if (!customerId) {
      setCustomerDeliveries([]);
      return;
    }
    try {
      setLoading(true);
      const list = await deliveryService.getByCustomer(customerId);
      setCustomerDeliveries(list);
    } catch (err) {
      setError(extractApiError(err, "Không thể tải danh sách đơn của khách hàng."));
    } finally {
      setLoading(false);
    }
  }

  return (
    <div>
      <div className="page-header">
        <div>
          <h1 className="page-title">Tra cứu vận đơn & Lịch sử giao hàng</h1>
          <p className="page-subtitle">Tìm theo mã vận đơn hoặc xem danh sách đơn theo khách hàng</p>
        </div>
      </div>

      {error && <div className="alert alert-error">{error}</div>}

      <div className="grid-2" style={{ marginBottom: 24 }}>
        <div className="card">
          <h2 style={{ fontSize: "1.1rem", marginBottom: 12 }}>Tra cứu theo mã vận đơn</h2>
          <form
            onSubmit={(e) => {
              e.preventDefault();
              lookupByCode(trackingCode);
            }}
            style={{ display: "flex", gap: 10 }}
          >
            <input
              type="text"
              className="form-control"
              placeholder="Ví dụ: DLV-261128-A10001"
              value={trackingCode}
              onChange={(e) => setTrackingCode(e.target.value)}
            />
            <button type="submit" className="btn btn-primary" disabled={loading}>
              Tìm
            </button>
          </form>
        </div>

        <div className="card">
          <h2 style={{ fontSize: "1.1rem", marginBottom: 12 }}>Xem đơn theo khách hàng</h2>
          <select
            className="form-control"
            value={selectedCustomerId}
            onChange={(e) => handleSearchByCustomer(e.target.value)}
          >
            <option value="">-- Chọn khách hàng --</option>
            {customers.map((c) => (
              <option key={c.id} value={c.id}>
                {c.fullName} ({c.phone})
              </option>
            ))}
          </select>
        </div>
      </div>

      {delivery && (
        <div className="card" style={{ marginBottom: 24 }}>
          <div style={{ display: "flex", justifyContent: "space-between", alignItems: "center", marginBottom: 16 }}>
            <h2 style={{ fontSize: "1.2rem" }}>Mã vận đơn: {delivery.trackingCode}</h2>
            <StatusBadge status={delivery.status} />
          </div>
          <div className="grid-2">
            <div>
              <p><strong>Người gửi:</strong> {delivery.customerName} ({delivery.customerPhone})</p>
              <p><strong>Địa chỉ lấy hàng:</strong> {delivery.pickupAddress}</p>
              <p><strong>Gói dịch vụ:</strong> {delivery.serviceTypeName} ({delivery.estimatedHours} giờ)</p>
              <p><strong>Mô tả kiện hàng:</strong> {delivery.packageDescription || "—"}</p>
            </div>
            <div>
              <p><strong>Người nhận:</strong> {delivery.receiverName} ({delivery.receiverPhone})</p>
              <p><strong>Địa chỉ giao hàng:</strong> {delivery.deliveryAddress}</p>
              <p><strong>Khối lượng:</strong> {delivery.weightKg} kg</p>
              <p><strong>Phí ship:</strong> {formatCurrency(delivery.shippingFee)} | <strong>COD:</strong> {formatCurrency(delivery.codAmount)}</p>
              <p><strong>Tổng thu:</strong> <strong style={{ color: "#1d4ed8" }}>{formatCurrency(delivery.totalAmount)}</strong></p>
              <p><strong>Ngày tạo:</strong> {formatDateTime(delivery.createdAt)}</p>
            </div>
          </div>
        </div>
      )}

      {selectedCustomerId && (
        <div className="card">
          <h2 style={{ fontSize: "1.15rem", marginBottom: 14 }}>
            Lịch sử đơn hàng của khách ({customerDeliveries.length})
          </h2>
          {customerDeliveries.length === 0 ? (
            <p style={{ color: "#64748b" }}>Khách hàng chưa có đơn giao hàng nào.</p>
          ) : (
            <div className="table-wrap">
              <table>
                <thead>
                  <tr>
                    <th>Mã vận đơn</th>
                    <th>Người nhận</th>
                    <th>Gói dịch vụ</th>
                    <th>Phí ship</th>
                    <th>COD</th>
                    <th>Trạng thái</th>
                    <th>Ngày tạo</th>
                  </tr>
                </thead>
                <tbody>
                  {customerDeliveries.map((item) => (
                    <tr key={item.id}>
                      <td>
                        <button
                          type="button"
                          className="btn btn-secondary btn-sm"
                          onClick={() => {
                            setTrackingCode(item.trackingCode);
                            setDelivery(item);
                          }}
                        >
                          {item.trackingCode}
                        </button>
                      </td>
                      <td>
                        <div>{item.receiverName}</div>
                        <small style={{ color: "#64748b" }}>{item.receiverPhone}</small>
                      </td>
                      <td>{item.serviceTypeName}</td>
                      <td>{formatCurrency(item.shippingFee)}</td>
                      <td>{formatCurrency(item.codAmount)}</td>
                      <td><StatusBadge status={item.status} /></td>
                      <td>{formatDateTime(item.createdAt)}</td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
          )}
        </div>
      )}
    </div>
  );
}

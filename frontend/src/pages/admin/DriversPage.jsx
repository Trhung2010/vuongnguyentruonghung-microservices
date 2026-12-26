import { useEffect, useState } from "react";
import { driverService } from "../../services/driverService";
import StatusBadge from "../../components/StatusBadge";
import { extractApiError, formatDateTime, VEHICLE_TYPE_LABELS } from "../../utils/formatters";

const EMPTY_FORM = {
  fullName: "",
  phone: "",
  licenseNumber: "",
  vehicleType: "MOTORBIKE",
  vehiclePlate: "",
  zone: "TP. Hồ Chí Minh",
  status: "AVAILABLE",
};

export default function DriversPage() {
  const [drivers, setDrivers] = useState([]);
  const [keyword, setKeyword] = useState("");
  const [statusFilter, setStatusFilter] = useState("");
  const [form, setForm] = useState(EMPTY_FORM);
  const [editingId, setEditingId] = useState(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");
  const [success, setSuccess] = useState("");

  async function loadDrivers() {
    try {
      setLoading(true);
      const data = await driverService.search({
        keyword: keyword.trim() || undefined,
        status: statusFilter || undefined,
        page: 0,
        size: 50,
      });
      setDrivers(data.items || []);
    } catch (err) {
      setError(extractApiError(err, "Không thể tải danh sách tài xế từ Driver Service."));
    } finally {
      setLoading(false);
    }
  }

  useEffect(() => {
    loadDrivers();
  }, [statusFilter]);

  async function handleSubmit(e) {
    e.preventDefault();
    setError("");
    setSuccess("");
    try {
      if (editingId) {
        await driverService.update(editingId, form);
        setSuccess("Cập nhật thông tin tài xế thành công!");
      } else {
        await driverService.create(form);
        setSuccess("Thêm tài xế mới thành công!");
      }
      setForm(EMPTY_FORM);
      setEditingId(null);
      await loadDrivers();
    } catch (err) {
      setError(extractApiError(err, "Không thể lưu thông tin tài xế."));
    }
  }

  function handleEdit(driver) {
    setEditingId(driver.id);
    setForm({
      fullName: driver.fullName || "",
      phone: driver.phone || "",
      licenseNumber: driver.licenseNumber || "",
      vehicleType: driver.vehicleType || "MOTORBIKE",
      vehiclePlate: driver.vehiclePlate || "",
      zone: driver.zone || "",
      status: driver.status || "AVAILABLE",
    });
    setError("");
    setSuccess("");
  }

  async function handleStatusChange(id, status) {
    setError("");
    setSuccess("");
    try {
      await driverService.updateStatus(id, status);
      setSuccess(`Đã cập nhật trạng thái tài xế #${id} → ${status}`);
      await loadDrivers();
    } catch (err) {
      setError(extractApiError(err, "Không thể cập nhật trạng thái tài xế."));
    }
  }

  async function handleDelete(id, name) {
    if (!window.confirm(`Xác nhận xóa tài xế ${name}?`)) return;
    setError("");
    setSuccess("");
    try {
      await driverService.remove(id);
      setSuccess(`Đã xóa tài xế ${name}.`);
      await loadDrivers();
    } catch (err) {
      setError(extractApiError(err, "Không thể xóa tài xế."));
    }
  }

  return (
    <div>
      <div className="page-header">
        <div>
          <h1 className="page-title">Quản lý Tài xế (Driver Service)</h1>
          <p className="page-subtitle">Dữ liệu lưu trên MySQL thông qua Driver Service (Port 8083)</p>
        </div>
      </div>

      {error && <div className="alert alert-error">{error}</div>}
      {success && <div className="alert alert-success">{success}</div>}

      <div className="card" style={{ marginBottom: 22 }}>
        <h2 style={{ fontSize: "1.1rem", marginBottom: 14 }}>
          {editingId ? `Cập nhật tài xế #${editingId}` : "Thêm tài xế mới"}
        </h2>
        <form onSubmit={handleSubmit}>
          <div className="form-grid">
            <div className="form-group">
              <label>Họ tên tài xế *</label>
              <input
                type="text"
                className="form-control"
                value={form.fullName}
                onChange={(e) => setForm({ ...form, fullName: e.target.value })}
                required
              />
            </div>
            <div className="form-group">
              <label>Số điện thoại *</label>
              <input
                type="text"
                className="form-control"
                placeholder="0931000109"
                value={form.phone}
                onChange={(e) => setForm({ ...form, phone: e.target.value })}
                required
              />
            </div>
            <div className="form-group">
              <label>Số GPLX *</label>
              <input
                type="text"
                className="form-control"
                placeholder="B2-790199"
                value={form.licenseNumber}
                onChange={(e) => setForm({ ...form, licenseNumber: e.target.value })}
                required
              />
            </div>
            <div className="form-group">
              <label>Phương tiện *</label>
              <select
                className="form-control"
                value={form.vehicleType}
                onChange={(e) => setForm({ ...form, vehicleType: e.target.value })}
              >
                <option value="MOTORBIKE">Xe máy</option>
                <option value="VAN">Xe tải nhỏ (Van)</option>
                <option value="TRUCK">Xe tải</option>
              </select>
            </div>
            <div className="form-group">
              <label>Biển số xe *</label>
              <input
                type="text"
                className="form-control"
                placeholder="59X3-12345"
                value={form.vehiclePlate}
                onChange={(e) => setForm({ ...form, vehiclePlate: e.target.value })}
                required
              />
            </div>
            <div className="form-group">
              <label>Khu vực hoạt động *</label>
              <input
                type="text"
                className="form-control"
                value={form.zone}
                onChange={(e) => setForm({ ...form, zone: e.target.value })}
                required
              />
            </div>
            <div className="form-group">
              <label>Trạng thái</label>
              <select
                className="form-control"
                value={form.status}
                onChange={(e) => setForm({ ...form, status: e.target.value })}
              >
                <option value="AVAILABLE">AVAILABLE (Sẵn sàng)</option>
                <option value="BUSY">BUSY (Đang giao)</option>
                <option value="INACTIVE">INACTIVE (Tạm nghỉ)</option>
              </select>
            </div>
          </div>

          <div style={{ display: "flex", gap: 10 }}>
            <button type="submit" className="btn btn-primary">
              {editingId ? "Cập nhật" : "Thêm tài xế"}
            </button>
            {editingId && (
              <button
                type="button"
                className="btn btn-secondary"
                onClick={() => {
                  setEditingId(null);
                  setForm(EMPTY_FORM);
                }}
              >
                Hủy sửa
              </button>
            )}
          </div>
        </form>
      </div>

      <div className="card">
        <div className="page-header" style={{ marginBottom: 14 }}>
          <h2 style={{ fontSize: "1.1rem" }}>Danh sách tài xế ({drivers.length})</h2>
          <div style={{ display: "flex", gap: 10, flexWrap: "wrap" }}>
            <form
              onSubmit={(e) => {
                e.preventDefault();
                loadDrivers();
              }}
              style={{ display: "flex", gap: 8 }}
            >
              <input
                type="text"
                className="form-control"
                style={{ width: 220 }}
                placeholder="Tìm tên, SĐT, biển số..."
                value={keyword}
                onChange={(e) => setKeyword(e.target.value)}
              />
              <button type="submit" className="btn btn-secondary btn-sm">
                Tìm
              </button>
            </form>
            <select
              className="form-control"
              style={{ width: 180 }}
              value={statusFilter}
              onChange={(e) => setStatusFilter(e.target.value)}
            >
              <option value="">Tất cả trạng thái</option>
              <option value="AVAILABLE">Sẵn sàng</option>
              <option value="BUSY">Đang giao hàng</option>
              <option value="INACTIVE">Tạm nghỉ</option>
            </select>
          </div>
        </div>

        {loading ? (
          <p>Đang tải danh sách tài xế...</p>
        ) : (
          <div className="table-wrap">
            <table>
              <thead>
                <tr>
                  <th>ID</th>
                  <th>Họ tên & SĐT</th>
                  <th>GPLX</th>
                  <th>Phương tiện</th>
                  <th>Khu vực</th>
                  <th>Trạng thái</th>
                  <th>Đổi trạng thái</th>
                  <th>Ngày tạo</th>
                  <th>Thao tác</th>
                </tr>
              </thead>
              <tbody>
                {drivers.map((d) => (
                  <tr key={d.id}>
                    <td>{d.id}</td>
                    <td>
                      <strong>{d.fullName}</strong>
                      <div><small style={{ color: "#64748b" }}>{d.phone}</small></div>
                    </td>
                    <td>{d.licenseNumber}</td>
                    <td>
                      <div>{VEHICLE_TYPE_LABELS[d.vehicleType] || d.vehicleType}</div>
                      <small style={{ color: "#64748b" }}>{d.vehiclePlate}</small>
                    </td>
                    <td>{d.zone}</td>
                    <td><StatusBadge status={d.status} type="driver" /></td>
                    <td>
                      <select
                        className="form-control"
                        style={{ minWidth: 135, padding: "4px 8px", fontSize: "0.85rem" }}
                        value={d.status}
                        onChange={(e) => handleStatusChange(d.id, e.target.value)}
                      >
                        <option value="AVAILABLE">AVAILABLE</option>
                        <option value="BUSY">BUSY</option>
                        <option value="INACTIVE">INACTIVE</option>
                      </select>
                    </td>
                    <td>{formatDateTime(d.createdAt)}</td>
                    <td>
                      <div style={{ display: "flex", gap: 6 }}>
                        <button type="button" className="btn btn-primary btn-sm" onClick={() => handleEdit(d)}>
                          Sửa
                        </button>
                        <button type="button" className="btn btn-danger btn-sm" onClick={() => handleDelete(d.id, d.fullName)}>
                          Xóa
                        </button>
                      </div>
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

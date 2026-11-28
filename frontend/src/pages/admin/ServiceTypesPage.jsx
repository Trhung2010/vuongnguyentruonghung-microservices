import { useEffect, useState } from "react";
import { serviceTypeService } from "../../services/serviceTypeService";
import { extractApiError, formatCurrency } from "../../utils/formatters";

const EMPTY_FORM = {
  code: "",
  name: "",
  description: "",
  baseFee: "20000",
  feePerKg: "5000",
  estimatedHours: "24",
  active: true,
};

export default function ServiceTypesPage() {
  const [serviceTypes, setServiceTypes] = useState([]);
  const [form, setForm] = useState(EMPTY_FORM);
  const [editingId, setEditingId] = useState(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");
  const [success, setSuccess] = useState("");

  async function loadServiceTypes() {
    try {
      setLoading(true);
      const data = await serviceTypeService.getAll();
      setServiceTypes(data);
    } catch (err) {
      setError(extractApiError(err, "Không thể tải danh sách gói dịch vụ."));
    } finally {
      setLoading(false);
    }
  }

  useEffect(() => {
    loadServiceTypes();
  }, []);

  async function handleSubmit(e) {
    e.preventDefault();
    setError("");
    setSuccess("");
    const payload = {
      code: form.code,
      name: form.name,
      description: form.description,
      baseFee: Number(form.baseFee),
      feePerKg: Number(form.feePerKg),
      estimatedHours: Number(form.estimatedHours),
      active: Boolean(form.active),
    };

    try {
      if (editingId) {
        await serviceTypeService.update(editingId, payload);
        setSuccess("Cập nhật gói dịch vụ thành công!");
      } else {
        await serviceTypeService.create(payload);
        setSuccess("Thêm gói dịch vụ thành công!");
      }
      setForm(EMPTY_FORM);
      setEditingId(null);
      await loadServiceTypes();
    } catch (err) {
      setError(extractApiError(err, "Không thể lưu gói dịch vụ."));
    }
  }

  function handleEdit(item) {
    setEditingId(item.id);
    setForm({
      code: item.code,
      name: item.name,
      description: item.description || "",
      baseFee: String(item.baseFee),
      feePerKg: String(item.feePerKg),
      estimatedHours: String(item.estimatedHours),
      active: Boolean(item.active),
    });
    setError("");
    setSuccess("");
  }

  async function handleDelete(id) {
    if (!window.confirm("Bạn chắc chắn muốn xóa gói dịch vụ này?")) return;
    setError("");
    setSuccess("");
    try {
      await serviceTypeService.remove(id);
      setSuccess("Đã xóa gói dịch vụ.");
      await loadServiceTypes();
    } catch (err) {
      setError(extractApiError(err, "Không thể xóa gói dịch vụ."));
    }
  }

  return (
    <div>
      <div className="page-header">
        <div>
          <h1 className="page-title">Quản lý Gói dịch vụ vận chuyển</h1>
          <p className="page-subtitle">Dữ liệu lưu trên SQL Server thông qua Delivery Service (Port 8082)</p>
        </div>
      </div>

      {error && <div className="alert alert-error">{error}</div>}
      {success && <div className="alert alert-success">{success}</div>}

      <div className="card" style={{ marginBottom: 22 }}>
        <h2 style={{ fontSize: "1.1rem", marginBottom: 14 }}>
          {editingId ? `Cập nhật gói dịch vụ #${editingId}` : "Thêm gói dịch vụ mới"}
        </h2>
        <form onSubmit={handleSubmit}>
          <div className="form-grid">
            <div className="form-group">
              <label>Mã gói *</label>
              <input
                type="text"
                className="form-control"
                placeholder="EXPRESS"
                value={form.code}
                onChange={(e) => setForm({ ...form, code: e.target.value })}
                required
              />
            </div>
            <div className="form-group">
              <label>Tên gói dịch vụ *</label>
              <input
                type="text"
                className="form-control"
                placeholder="Giao hàng Hỏa tốc"
                value={form.name}
                onChange={(e) => setForm({ ...form, name: e.target.value })}
                required
              />
            </div>
            <div className="form-group">
              <label>Phí cơ bản (VNĐ) *</label>
              <input
                type="number"
                min="0"
                step="1000"
                className="form-control"
                value={form.baseFee}
                onChange={(e) => setForm({ ...form, baseFee: e.target.value })}
                required
              />
            </div>
            <div className="form-group">
              <label>Phụ phí / kg (VNĐ) *</label>
              <input
                type="number"
                min="0"
                step="500"
                className="form-control"
                value={form.feePerKg}
                onChange={(e) => setForm({ ...form, feePerKg: e.target.value })}
                required
              />
            </div>
            <div className="form-group">
              <label>Thời gian dự kiến (giờ) *</label>
              <input
                type="number"
                min="1"
                className="form-control"
                value={form.estimatedHours}
                onChange={(e) => setForm({ ...form, estimatedHours: e.target.value })}
                required
              />
            </div>
            <div className="form-group" style={{ justifyContent: "flex-end" }}>
              <label style={{ display: "flex", alignItems: "center", gap: 8, cursor: "pointer" }}>
                <input
                  type="checkbox"
                  checked={form.active}
                  onChange={(e) => setForm({ ...form, active: e.target.checked })}
                />
                Đang mở phục vụ
              </label>
            </div>
          </div>

          <div className="form-group">
            <label>Mô tả</label>
            <input
              type="text"
              className="form-control"
              value={form.description}
              onChange={(e) => setForm({ ...form, description: e.target.value })}
            />
          </div>

          <div style={{ display: "flex", gap: 10 }}>
            <button type="submit" className="btn btn-primary">
              {editingId ? "Cập nhật" : "Thêm mới"}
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
        <h2 style={{ fontSize: "1.1rem", marginBottom: 14 }}>Danh sách gói dịch vụ ({serviceTypes.length})</h2>
        {loading ? (
          <p>Đang tải...</p>
        ) : (
          <div className="table-wrap">
            <table>
              <thead>
                <tr>
                  <th>ID</th>
                  <th>Mã</th>
                  <th>Tên gói</th>
                  <th>Phí cơ bản</th>
                  <th>Phí/kg</th>
                  <th>Thời gian</th>
                  <th>Trạng thái</th>
                  <th>Thao tác</th>
                </tr>
              </thead>
              <tbody>
                {serviceTypes.map((st) => (
                  <tr key={st.id}>
                    <td>{st.id}</td>
                    <td><strong>{st.code}</strong></td>
                    <td>
                      <div>{st.name}</div>
                      <small style={{ color: "#64748b" }}>{st.description}</small>
                    </td>
                    <td>{formatCurrency(st.baseFee)}</td>
                    <td>{formatCurrency(st.feePerKg)}</td>
                    <td>{st.estimatedHours} giờ</td>
                    <td>
                      <span className={`badge ${st.active ? "badge-success" : "badge-danger"}`}>
                        {st.active ? "Hoạt động" : "Ngừng"}
                      </span>
                    </td>
                    <td>
                      <div style={{ display: "flex", gap: 6 }}>
                        <button type="button" className="btn btn-primary btn-sm" onClick={() => handleEdit(st)}>
                          Sửa
                        </button>
                        <button type="button" className="btn btn-danger btn-sm" onClick={() => handleDelete(st.id)}>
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

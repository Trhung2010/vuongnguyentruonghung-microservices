import { useEffect, useState } from "react";
import { customerService } from "../../services/customerService";
import { addressService } from "../../services/addressService";
import StatusBadge from "../../components/StatusBadge";
import { extractApiError } from "../../utils/formatters";

const EMPTY_CUSTOMER = {
  fullName: "",
  phone: "",
  email: "",
  status: "ACTIVE",
};

const EMPTY_ADDRESS = {
  label: "",
  recipientName: "",
  recipientPhone: "",
  streetAddress: "",
  ward: "",
  district: "",
  city: "",
  isDefault: false,
};

export default function CustomersPage() {
  const [customers, setCustomers] = useState([]);
  const [customerForm, setCustomerForm] = useState(EMPTY_CUSTOMER);
  const [editingCustomerId, setEditingCustomerId] = useState(null);

  const [selectedCustomer, setSelectedCustomer] = useState(null);
  const [addressForm, setAddressForm] = useState(EMPTY_ADDRESS);
  const [editingAddressId, setEditingAddressId] = useState(null);

  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");
  const [success, setSuccess] = useState("");

  async function loadCustomers(keepSelectedId = null) {
    try {
      setLoading(true);
      const data = await customerService.getAll();
      setCustomers(data);
      const targetId = keepSelectedId ?? selectedCustomer?.id;
      if (targetId) {
        const refreshed = data.find((c) => c.id === targetId) || null;
        setSelectedCustomer(refreshed);
      }
    } catch (err) {
      setError(extractApiError(err, "Không thể tải danh sách khách hàng."));
    } finally {
      setLoading(false);
    }
  }

  useEffect(() => {
    loadCustomers();
  }, []);

  async function handleSaveCustomer(e) {
    e.preventDefault();
    setError("");
    setSuccess("");
    try {
      if (editingCustomerId) {
        await customerService.update(editingCustomerId, customerForm);
        setSuccess("Cập nhật khách hàng thành công!");
      } else {
        await customerService.create(customerForm);
        setSuccess("Thêm khách hàng thành công!");
      }
      setCustomerForm(EMPTY_CUSTOMER);
      setEditingCustomerId(null);
      await loadCustomers();
    } catch (err) {
      setError(extractApiError(err, "Không thể lưu khách hàng."));
    }
  }

  function handleEditCustomer(c) {
    setEditingCustomerId(c.id);
    setCustomerForm({
      fullName: c.fullName || "",
      phone: c.phone || "",
      email: c.email || "",
      status: c.status || "ACTIVE",
    });
    setError("");
    setSuccess("");
  }

  async function handleDeleteCustomer(id) {
    if (!window.confirm("Bạn chắc chắn muốn xóa khách hàng này (và các địa chỉ liên quan)?")) return;
    setError("");
    setSuccess("");
    try {
      await customerService.remove(id);
      if (selectedCustomer?.id === id) {
        setSelectedCustomer(null);
      }
      setSuccess("Đã xóa khách hàng.");
      await loadCustomers();
    } catch (err) {
      setError(extractApiError(err, "Không thể xóa khách hàng."));
    }
  }

  async function handleSaveAddress(e) {
    e.preventDefault();
    if (!selectedCustomer) return;
    setError("");
    setSuccess("");

    const payload = {
      ...addressForm,
      customerId: selectedCustomer.id,
    };

    try {
      if (editingAddressId) {
        await addressService.update(editingAddressId, payload);
        setSuccess("Cập nhật địa chỉ thành công!");
      } else {
        await addressService.create(payload);
        setSuccess("Thêm địa chỉ khách hàng thành công!");
      }
      setAddressForm(EMPTY_ADDRESS);
      setEditingAddressId(null);
      await loadCustomers(selectedCustomer.id);
    } catch (err) {
      setError(extractApiError(err, "Không thể lưu địa chỉ."));
    }
  }

  function handleEditAddress(addr) {
    setEditingAddressId(addr.id);
    setAddressForm({
      label: addr.label || "",
      recipientName: addr.recipientName || "",
      recipientPhone: addr.recipientPhone || "",
      streetAddress: addr.streetAddress || "",
      ward: addr.ward || "",
      district: addr.district || "",
      city: addr.city || "",
      isDefault: Boolean(addr.isDefault),
    });
  }

  async function handleDeleteAddress(addrId) {
    if (!window.confirm("Xóa địa chỉ này?")) return;
    setError("");
    setSuccess("");
    try {
      await addressService.remove(addrId);
      setSuccess("Đã xóa địa chỉ.");
      await loadCustomers(selectedCustomer?.id);
    } catch (err) {
      setError(extractApiError(err, "Không thể xóa địa chỉ."));
    }
  }

  return (
    <div>
      <div className="page-header">
        <div>
          <h1 className="page-title">Quản lý Khách hàng & Sổ địa chỉ</h1>
          <p className="page-subtitle">Dữ liệu lưu trên MySQL thông qua Customer Service (Port 8081)</p>
        </div>
      </div>

      {error && <div className="alert alert-error">{error}</div>}
      {success && <div className="alert alert-success">{success}</div>}

      <div className="card" style={{ marginBottom: 22 }}>
        <h2 style={{ fontSize: "1.1rem", marginBottom: 14 }}>
          {editingCustomerId ? `Chỉnh sửa khách hàng #${editingCustomerId}` : "Thêm khách hàng mới"}
        </h2>
        <form onSubmit={handleSaveCustomer}>
          <div className="form-grid">
            <div className="form-group">
              <label>Họ tên *</label>
              <input
                type="text"
                className="form-control"
                value={customerForm.fullName}
                onChange={(e) => setCustomerForm({ ...customerForm, fullName: e.target.value })}
                required
              />
            </div>
            <div className="form-group">
              <label>Số điện thoại *</label>
              <input
                type="text"
                className="form-control"
                placeholder="0901234567"
                value={customerForm.phone}
                onChange={(e) => setCustomerForm({ ...customerForm, phone: e.target.value })}
                required
              />
            </div>
            <div className="form-group">
              <label>Email</label>
              <input
                type="email"
                className="form-control"
                value={customerForm.email}
                onChange={(e) => setCustomerForm({ ...customerForm, email: e.target.value })}
              />
            </div>
            <div className="form-group">
              <label>Trạng thái</label>
              <select
                className="form-control"
                value={customerForm.status}
                onChange={(e) => setCustomerForm({ ...customerForm, status: e.target.value })}
              >
                <option value="ACTIVE">ACTIVE (Hoạt động)</option>
                <option value="INACTIVE">INACTIVE (Tạm khóa)</option>
              </select>
            </div>
          </div>
          <div style={{ display: "flex", gap: 10 }}>
            <button type="submit" className="btn btn-primary">
              {editingCustomerId ? "Cập nhật" : "Thêm mới"}
            </button>
            {editingCustomerId && (
              <button
                type="button"
                className="btn btn-secondary"
                onClick={() => {
                  setEditingCustomerId(null);
                  setCustomerForm(EMPTY_CUSTOMER);
                }}
              >
                Hủy sửa
              </button>
            )}
          </div>
        </form>
      </div>

      <div className="card" style={{ marginBottom: 22 }}>
        <h2 style={{ fontSize: "1.1rem", marginBottom: 14 }}>Danh sách khách hàng ({customers.length})</h2>
        {loading ? (
          <p>Đang tải...</p>
        ) : (
          <div className="table-wrap">
            <table>
              <thead>
                <tr>
                  <th>ID</th>
                  <th>Họ tên</th>
                  <th>Số điện thoại</th>
                  <th>Email</th>
                  <th>Số địa chỉ</th>
                  <th>Trạng thái</th>
                  <th>Thao tác</th>
                </tr>
              </thead>
              <tbody>
                {customers.map((c) => (
                  <tr key={c.id}>
                    <td>{c.id}</td>
                    <td><strong>{c.fullName}</strong></td>
                    <td>{c.phone}</td>
                    <td>{c.email || "—"}</td>
                    <td>
                      <button
                        type="button"
                        className="btn btn-secondary btn-sm"
                        onClick={() => {
                          setSelectedCustomer(c);
                          setEditingAddressId(null);
                          setAddressForm({
                            ...EMPTY_ADDRESS,
                            recipientName: c.fullName,
                            recipientPhone: c.phone,
                          });
                        }}
                      >
                        Sổ địa chỉ ({c.addresses?.length || 0})
                      </button>
                    </td>
                    <td><StatusBadge status={c.status} type="customer" /></td>
                    <td>
                      <div style={{ display: "flex", gap: 6 }}>
                        <button type="button" className="btn btn-primary btn-sm" onClick={() => handleEditCustomer(c)}>
                          Sửa
                        </button>
                        <button type="button" className="btn btn-danger btn-sm" onClick={() => handleDeleteCustomer(c.id)}>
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

      {selectedCustomer && (
        <div className="card">
          <div style={{ display: "flex", justifyContent: "space-between", alignItems: "center", marginBottom: 14 }}>
            <h2 style={{ fontSize: "1.1rem" }}>
              Sổ địa chỉ của khách: {selectedCustomer.fullName} (#{selectedCustomer.id})
            </h2>
            <button type="button" className="btn btn-secondary btn-sm" onClick={() => setSelectedCustomer(null)}>
              Đóng
            </button>
          </div>

          <form onSubmit={handleSaveAddress} style={{ marginBottom: 18 }}>
            <div className="form-grid">
              <div className="form-group">
                <label>Nhãn (Kho, Nhà riêng...)</label>
                <input
                  type="text"
                  className="form-control"
                  value={addressForm.label}
                  onChange={(e) => setAddressForm({ ...addressForm, label: e.target.value })}
                />
              </div>
              <div className="form-group">
                <label>Người liên hệ *</label>
                <input
                  type="text"
                  className="form-control"
                  value={addressForm.recipientName}
                  onChange={(e) => setAddressForm({ ...addressForm, recipientName: e.target.value })}
                  required
                />
              </div>
              <div className="form-group">
                <label>SĐT liên hệ *</label>
                <input
                  type="text"
                  className="form-control"
                  value={addressForm.recipientPhone}
                  onChange={(e) => setAddressForm({ ...addressForm, recipientPhone: e.target.value })}
                  required
                />
              </div>
              <div className="form-group">
                <label>Số nhà / Đường *</label>
                <input
                  type="text"
                  className="form-control"
                  value={addressForm.streetAddress}
                  onChange={(e) => setAddressForm({ ...addressForm, streetAddress: e.target.value })}
                  required
                />
              </div>
              <div className="form-group">
                <label>Phường / Xã</label>
                <input
                  type="text"
                  className="form-control"
                  value={addressForm.ward}
                  onChange={(e) => setAddressForm({ ...addressForm, ward: e.target.value })}
                />
              </div>
              <div className="form-group">
                <label>Quận / Huyện</label>
                <input
                  type="text"
                  className="form-control"
                  value={addressForm.district}
                  onChange={(e) => setAddressForm({ ...addressForm, district: e.target.value })}
                />
              </div>
              <div className="form-group">
                <label>Tỉnh / Thành phố *</label>
                <input
                  type="text"
                  className="form-control"
                  value={addressForm.city}
                  onChange={(e) => setAddressForm({ ...addressForm, city: e.target.value })}
                  required
                />
              </div>
              <div className="form-group" style={{ justifyContent: "flex-end" }}>
                <label style={{ display: "flex", alignItems: "center", gap: 8, cursor: "pointer" }}>
                  <input
                    type="checkbox"
                    checked={addressForm.isDefault}
                    onChange={(e) => setAddressForm({ ...addressForm, isDefault: e.target.checked })}
                  />
                  Đặt làm mặc định
                </label>
              </div>
            </div>
            <div style={{ display: "flex", gap: 10 }}>
              <button type="submit" className="btn btn-primary btn-sm">
                {editingAddressId ? "Cập nhật địa chỉ" : "+ Thêm địa chỉ"}
              </button>
              {editingAddressId && (
                <button
                  type="button"
                  className="btn btn-secondary btn-sm"
                  onClick={() => {
                    setEditingAddressId(null);
                    setAddressForm(EMPTY_ADDRESS);
                  }}
                >
                  Hủy
                </button>
              )}
            </div>
          </form>

          <div className="table-wrap">
            <table>
              <thead>
                <tr>
                  <th>Nhãn</th>
                  <th>Liên hệ</th>
                  <th>Địa chỉ đầy đủ</th>
                  <th>Mặc định</th>
                  <th>Thao tác</th>
                </tr>
              </thead>
              <tbody>
                {(selectedCustomer.addresses || []).map((addr) => (
                  <tr key={addr.id}>
                    <td>{addr.label || "—"}</td>
                    <td>{addr.recipientName} ({addr.recipientPhone})</td>
                    <td>{addr.fullAddress}</td>
                    <td>{addr.isDefault ? <span className="badge badge-success">Mặc định</span> : "—"}</td>
                    <td>
                      <div style={{ display: "flex", gap: 6 }}>
                        <button type="button" className="btn btn-primary btn-sm" onClick={() => handleEditAddress(addr)}>
                          Sửa
                        </button>
                        <button type="button" className="btn btn-danger btn-sm" onClick={() => handleDeleteAddress(addr.id)}>
                          Xóa
                        </button>
                      </div>
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        </div>
      )}
    </div>
  );
}

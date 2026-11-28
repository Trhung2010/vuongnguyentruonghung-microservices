import { useEffect, useMemo, useState } from "react";
import { useNavigate, useSearchParams } from "react-router-dom";
import { customerService } from "../../services/customerService";
import { serviceTypeService } from "../../services/serviceTypeService";
import { deliveryService } from "../../services/deliveryService";
import ServiceTypeCard from "../../components/ServiceTypeCard";
import { extractApiError, formatCurrency } from "../../utils/formatters";

export default function CreateDeliveryPage() {
  const [searchParams] = useSearchParams();
  const navigate = useNavigate();

  const [customers, setCustomers] = useState([]);
  const [serviceTypes, setServiceTypes] = useState([]);
  const [loadingInit, setLoadingInit] = useState(true);
  const [submitting, setSubmitting] = useState(false);
  const [error, setError] = useState("");

  const [form, setForm] = useState({
    customerId: "",
    customerAddressId: "",
    pickupAddress: "",
    serviceTypeId: searchParams.get("serviceTypeId") || "",
    receiverName: "",
    receiverPhone: "",
    deliveryAddress: "",
    packageDescription: "",
    weightKg: "1.0",
    codAmount: "0",
    note: "",
  });

  useEffect(() => {
    async function loadInitialData() {
      try {
        setLoadingInit(true);
        const [customerList, typeList] = await Promise.all([
          customerService.getAll(),
          serviceTypeService.getAll(),
        ]);
        const activeCustomers = customerList.filter((c) => c.status === "ACTIVE");
        const activeTypes = typeList.filter((t) => t.active);

        setCustomers(activeCustomers);
        setServiceTypes(activeTypes);

        setForm((prev) => {
          const defaultCustomer = activeCustomers[0];
          const defaultAddr =
            defaultCustomer?.addresses?.find((a) => a.isDefault) || defaultCustomer?.addresses?.[0];
          const preferredTypeId = prev.serviceTypeId || (activeTypes[0]?.id ? String(activeTypes[0].id) : "");

          return {
            ...prev,
            customerId: defaultCustomer ? String(defaultCustomer.id) : "",
            customerAddressId: defaultAddr ? String(defaultAddr.id) : "",
            pickupAddress: defaultAddr ? defaultAddr.fullAddress : "",
            serviceTypeId: preferredTypeId,
          };
        });
      } catch (err) {
        setError(extractApiError(err, "Không thể tải dữ liệu khách hàng hoặc gói dịch vụ."));
      } finally {
        setLoadingInit(false);
      }
    }
    loadInitialData();
  }, []);

  const selectedCustomer = useMemo(
    () => customers.find((c) => String(c.id) === String(form.customerId)),
    [customers, form.customerId]
  );

  const selectedServiceType = useMemo(
    () => serviceTypes.find((s) => String(s.id) === String(form.serviceTypeId)),
    [serviceTypes, form.serviceTypeId]
  );

  const estimatedShippingFee = useMemo(() => {
    if (!selectedServiceType) return 0;
    const weight = Number(form.weightKg) || 0;
    return Math.round(
      Number(selectedServiceType.baseFee) + Number(selectedServiceType.feePerKg) * weight
    );
  }, [selectedServiceType, form.weightKg]);

  const estimatedTotal = estimatedShippingFee + (Number(form.codAmount) || 0);

  function handleCustomerChange(customerId) {
    const cust = customers.find((c) => String(c.id) === String(customerId));
    const defaultAddr = cust?.addresses?.find((a) => a.isDefault) || cust?.addresses?.[0];
    setForm((prev) => ({
      ...prev,
      customerId,
      customerAddressId: defaultAddr ? String(defaultAddr.id) : "",
      pickupAddress: defaultAddr ? defaultAddr.fullAddress : "",
    }));
  }

  function handleAddressChange(addressId) {
    const addr = selectedCustomer?.addresses?.find((a) => String(a.id) === String(addressId));
    setForm((prev) => ({
      ...prev,
      customerAddressId: addressId,
      pickupAddress: addr ? addr.fullAddress : prev.pickupAddress,
    }));
  }

  async function handleSubmit(e) {
    e.preventDefault();
    setError("");

    const payload = {
      customerId: Number(form.customerId),
      customerAddressId: form.customerAddressId ? Number(form.customerAddressId) : null,
      serviceTypeId: Number(form.serviceTypeId),
      pickupAddress: form.pickupAddress,
      receiverName: form.receiverName,
      receiverPhone: form.receiverPhone,
      deliveryAddress: form.deliveryAddress,
      packageDescription: form.packageDescription,
      weightKg: Number(form.weightKg),
      codAmount: Number(form.codAmount),
      note: form.note,
    };

    try {
      setSubmitting(true);
      const created = await deliveryService.create(payload);
      navigate("/delivery-success", { state: { delivery: created } });
    } catch (err) {
      setError(extractApiError(err, "Không thể tạo đơn giao hàng."));
    } finally {
      setSubmitting(false);
    }
  }

  if (loadingInit) {
    return <div className="card">Đang tải thông tin khách hàng và gói cước...</div>;
  }

  return (
    <div>
      <div className="page-header">
        <div>
          <h1 className="page-title">Tạo đơn giao hàng mới</h1>
          <p className="page-subtitle">
            Delivery Service sẽ gọi Customer Service qua RestClient để xác thực thông tin người gửi trước khi tính cước & lưu vận đơn.
          </p>
        </div>
      </div>

      {error && <div className="alert alert-error">{error}</div>}

      <form onSubmit={handleSubmit} className="split-layout">
        <div className="card">
          <h2 style={{ fontSize: "1.15rem", marginBottom: 16 }}>1. Thông tin người gửi (Customer Service)</h2>

          <div className="form-grid">
            <div className="form-group">
              <label>Khách hàng gửi *</label>
              <select
                className="form-control"
                value={form.customerId}
                onChange={(e) => handleCustomerChange(e.target.value)}
                required
              >
                <option value="">-- Chọn khách hàng --</option>
                {customers.map((c) => (
                  <option key={c.id} value={c.id}>
                    {c.fullName} ({c.phone})
                  </option>
                ))}
              </select>
            </div>

            <div className="form-group">
              <label>Chọn từ sổ địa chỉ</label>
              <select
                className="form-control"
                value={form.customerAddressId}
                onChange={(e) => handleAddressChange(e.target.value)}
              >
                <option value="">-- Nhập địa chỉ thủ công --</option>
                {(selectedCustomer?.addresses || []).map((addr) => (
                  <option key={addr.id} value={addr.id}>
                    {addr.label ? `[${addr.label}] ` : ""}
                    {addr.fullAddress}
                  </option>
                ))}
              </select>
            </div>
          </div>

          <div className="form-group">
            <label>Địa chỉ lấy hàng *</label>
            <input
              type="text"
              className="form-control"
              value={form.pickupAddress}
              onChange={(e) =>
                setForm((prev) => ({ ...prev, pickupAddress: e.target.value, customerAddressId: "" }))
              }
              placeholder="Số nhà, đường, phường/xã, quận/huyện, tỉnh/thành..."
              required
            />
          </div>

          <hr style={{ border: "none", borderTop: "1px solid #e2e8f0", margin: "20px 0" }} />

          <h2 style={{ fontSize: "1.15rem", marginBottom: 16 }}>2. Thông tin người nhận & kiện hàng</h2>

          <div className="form-grid">
            <div className="form-group">
              <label>Họ tên người nhận *</label>
              <input
                type="text"
                className="form-control"
                value={form.receiverName}
                onChange={(e) => setForm((prev) => ({ ...prev, receiverName: e.target.value }))}
                placeholder="Ví dụ: Lê Minh Tâm"
                required
              />
            </div>

            <div className="form-group">
              <label>SĐT người nhận *</label>
              <input
                type="text"
                className="form-control"
                value={form.receiverPhone}
                onChange={(e) => setForm((prev) => ({ ...prev, receiverPhone: e.target.value }))}
                placeholder="0912345678"
                required
              />
            </div>
          </div>

          <div className="form-group">
            <label>Địa chỉ giao hàng *</label>
            <input
              type="text"
              className="form-control"
              value={form.deliveryAddress}
              onChange={(e) => setForm((prev) => ({ ...prev, deliveryAddress: e.target.value }))}
              placeholder="Địa chỉ nhận hàng chi tiết..."
              required
            />
          </div>

          <div className="form-grid">
            <div className="form-group">
              <label>Khối lượng (kg) *</label>
              <input
                type="number"
                step="0.1"
                min="0.1"
                className="form-control"
                value={form.weightKg}
                onChange={(e) => setForm((prev) => ({ ...prev, weightKg: e.target.value }))}
                required
              />
            </div>

            <div className="form-group">
              <label>Tiền thu hộ COD (VNĐ) *</label>
              <input
                type="number"
                step="1000"
                min="0"
                className="form-control"
                value={form.codAmount}
                onChange={(e) => setForm((prev) => ({ ...prev, codAmount: e.target.value }))}
                required
              />
            </div>
          </div>

          <div className="form-group">
            <label>Mô tả hàng hóa</label>
            <input
              type="text"
              className="form-control"
              value={form.packageDescription}
              onChange={(e) => setForm((prev) => ({ ...prev, packageDescription: e.target.value }))}
              placeholder="Ví dụ: Quần áo, linh kiện điện tử..."
            />
          </div>

          <div className="form-group">
            <label>Ghi chú cho tài xế</label>
            <textarea
              rows={2}
              className="form-control"
              value={form.note}
              onChange={(e) => setForm((prev) => ({ ...prev, note: e.target.value }))}
              placeholder="Ví dụ: Hàng dễ vỡ, gọi trước khi giao..."
            />
          </div>

          <h2 style={{ fontSize: "1.15rem", margin: "20px 0 12px" }}>3. Chọn gói dịch vụ vận chuyển</h2>
          <div className="grid-2">
            {serviceTypes.map((st) => (
              <ServiceTypeCard
                key={st.id}
                serviceType={st}
                selected={String(st.id) === String(form.serviceTypeId)}
                onSelect={(item) => setForm((prev) => ({ ...prev, serviceTypeId: String(item.id) }))}
              />
            ))}
          </div>
        </div>

        <aside className="card" style={{ position: "sticky", top: 20 }}>
          <h2 style={{ fontSize: "1.15rem", marginBottom: 14 }}>Tóm tắt đơn giao hàng</h2>
          <div className="summary-row">
            <span>Người gửi:</span>
            <strong>{selectedCustomer?.fullName || "Chưa chọn"}</strong>
          </div>
          <div className="summary-row">
            <span>SĐT người gửi:</span>
            <span>{selectedCustomer?.phone || "—"}</span>
          </div>
          <div className="summary-row">
            <span>Gói dịch vụ:</span>
            <strong>{selectedServiceType?.name || "Chưa chọn"}</strong>
          </div>
          <div className="summary-row">
            <span>Khối lượng:</span>
            <span>{form.weightKg || 0} kg</span>
          </div>
          <div className="summary-row">
            <span>Phí vận chuyển dự kiến:</span>
            <strong>{formatCurrency(estimatedShippingFee)}</strong>
          </div>
          <div className="summary-row">
            <span>Tiền thu hộ (COD):</span>
            <span>{formatCurrency(form.codAmount)}</span>
          </div>
          <div className="summary-total">
            <span>Tổng thu người nhận:</span>
            <span>{formatCurrency(estimatedTotal)}</span>
          </div>

          <button
            type="submit"
            className="btn btn-primary"
            style={{ width: "100%", marginTop: 18, padding: "12px 16px" }}
            disabled={submitting || !form.customerId || !form.serviceTypeId}
          >
            {submitting ? "Đang xử lý đơn..." : "Xác nhận tạo đơn giao hàng"}
          </button>
        </aside>
      </form>
    </div>
  );
}

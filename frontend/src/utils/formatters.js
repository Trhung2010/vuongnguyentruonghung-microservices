export function formatCurrency(value) {
  if (value === null || value === undefined || Number.isNaN(Number(value))) {
    return "0 đ";
  }
  return new Intl.NumberFormat("vi-VN").format(Number(value)) + " đ";
}

export function formatDateTime(value) {
  if (!value) return "—";
  const date = new Date(value);
  if (Number.isNaN(date.getTime())) return value;
  return date.toLocaleString("vi-VN");
}

export const DELIVERY_STATUS_META = {
  PENDING: { label: "Chờ xác nhận", className: "badge-warning" },
  CONFIRMED: { label: "Đã xác nhận", className: "badge-info" },
  IN_TRANSIT: { label: "Đang giao hàng", className: "badge-primary" },
  DELIVERED: { label: "Đã giao thành công", className: "badge-success" },
  CANCELLED: { label: "Đã hủy", className: "badge-danger" },
};

export const CUSTOMER_STATUS_META = {
  ACTIVE: { label: "Hoạt động", className: "badge-success" },
  INACTIVE: { label: "Tạm khóa", className: "badge-danger" },
};

export const DRIVER_STATUS_META = {
  AVAILABLE: { label: "Sẵn sàng", className: "badge-success" },
  BUSY: { label: "Đang giao hàng", className: "badge-warning" },
  INACTIVE: { label: "Nghỉ / Tạm khóa", className: "badge-danger" },
};

export const ASSIGNMENT_STATUS_META = {
  WAITING_ASSIGNMENT: { label: "Chờ phân công", className: "badge-warning" },
  ASSIGNED: { label: "Đã phân công", className: "badge-info" },
  IN_TRANSIT: { label: "Đang vận chuyển", className: "badge-primary" },
  COMPLETED: { label: "Hoàn thành", className: "badge-success" },
  CANCELLED: { label: "Đã hủy", className: "badge-danger" },
};

export const PAYMENT_STATUS_META = {
  UNPAID: { label: "Chưa thanh toán", className: "badge-warning" },
  PAID: { label: "Đã thanh toán", className: "badge-success" },
  REFUNDED: { label: "Đã hoàn tiền", className: "badge-info" },
  CANCELLED: { label: "Đã hủy", className: "badge-danger" },
};

export const VEHICLE_TYPE_LABELS = {
  MOTORBIKE: "Xe máy",
  VAN: "Xe tải nhỏ (Van)",
  TRUCK: "Xe tải",
};

export const PAYMENT_METHOD_LABELS = {
  COD: "Thu hộ COD",
  BANK_TRANSFER: "Chuyển khoản",
  EWALLET: "Ví điện tử",
};

export function extractApiError(error, fallbackMessage = "Có lỗi xảy ra!") {
  const data = error?.response?.data;
  if (!data) {
    return error?.message || fallbackMessage;
  }
  if (data.errors && typeof data.errors === "object") {
    const details = Object.entries(data.errors)
      .map(([field, msg]) => `${field}: ${msg}`)
      .join("\n");
    return `${data.message || "Dữ liệu không hợp lệ"}\n${details}`;
  }
  return data.message || fallbackMessage;
}

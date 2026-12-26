import { useState } from "react";
import { NavLink, Outlet } from "react-router-dom";
import { getCurrentUser, getMockUsers, switchMockRole } from "../services/authService";

export default function AdminLayout() {
  const [currentUser, setCurrentUser] = useState(() => getCurrentUser());
  const mockUsers = getMockUsers();

  function handleRoleChange(e) {
    setCurrentUser(switchMockRole(e.target.value));
  }

  return (
    <div className="admin-shell">
      <aside className="admin-sidebar">
        <div className="admin-brand">🚚 FastShip Admin</div>

        <div
          style={{
            background: "rgba(255,255,255,0.06)",
            border: "1px solid #1e293b",
            borderRadius: 8,
            padding: "10px 12px",
            marginBottom: 14,
            fontSize: "0.83rem",
          }}
        >
          <div style={{ color: "#94a3b8", marginBottom: 4 }}>Mock Auth (Lab 05)</div>
          <div style={{ fontWeight: 600, color: "#fff" }}>{currentUser.fullName}</div>
          <div style={{ display: "flex", alignItems: "center", justifyContent: "space-between", marginTop: 6 }}>
            <span className="badge badge-info">{currentUser.role}</span>
            <select
              aria-label="Chọn vai trò"
              value={currentUser.role}
              onChange={handleRoleChange}
              style={{
                background: "#1e293b",
                color: "#fff",
                border: "1px solid #334155",
                borderRadius: 5,
                padding: "2px 6px",
                fontSize: "0.78rem",
              }}
            >
              {mockUsers.map((u) => (
                <option key={u.role} value={u.role}>
                  {u.role}
                </option>
              ))}
            </select>
          </div>
        </div>

        <nav className="admin-menu">
          <NavLink
            to="/admin"
            end
            className={({ isActive }) => `admin-menu-item ${isActive ? "active" : ""}`}
          >
            Tổng quan (Dashboard)
          </NavLink>
          <NavLink
            to="/admin/customers"
            className={({ isActive }) => `admin-menu-item ${isActive ? "active" : ""}`}
          >
            Quản lý Khách hàng
          </NavLink>
          <NavLink
            to="/admin/service-types"
            className={({ isActive }) => `admin-menu-item ${isActive ? "active" : ""}`}
          >
            Gói dịch vụ vận chuyển
          </NavLink>
          <NavLink
            to="/admin/deliveries"
            className={({ isActive }) => `admin-menu-item ${isActive ? "active" : ""}`}
          >
            Quản lý Đơn giao hàng
          </NavLink>
          <NavLink
            to="/admin/drivers"
            className={({ isActive }) => `admin-menu-item ${isActive ? "active" : ""}`}
          >
            Quản lý Tài xế
          </NavLink>
          <NavLink
            to="/admin/assignments"
            className={({ isActive }) => `admin-menu-item ${isActive ? "active" : ""}`}
          >
            Điều phối & Phân công
          </NavLink>
          <NavLink
            to="/admin/payments"
            className={({ isActive }) => `admin-menu-item ${isActive ? "active" : ""}`}
          >
            Quản lý Thanh toán / COD
          </NavLink>
        </nav>

        <NavLink to="/" className="admin-menu-item" style={{ borderTop: "1px solid #1e293b", paddingTop: 14 }}>
          ← Về trang Khách hàng
        </NavLink>
      </aside>

      <main className="admin-content">
        <Outlet />
      </main>
    </div>
  );
}

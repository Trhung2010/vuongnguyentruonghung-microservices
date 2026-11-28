import { NavLink, Outlet } from "react-router-dom";

export default function AdminLayout() {
  return (
    <div className="admin-shell">
      <aside className="admin-sidebar">
        <div className="admin-brand">🚚 FastShip Admin</div>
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

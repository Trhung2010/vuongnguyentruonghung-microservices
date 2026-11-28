import { NavLink } from "react-router-dom";

export default function Header() {
  return (
    <header className="top-header">
      <div className="header-inner">
        <NavLink to="/" className="brand">
          <span>🚚</span>
          <span>FastShip Express</span>
        </NavLink>

        <nav className="nav-links">
          <NavLink
            to="/"
            end
            className={({ isActive }) => `nav-link ${isActive ? "active" : ""}`}
          >
            Trang chủ
          </NavLink>
          <NavLink
            to="/create-delivery"
            className={({ isActive }) => `nav-link ${isActive ? "active" : ""}`}
          >
            Tạo đơn giao hàng
          </NavLink>
          <NavLink
            to="/tracking"
            className={({ isActive }) => `nav-link ${isActive ? "active" : ""}`}
          >
            Tra cứu vận đơn
          </NavLink>
          <NavLink to="/admin" className="nav-link nav-link-admin">
            Quản trị (Admin)
          </NavLink>
        </nav>
      </div>
    </header>
  );
}

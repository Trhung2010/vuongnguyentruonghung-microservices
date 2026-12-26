import { useState } from "react";
import { NavLink } from "react-router-dom";
import { getCurrentUser, getMockUsers, switchMockRole } from "../services/authService";

export default function Header() {
  const [currentUser, setCurrentUser] = useState(() => getCurrentUser());
  const mockUsers = getMockUsers();

  function handleRoleChange(e) {
    const updated = switchMockRole(e.target.value);
    setCurrentUser(updated);
  }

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

          <div
            style={{
              display: "flex",
              alignItems: "center",
              gap: 8,
              background: "rgba(255,255,255,0.12)",
              padding: "4px 10px",
              borderRadius: 8,
              fontSize: "0.85rem",
            }}
            title="Tài khoản giả lập (Mock Authentication - Lab 05)"
          >
            <span>👤 {currentUser.fullName}</span>
            <select
              aria-label="Chuyển vai trò giả lập"
              value={currentUser.role}
              onChange={handleRoleChange}
              style={{
                background: "#0f172a",
                color: "#fff",
                border: "1px solid rgba(255,255,255,0.3)",
                borderRadius: 5,
                padding: "2px 6px",
                fontSize: "0.8rem",
              }}
            >
              {mockUsers.map((u) => (
                <option key={u.role} value={u.role}>
                  {u.role}
                </option>
              ))}
            </select>
          </div>
        </nav>
      </div>
    </header>
  );
}

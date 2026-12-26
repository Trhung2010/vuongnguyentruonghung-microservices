import { useEffect, useState } from "react";
import { Link, useNavigate } from "react-router-dom";
import { serviceTypeService } from "../../services/serviceTypeService";
import ServiceTypeCard from "../../components/ServiceTypeCard";
import { extractApiError } from "../../utils/formatters";

export default function HomePage() {
  const [serviceTypes, setServiceTypes] = useState([]);
  const [trackingInput, setTrackingInput] = useState("");
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");
  const navigate = useNavigate();

  useEffect(() => {
    async function load() {
      try {
        setLoading(true);
        const data = await serviceTypeService.getAll();
        setServiceTypes(data.filter((item) => item.active));
      } catch (err) {
        setError(extractApiError(err, "Không thể tải danh sách gói dịch vụ từ Delivery Service."));
      } finally {
        setLoading(false);
      }
    }
    load();
  }, []);

  function handleQuickTrack(e) {
    e.preventDefault();
    if (!trackingInput.trim()) return;
    navigate(`/tracking?code=${encodeURIComponent(trackingInput.trim())}`);
  }

  return (
    <div>
      <section className="hero-box">
        <h1>Dịch vụ Vận chuyển & Giao hàng Nhanh</h1>
        <p>
          Hệ thống quản lý vận chuyển theo kiến trúc 5 Microservices: Customer (8081), Delivery (8082), Driver (8083),
          Assignment (8084) và Payment (8085), giao tiếp đồng bộ qua RestClient và bất đồng bộ qua RabbitMQ.
        </p>
        <div className="hero-actions">
          <Link to="/create-delivery" className="btn btn-success">
            + Tạo đơn giao hàng ngay
          </Link>
          <Link to="/tracking" className="btn btn-outline">
            Tra cứu vận đơn
          </Link>
        </div>
      </section>

      <section className="card" style={{ marginBottom: 28 }}>
        <h2 style={{ fontSize: "1.15rem", marginBottom: 12 }}>Tra cứu nhanh theo mã vận đơn</h2>
        <form onSubmit={handleQuickTrack} style={{ display: "flex", gap: 10, flexWrap: "wrap" }}>
          <input
            type="text"
            className="form-control"
            style={{ maxWidth: 420 }}
            placeholder="Nhập mã vận đơn (ví dụ: DLV-261128-A10001)..."
            value={trackingInput}
            onChange={(e) => setTrackingInput(e.target.value)}
          />
          <button type="submit" className="btn btn-primary">
            Tra cứu
          </button>
        </form>
      </section>

      <section>
        <div className="page-header">
          <div>
            <h2 className="page-title" style={{ fontSize: "1.35rem" }}>
              Bảng giá các gói dịch vụ vận chuyển
            </h2>
            <p className="page-subtitle">Lựa chọn gói cước phù hợp khi tạo đơn giao hàng</p>
          </div>
          <Link to="/create-delivery" className="btn btn-primary">
            Đặt giao hàng
          </Link>
        </div>

        {error && <div className="alert alert-error">{error}</div>}
        {loading ? (
          <div className="card">Đang tải danh sách gói dịch vụ...</div>
        ) : (
          <div className="grid-3">
            {serviceTypes.map((st) => (
              <ServiceTypeCard
                key={st.id}
                serviceType={st}
                onSelect={() => navigate(`/create-delivery?serviceTypeId=${st.id}`)}
              />
            ))}
          </div>
        )}
      </section>
    </div>
  );
}

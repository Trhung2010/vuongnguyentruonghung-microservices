import { BrowserRouter, Route, Routes } from "react-router-dom";
import ClientLayout from "../layouts/ClientLayout";
import AdminLayout from "../layouts/AdminLayout";
import HomePage from "../pages/client/HomePage";
import CreateDeliveryPage from "../pages/client/CreateDeliveryPage";
import TrackingPage from "../pages/client/TrackingPage";
import DeliverySuccessPage from "../pages/client/DeliverySuccessPage";
import DashboardPage from "../pages/admin/DashboardPage";
import CustomersPage from "../pages/admin/CustomersPage";
import ServiceTypesPage from "../pages/admin/ServiceTypesPage";
import DeliveriesPage from "../pages/admin/DeliveriesPage";
import DriversPage from "../pages/admin/DriversPage";
import AssignmentsPage from "../pages/admin/AssignmentsPage";
import PaymentsPage from "../pages/admin/PaymentsPage";

export default function AppRoutes() {
  return (
    <BrowserRouter>
      <Routes>
        <Route element={<ClientLayout />}>
          <Route path="/" element={<HomePage />} />
          <Route path="/create-delivery" element={<CreateDeliveryPage />} />
          <Route path="/tracking" element={<TrackingPage />} />
          <Route path="/delivery-success" element={<DeliverySuccessPage />} />
        </Route>

        <Route path="/admin" element={<AdminLayout />}>
          <Route index element={<DashboardPage />} />
          <Route path="customers" element={<CustomersPage />} />
          <Route path="service-types" element={<ServiceTypesPage />} />
          <Route path="deliveries" element={<DeliveriesPage />} />
          <Route path="drivers" element={<DriversPage />} />
          <Route path="assignments" element={<AssignmentsPage />} />
          <Route path="payments" element={<PaymentsPage />} />
        </Route>
      </Routes>
    </BrowserRouter>
  );
}

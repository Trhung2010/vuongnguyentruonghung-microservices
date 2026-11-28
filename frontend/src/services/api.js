import axios from "axios";

// Kết nối Customer Service (Port 8081 - MySQL)
export const customerApi = axios.create({
  baseURL: import.meta.env.VITE_CUSTOMER_API_URL || "http://localhost:8081/api",
  timeout: 10000,
});

// Kết nối Delivery Service (Port 8082 - SQL Server)
export const deliveryApi = axios.create({
  baseURL: import.meta.env.VITE_DELIVERY_API_URL || "http://localhost:8082/api",
  timeout: 10000,
});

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

// Kết nối Driver Service (Port 8083 - MySQL)
export const driverApi = axios.create({
  baseURL: import.meta.env.VITE_DRIVER_API_URL || "http://localhost:8083/api",
  timeout: 10000,
});

// Kết nối Assignment Service (Port 8084 - SQL Server)
export const assignmentApi = axios.create({
  baseURL: import.meta.env.VITE_ASSIGNMENT_API_URL || "http://localhost:8084/api",
  timeout: 10000,
});

// Kết nối Payment Service (Port 8085 - MySQL)
export const paymentApi = axios.create({
  baseURL: import.meta.env.VITE_PAYMENT_API_URL || "http://localhost:8085/api",
  timeout: 10000,
});

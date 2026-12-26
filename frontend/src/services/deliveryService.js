import { deliveryApi } from "./api";

export const deliveryService = {
  getAll: async () => {
    const response = await deliveryApi.get("/deliveries");
    return response.data;
  },
  search: async (params) => {
    const response = await deliveryApi.get("/deliveries/search", { params });
    return response.data;
  },
  triggerReminderScheduler: async () => {
    const response = await deliveryApi.post("/deliveries/scheduler/run");
    return response.data;
  },
  getById: async (id) => {
    const response = await deliveryApi.get(`/deliveries/${id}`);
    return response.data;
  },
  getByTrackingCode: async (trackingCode) => {
    const response = await deliveryApi.get(`/deliveries/tracking/${encodeURIComponent(trackingCode)}`);
    return response.data;
  },
  getByCustomer: async (customerId) => {
    const response = await deliveryApi.get(`/deliveries/customer/${customerId}`);
    return response.data;
  },
  create: async (data) => {
    const response = await deliveryApi.post("/deliveries", data);
    return response.data;
  },
  update: async (id, data) => {
    const response = await deliveryApi.put(`/deliveries/${id}`, data);
    return response.data;
  },
  updateStatus: async (id, status) => {
    const response = await deliveryApi.patch(`/deliveries/${id}/status`, { status });
    return response.data;
  },
  remove: async (id) => {
    await deliveryApi.delete(`/deliveries/${id}`);
  },
};

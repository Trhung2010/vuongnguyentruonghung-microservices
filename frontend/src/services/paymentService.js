import { paymentApi } from "./api";

export const paymentService = {
  getAll: async () => {
    const response = await paymentApi.get("/payments");
    return response.data;
  },
  search: async (params) => {
    const response = await paymentApi.get("/payments/search", { params });
    return response.data;
  },
  getById: async (id) => {
    const response = await paymentApi.get(`/payments/${id}`);
    return response.data;
  },
  getByDeliveryId: async (deliveryId) => {
    const response = await paymentApi.get(`/payments/delivery/${deliveryId}`);
    return response.data;
  },
  create: async (data) => {
    const response = await paymentApi.post("/payments", data);
    return response.data;
  },
  confirmPaid: async (id, data) => {
    const response = await paymentApi.patch(`/payments/${id}/pay`, data);
    return response.data;
  },
  remove: async (id) => {
    await paymentApi.delete(`/payments/${id}`);
  },
};

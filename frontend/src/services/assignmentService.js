import { assignmentApi } from "./api";

export const assignmentService = {
  getAll: async () => {
    const response = await assignmentApi.get("/assignments");
    return response.data;
  },
  search: async (params) => {
    const response = await assignmentApi.get("/assignments/search", { params });
    return response.data;
  },
  getById: async (id) => {
    const response = await assignmentApi.get(`/assignments/${id}`);
    return response.data;
  },
  getByDeliveryId: async (deliveryId) => {
    const response = await assignmentApi.get(`/assignments/delivery/${deliveryId}`);
    return response.data;
  },
  createOrAssign: async (data) => {
    const response = await assignmentApi.post("/assignments", data);
    return response.data;
  },
  assignDriver: async (id, data) => {
    const response = await assignmentApi.patch(`/assignments/${id}/assign`, data);
    return response.data;
  },
  updateStatus: async (id, status) => {
    const response = await assignmentApi.patch(`/assignments/${id}/status`, { status });
    return response.data;
  },
  remove: async (id) => {
    await assignmentApi.delete(`/assignments/${id}`);
  },
};

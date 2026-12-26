import { driverApi } from "./api";

export const driverService = {
  getAll: async () => {
    const response = await driverApi.get("/drivers");
    return response.data;
  },
  getAvailable: async () => {
    const response = await driverApi.get("/drivers/available");
    return response.data;
  },
  search: async (params) => {
    const response = await driverApi.get("/drivers/search", { params });
    return response.data;
  },
  getById: async (id) => {
    const response = await driverApi.get(`/drivers/${id}`);
    return response.data;
  },
  create: async (data) => {
    const response = await driverApi.post("/drivers", data);
    return response.data;
  },
  update: async (id, data) => {
    const response = await driverApi.put(`/drivers/${id}`, data);
    return response.data;
  },
  updateStatus: async (id, status) => {
    const response = await driverApi.patch(`/drivers/${id}/status`, { status });
    return response.data;
  },
  remove: async (id) => {
    await driverApi.delete(`/drivers/${id}`);
  },
};

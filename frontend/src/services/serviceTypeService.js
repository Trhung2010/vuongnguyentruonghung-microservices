import { deliveryApi } from "./api";

export const serviceTypeService = {
  getAll: async () => {
    const response = await deliveryApi.get("/service-types");
    return response.data;
  },
  getById: async (id) => {
    const response = await deliveryApi.get(`/service-types/${id}`);
    return response.data;
  },
  create: async (data) => {
    const response = await deliveryApi.post("/service-types", data);
    return response.data;
  },
  update: async (id, data) => {
    const response = await deliveryApi.put(`/service-types/${id}`, data);
    return response.data;
  },
  remove: async (id) => {
    await deliveryApi.delete(`/service-types/${id}`);
  },
};

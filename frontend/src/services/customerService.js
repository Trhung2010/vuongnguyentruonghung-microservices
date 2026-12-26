import { customerApi } from "./api";

export const customerService = {
  getAll: async () => {
    const response = await customerApi.get("/customers");
    return response.data;
  },
  search: async (params) => {
    const response = await customerApi.get("/customers/search", { params });
    return response.data;
  },
  getById: async (id) => {
    const response = await customerApi.get(`/customers/${id}`);
    return response.data;
  },
  getAddresses: async (id) => {
    const response = await customerApi.get(`/customers/${id}/addresses`);
    return response.data;
  },
  create: async (data) => {
    const response = await customerApi.post("/customers", data);
    return response.data;
  },
  update: async (id, data) => {
    const response = await customerApi.put(`/customers/${id}`, data);
    return response.data;
  },
  remove: async (id) => {
    await customerApi.delete(`/customers/${id}`);
  },
};

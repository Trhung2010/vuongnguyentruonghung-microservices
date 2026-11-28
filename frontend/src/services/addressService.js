import { customerApi } from "./api";

export const addressService = {
  getAll: async () => {
    const response = await customerApi.get("/customer-addresses");
    return response.data;
  },
  getByCustomer: async (customerId) => {
    const response = await customerApi.get(`/customer-addresses/customer/${customerId}`);
    return response.data;
  },
  create: async (data) => {
    const response = await customerApi.post("/customer-addresses", data);
    return response.data;
  },
  update: async (id, data) => {
    const response = await customerApi.put(`/customer-addresses/${id}`, data);
    return response.data;
  },
  remove: async (id) => {
    await customerApi.delete(`/customer-addresses/${id}`);
  },
};

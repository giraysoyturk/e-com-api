import axios from "axios";

const API_BASE_URL = "http://localhost:8080";

const api = axios.create({
  baseURL: API_BASE_URL,
  headers: {
    "Content-Type": "application/json",
  },
  withCredentials: true,
});

// Request interceptor to add auth token
api.interceptors.request.use(
  (config) => {
    const token = localStorage.getItem("token");
    if (token) {
      config.headers.Authorization = `Bearer ${token}`;
    }
    return config;
  },
  (error) => {
    return Promise.reject(error);
  },
);

// Response interceptor to handle errors
api.interceptors.response.use(
  (response) => response,
  (error) => {
    if (error.response?.status === 401) {
      localStorage.removeItem("token");
      localStorage.removeItem("user");
      window.location.href = "/login";
    }
    return Promise.reject(error);
  },
);

// Auth API
export const authAPI = {
  register: (data) => api.post("/api/users/register", data),
  login: (data) => api.post("/api/users/login", data),
  getProfile: () => api.get("/api/users/me"),
  getToken: (data) => api.post("/api/users/oauth/token", data),
};

// Products API
export const productsAPI = {
  getAll: (params) => api.get("/api/products/", { params }),
  getById: (id) => api.get(`/api/products/${id}`),
  create: (data) => api.post("/api/products/", data),
  update: (id, data) => api.put(`/api/products/${id}`, data),
  delete: (id) => api.delete(`/api/products/${id}`),
};

// Orders API
export const ordersAPI = {
  create: (data) => api.post("/api/orders/", data),
  getAll: () => api.get("/api/orders/"),
  getById: (id) => api.get(`/api/orders/${id}`),
  updateStatus: (id, status) => api.put(`/api/orders/${id}/status`, { status }),
  cancel: (id) => api.put(`/api/orders/${id}/cancel`),
};

// Inventory API
export const inventoryAPI = {
  getStock: (productId) => api.get(`/api/inventory/${productId}`),
  reserve: (data) => api.post("/api/inventory/reserve", data),
  release: (data) => api.post("/api/inventory/release", data),
};

// Payment API
export const paymentAPI = {
  process: (data) => api.post("/api/payments/", data),
  getById: (id) => api.get(`/api/payments/${id}`),
  getUserPayments: (userId) => api.get(`/api/payments/user/${userId}`),
};

// Admin API
export const adminAPI = {
  getAllUsers: () => api.get("/api/users/admin/users"),
  updateUserRoles: (userId, roles) =>
    api.put(`/api/users/admin/users/${userId}/roles`, { roles }),
  deleteUser: (userId) => api.delete(`/api/users/admin/users/${userId}`),
};

export default api;

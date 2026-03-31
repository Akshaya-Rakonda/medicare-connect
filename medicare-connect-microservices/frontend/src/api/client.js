import axios from "axios";

const API = axios.create({
  baseURL: process.env.REACT_APP_API_URL || "http://localhost:8080/api",
});

API.interceptors.request.use((config) => {
  const token = localStorage.getItem("mc_token");
  const user = JSON.parse(localStorage.getItem("mc_user") || "{}");

  if (token) {
    config.headers.Authorization = `Bearer ${token}`;
  }

  if (user?.userId) {
    config.headers["X-User-Id"] = user.userId;
  }

  if (user?.role) {
    config.headers["X-User-Role"] = user.role;
  }

  if (user?.fullName) {
    config.headers["X-User-Name"] = user.fullName;
  }

  return config;
});

export default API;
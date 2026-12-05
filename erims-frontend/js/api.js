
const API_BASE_URL = (window.location.port === "5500" ? "http://localhost:8080/api" : "/api");

async function apiRequest(endpoint, options = {}) {
  const token = sessionStorage.getItem("erims_token");

  const headers = {
    "Content-Type": "application/json",
    ...options.headers
  };

  if (token) {
    headers.Authorization = `Bearer ${token}`;
  }

  return fetch(`${API_BASE_URL}${endpoint}`, {
    ...options,
    headers
  });
}

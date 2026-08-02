import API from "../api/axiosConfig";

export const registerUser = async (userData) => {
    return await API.post("/auth/register", userData);
};

export const loginUser = async (userData) => {
    return await API.post("/auth/login", userData);
};

export const setToken = (token) => {
    localStorage.setItem("token", token);
};

export const getToken = () => localStorage.getItem("token");

export const logout = () => {
    localStorage.removeItem("token");
};

export const isAuthenticated = () => !!getToken();
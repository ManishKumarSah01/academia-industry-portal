import api from './axiosConfig'

export const login = (data) => api.post('/auth/login', data)
export const register = (data) => api.post('/auth/register', data)
export const forgotPassword = (email) => api.post('/auth/forgot-password', { email })
export const resetPassword = (token, newPassword) => api.post('/auth/reset-password', { token, newPassword })
export const changePassword = (oldPassword, newPassword) => api.post('/auth/change-password', { oldPassword, newPassword })
export const refreshToken = (refreshToken) => api.post('/auth/refresh', { refreshToken })

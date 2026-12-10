import api from './axiosConfig'

export const getNotifications = (page = 0, size = 20) =>
  api.get(`/notifications?page=${page}&size=${size}`)
export const getUnreadCount = () => api.get('/notifications/unread-count')
export const markAllRead = () => api.patch('/notifications/mark-all-read')
export const markRead = (id) => api.patch(`/notifications/${id}/read`)

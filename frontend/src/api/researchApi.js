import api from './axiosConfig'

export const getAllResearch = (page = 0, size = 12) =>
  api.get(`/research?page=${page}&size=${size}`)
export const getResearchById = (id) => api.get(`/research/${id}`)
export const createResearch = (data) => api.post('/research', data)
export const joinResearch = (id) => api.post(`/research/${id}/join`)

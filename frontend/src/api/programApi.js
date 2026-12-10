import api from './axiosConfig'

export const getAllPrograms = (page = 0, size = 12) =>
  api.get(`/programs?page=${page}&size=${size}`)
export const getProgramById = (id) => api.get(`/programs/${id}`)
export const enrollInProgram = (id) => api.post(`/programs/${id}/enroll`)
export const getMyEnrollments = (page = 0) =>
  api.get(`/programs/my-enrollments?page=${page}`)

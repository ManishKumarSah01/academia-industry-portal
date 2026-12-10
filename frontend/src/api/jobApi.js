import api from './axiosConfig'

export const getAllJobs = (page = 0, size = 12) =>
  api.get(`/jobs?page=${page}&size=${size}`)
export const getJobById = (id) => api.get(`/jobs/${id}`)
export const postJob = (data) => api.post('/industry/jobs', data)
export const updateJob = (id, data) => api.put(`/industry/jobs/${id}`, data)
export const getMyJobs = () => api.get('/industry/jobs')
export const getCompanyApplications = (page = 0, size = 20) =>
  api.get(`/industry/applications?page=${page}&size=${size}`)
export const updateApplicationStatus = (applicationId, payload) =>
  api.patch(`/industry/applications/${applicationId}/status`, payload)
export const searchStudents = (params) =>
  api.get('/industry/students', { params })

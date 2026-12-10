import api from './axiosConfig'

export const getStudentProfile = () => api.get('/student/profile')
export const updateStudentProfile = (data) => api.put('/student/profile', data)
export const applyForJob = (jobId, coverLetter) => api.post(`/student/apply/${jobId}`, { coverLetter })
export const getMyApplications = (page = 0, size = 10) =>
  api.get(`/student/applications?page=${page}&size=${size}`)
export const getSkillGap = (limit = 10) => api.get(`/student/skill-gap?limit=${limit}`)
export const getSkillGapForJob = (jobId) => api.get(`/student/skill-gap/${jobId}`)
export const getPublicProfile = (token) => api.get(`/student/public/${token}`)

import api from './axiosConfig'

export const getAllAssessments = () => api.get('/assessments')
export const getAssessmentById = (id) => api.get(`/assessments/${id}`)
export const submitAssessment = (id, answers) => api.post(`/assessments/${id}/submit`, answers)
export const getMyResults = () => api.get('/assessments/my-results')

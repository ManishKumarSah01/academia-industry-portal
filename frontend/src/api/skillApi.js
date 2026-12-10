import api from './axiosConfig'

export const getAllSkills = () => api.get('/skills')
export const getSkillById = (id) => api.get(`/skills/${id}`)

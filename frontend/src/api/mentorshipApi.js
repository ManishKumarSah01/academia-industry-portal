import api from './axiosConfig'

export const requestMentorship = (data) => api.post('/mentorship/request', data)
export const getMyMentorships = (page = 0) =>
  api.get(`/mentorship/my-mentorships?page=${page}`)
export const acceptMentorship = (id) => api.patch(`/mentorship/${id}/accept`)

import React, { createContext, useState, useContext, useEffect, useCallback } from 'react'
import { login as apiLogin, register as apiRegister } from '../api/authApi'

const AuthContext = createContext(null)

export function AuthProvider({ children }) {
  const [user, setUser] = useState(null)
  const [loading, setLoading] = useState(true)

  useEffect(() => {
    const stored = localStorage.getItem('user')
    if (stored) {
      try { setUser(JSON.parse(stored)) }
      catch { localStorage.clear() }
    }
    setLoading(false)
  }, [])

  const login = useCallback(async (email, password) => {
    const { data } = await apiLogin({ email, password })
    const userData = data.data
    localStorage.setItem('accessToken', userData.accessToken)
    localStorage.setItem('refreshToken', userData.refreshToken)
    localStorage.setItem('user', JSON.stringify(userData))
    setUser(userData)
    return userData
  }, [])

  const register = useCallback(async (formData) => {
    const { data } = await apiRegister(formData)
    const userData = data.data
    localStorage.setItem('accessToken', userData.accessToken)
    localStorage.setItem('refreshToken', userData.refreshToken)
    localStorage.setItem('user', JSON.stringify(userData))
    setUser(userData)
    return userData
  }, [])

  const logout = useCallback(() => {
    localStorage.clear()
    setUser(null)
  }, [])

  const hasRole = useCallback((role) => {
    return user?.roles?.includes(role) ?? false
  }, [user])

  const isStudent = () => hasRole('ROLE_STUDENT')
  const isIndustry = () => hasRole('ROLE_INDUSTRY')
  const isAcademician = () => hasRole('ROLE_ACADEMICIAN')
  const isInstitution = () => hasRole('ROLE_INSTITUTION')
  const isAdmin = () => hasRole('ROLE_ADMIN')

  return (
    <AuthContext.Provider value={{
      user, loading, login, register, logout,
      hasRole, isStudent, isIndustry, isAcademician, isInstitution, isAdmin
    }}>
      {children}
    </AuthContext.Provider>
  )
}

export const useAuth = () => {
  const ctx = useContext(AuthContext)
  if (!ctx) throw new Error('useAuth must be used within AuthProvider')
  return ctx
}

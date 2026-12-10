import React, { createContext, useState, useContext, useCallback, useEffect } from 'react'
import { getUnreadCount } from '../api/notificationApi'
import { useAuth } from './AuthContext'

const NotificationContext = createContext(null)

export function NotificationProvider({ children }) {
  const [unreadCount, setUnreadCount] = useState(0)
  const { user } = useAuth()

  const refreshCount = useCallback(async () => {
    if (!user) return
    try {
      const { data } = await getUnreadCount()
      setUnreadCount(data.data?.count ?? 0)
    } catch { /* swallow */ }
  }, [user])

  useEffect(() => {
    refreshCount()
    const interval = setInterval(refreshCount, 30000) // poll every 30s
    return () => clearInterval(interval)
  }, [refreshCount])

  return (
    <NotificationContext.Provider value={{ unreadCount, refreshCount, setUnreadCount }}>
      {children}
    </NotificationContext.Provider>
  )
}

export const useNotifications = () => useContext(NotificationContext)

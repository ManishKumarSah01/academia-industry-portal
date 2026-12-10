import React, { useState, useEffect } from 'react'
import { getNotifications, markAllRead, markRead } from '../../api/notificationApi'
import { useNotifications } from '../../context/NotificationContext'
import Loader from '../../components/common/Loader'

const TYPE_ICON = {
  NEW_OPPORTUNITY: { icon: 'bi-briefcase', color: 'text-primary' },
  APPLICATION_UPDATE: { icon: 'bi-send', color: 'text-info' },
  INTERVIEW_SCHEDULED: { icon: 'bi-calendar-check', color: 'text-success' },
  OFFER_RELEASED: { icon: 'bi-gift', color: 'text-warning' },
  MENTORSHIP_INVITATION: { icon: 'bi-people', color: 'text-secondary' },
  GENERAL: { icon: 'bi-bell', color: 'text-muted' },
  SYSTEM: { icon: 'bi-gear', color: 'text-dark' },
}

export default function Notifications() {
  const [notifications, setNotifications] = useState([])
  const [loading, setLoading] = useState(true)
  const { refreshCount } = useNotifications()

  useEffect(() => {
    getNotifications()
      .then(r => setNotifications(r.data.data?.content ?? []))
      .finally(() => setLoading(false))
  }, [])

  const handleMarkAllRead = async () => {
    await markAllRead()
    setNotifications(ns => ns.map(n => ({ ...n, read: true })))
    refreshCount()
  }

  const handleMarkRead = async (id) => {
    await markRead(id)
    setNotifications(ns => ns.map(n => n.id === id ? { ...n, read: true } : n))
    refreshCount()
  }

  if (loading) return <Loader />

  const unread = notifications.filter(n => !n.read)

  return (
    <div className="container py-4" style={{ maxWidth: 700 }}>
      <div className="d-flex justify-content-between align-items-center mb-4">
        <div>
          <h4 className="fw-bold mb-0">Notifications</h4>
          {unread.length > 0 && <small className="text-muted">{unread.length} unread</small>}
        </div>
        {unread.length > 0 && (
          <button className="btn btn-sm btn-outline-primary" onClick={handleMarkAllRead}>
            <i className="bi bi-check2-all me-1" />Mark all read
          </button>
        )}
      </div>

      {notifications.length === 0 ? (
        <div className="text-center py-5 text-muted">
          <i className="bi bi-bell-slash fs-1 d-block mb-3" />
          <h5>No notifications yet</h5>
        </div>
      ) : (
        <div className="d-flex flex-column gap-2">
          {notifications.map(n => {
            const cfg = TYPE_ICON[n.type] || TYPE_ICON.GENERAL
            return (
              <div
                key={n.id}
                className={`card cursor-pointer ${!n.read ? 'border-primary border-opacity-50' : ''}`}
                style={{ cursor: 'pointer', background: n.read ? 'white' : '#eff6ff' }}
                onClick={() => !n.read && handleMarkRead(n.id)}
              >
                <div className="card-body d-flex gap-3 py-3">
                  <i className={`bi ${cfg.icon} ${cfg.color} fs-4 mt-1 flex-shrink-0`} />
                  <div className="flex-grow-1">
                    <div className="d-flex justify-content-between">
                      <span className="fw-semibold small">{n.title}</span>
                      <small className="text-muted ms-2 flex-shrink-0">
                        {new Date(n.createdAt).toLocaleDateString()}
                      </small>
                    </div>
                    <p className="mb-0 small text-muted">{n.message}</p>
                  </div>
                  {!n.read && <div className="rounded-circle bg-primary flex-shrink-0" style={{ width: 8, height: 8, marginTop: 8 }} />}
                </div>
              </div>
            )
          })}
        </div>
      )}
    </div>
  )
}

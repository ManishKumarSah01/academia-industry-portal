import React from 'react'
import { Link, useNavigate } from 'react-router-dom'
import { useAuth } from '../../context/AuthContext'
import { useNotifications } from '../../context/NotificationContext'

export default function Navbar() {
  const { user, logout } = useAuth()
  const { unreadCount } = useNotifications()
  const navigate = useNavigate()

  const handleLogout = () => {
    logout()
    navigate('/login')
  }

  const getDashboardLink = () => {
    if (!user) return '/'
    const role = user.roles?.[0]
    if (role === 'ROLE_STUDENT') return '/student/dashboard'
    if (role === 'ROLE_INDUSTRY') return '/industry/dashboard'
    if (role === 'ROLE_ACADEMICIAN') return '/academician/dashboard'
    if (role === 'ROLE_INSTITUTION') return '/institution/dashboard'
    if (role === 'ROLE_ADMIN') return '/admin/dashboard'
    return '/'
  }

  return (
    <nav className="navbar navbar-expand-lg navbar-light bg-white sticky-top">
      <div className="container-fluid px-4">
        <Link className="navbar-brand text-primary" to="/">
          <i className="bi bi-buildings-fill me-2" />
          Academia-Industry Portal
        </Link>

        <button className="navbar-toggler" type="button" data-bs-toggle="collapse" data-bs-target="#navbarNav">
          <span className="navbar-toggler-icon" />
        </button>

        <div className="collapse navbar-collapse" id="navbarNav">
          <ul className="navbar-nav me-auto">
            <li className="nav-item">
              <Link className="nav-link" to="/jobs">
                <i className="bi bi-briefcase me-1" />Jobs
              </Link>
            </li>
            <li className="nav-item">
              <Link className="nav-link" to="/programs">
                <i className="bi bi-book me-1" />Programs
              </Link>
            </li>
            <li className="nav-item">
              <Link className="nav-link" to="/research">
                <i className="bi bi-lightbulb me-1" />Research
              </Link>
            </li>
          </ul>

          <ul className="navbar-nav align-items-center gap-2">
            {user ? (
              <>
                <li className="nav-item">
                  <Link className="nav-link position-relative" to="/notifications">
                    <i className="bi bi-bell fs-5" />
                    {unreadCount > 0 && (
                      <span className="position-absolute top-0 start-100 translate-middle badge rounded-pill bg-danger">
                        {unreadCount > 9 ? '9+' : unreadCount}
                      </span>
                    )}
                  </Link>
                </li>
                <li className="nav-item dropdown">
                  <a className="nav-link dropdown-toggle d-flex align-items-center gap-2"
                     href="#" role="button" data-bs-toggle="dropdown">
                    <div className="rounded-circle bg-primary text-white d-flex align-items-center justify-content-center"
                         style={{ width: 32, height: 32, fontSize: '0.85rem', fontWeight: 700 }}>
                      {user.fullName?.[0]?.toUpperCase()}
                    </div>
                    <span className="d-none d-md-inline">{user.fullName?.split(' ')[0]}</span>
                  </a>
                  <ul className="dropdown-menu dropdown-menu-end shadow-sm">
                    <li className="dropdown-header small text-muted">{user.email}</li>
                    <li><hr className="dropdown-divider" /></li>
                    <li><Link className="dropdown-item" to={getDashboardLink()}>
                      <i className="bi bi-speedometer2 me-2" />Dashboard
                    </Link></li>
                    <li><Link className="dropdown-item" to="/profile">
                      <i className="bi bi-person me-2" />Profile
                    </Link></li>
                    <li><hr className="dropdown-divider" /></li>
                    <li><button className="dropdown-item text-danger" onClick={handleLogout}>
                      <i className="bi bi-box-arrow-right me-2" />Logout
                    </button></li>
                  </ul>
                </li>
              </>
            ) : (
              <>
                <li className="nav-item">
                  <Link className="btn btn-outline-primary btn-sm" to="/login">Login</Link>
                </li>
                <li className="nav-item">
                  <Link className="btn btn-primary btn-sm" to="/register">Register</Link>
                </li>
              </>
            )}
          </ul>
        </div>
      </div>
    </nav>
  )
}

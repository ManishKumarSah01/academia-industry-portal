import React from 'react'
import { NavLink } from 'react-router-dom'
import { useAuth } from '../../context/AuthContext'

const STUDENT_LINKS = [
  { to: '/student/dashboard', icon: 'bi-speedometer2', label: 'Dashboard' },
  { to: '/student/profile', icon: 'bi-person-circle', label: 'My Profile' },
  { to: '/student/applications', icon: 'bi-send', label: 'Applications' },
  { to: '/student/skill-gap', icon: 'bi-bar-chart-steps', label: 'Skill Gap' },
  { to: '/student/assessments', icon: 'bi-clipboard-check', label: 'Assessments' },
  { to: '/programs', icon: 'bi-book', label: 'Learning Programs' },
  { to: '/student/mentorship', icon: 'bi-people', label: 'Mentorship' },
  { to: '/research', icon: 'bi-lightbulb', label: 'Research' },
]

const INDUSTRY_LINKS = [
  { to: '/industry/dashboard', icon: 'bi-speedometer2', label: 'Dashboard' },
  { to: '/industry/jobs', icon: 'bi-briefcase', label: 'Job Postings' },
  { to: '/industry/applications', icon: 'bi-people', label: 'Applications' },
  { to: '/industry/students', icon: 'bi-search', label: 'Find Talent' },
]

const ACADEMICIAN_LINKS = [
  { to: '/academician/dashboard', icon: 'bi-speedometer2', label: 'Dashboard' },
  { to: '/academician/profile', icon: 'bi-person-circle', label: 'My Profile' },
  { to: '/research', icon: 'bi-lightbulb', label: 'Research' },
  { to: '/programs', icon: 'bi-mortarboard', label: 'FDP Programs' },
]

const INSTITUTION_LINKS = [
  { to: '/institution/dashboard', icon: 'bi-speedometer2', label: 'Dashboard' },
  { to: '/institution/analytics', icon: 'bi-graph-up', label: 'Analytics' },
]

const ADMIN_LINKS = [
  { to: '/admin/dashboard', icon: 'bi-speedometer2', label: 'Dashboard' },
  { to: '/admin/users', icon: 'bi-people', label: 'Users' },
  { to: '/admin/companies', icon: 'bi-building', label: 'Companies' },
  { to: '/admin/jobs', icon: 'bi-briefcase', label: 'Job Listings' },
]

export default function Sidebar() {
  const { user } = useAuth()
  if (!user) return null

  const role = user.roles?.[0]
  let links = []
  if (role === 'ROLE_STUDENT') links = STUDENT_LINKS
  else if (role === 'ROLE_INDUSTRY') links = INDUSTRY_LINKS
  else if (role === 'ROLE_ACADEMICIAN') links = ACADEMICIAN_LINKS
  else if (role === 'ROLE_INSTITUTION') links = INSTITUTION_LINKS
  else if (role === 'ROLE_ADMIN') links = ADMIN_LINKS

  return (
    <div className="sidebar p-3 d-none d-lg-block" style={{ width: 240, minWidth: 240 }}>
      <div className="mb-4 px-1">
        <small className="text-muted text-uppercase fw-semibold tracking-wide" style={{ fontSize: '0.7rem' }}>
          {role?.replace('ROLE_', '')} MENU
        </small>
      </div>
      <nav>
        {links.map(link => (
          <NavLink
            key={link.to}
            to={link.to}
            className={({ isActive }) => `sidebar-link${isActive ? ' active' : ''}`}
          >
            <i className={`bi ${link.icon}`} />
            {link.label}
          </NavLink>
        ))}
      </nav>
      <hr />
      <NavLink to="/notifications" className={({ isActive }) => `sidebar-link${isActive ? ' active' : ''}`}>
        <i className="bi bi-bell" />Notifications
      </NavLink>
      <NavLink to="/settings" className={({ isActive }) => `sidebar-link${isActive ? ' active' : ''}`}>
        <i className="bi bi-gear" />Settings
      </NavLink>
    </div>
  )
}

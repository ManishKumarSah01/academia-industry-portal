import React from 'react'
import { Link } from 'react-router-dom'
import { useFetch } from '../../hooks/useFetch'
import { getDashboard } from '../../api/analyticsApi'
import Loader from '../../components/common/Loader'

export default function AdminDashboard() {
  const { data, loading } = useFetch(getDashboard)

  if (loading) return <Loader />

  return (
    <div className="fade-in">
      <div className="bg-dark text-white rounded-4 p-4 mb-4">
        <h4 className="fw-bold mb-1">Admin Dashboard</h4>
        <p className="mb-0 opacity-75">Manage the platform, users, and monitor activity</p>
      </div>

      <div className="row g-3 mb-4">
        {[
          { label: 'Total Users', value: (data?.totalStudents ?? 0) + (data?.totalCompanies ?? 0) + (data?.totalAcademicians ?? 0), icon: 'bi-people', color: 'primary', link: '/admin/users' },
          { label: 'Students', value: data?.totalStudents ?? 0, icon: 'bi-mortarboard', color: 'info', link: '/admin/users' },
          { label: 'Companies', value: data?.totalCompanies ?? 0, icon: 'bi-building', color: 'success', link: '/admin/companies' },
          { label: 'Active Jobs', value: data?.activeJobs ?? 0, icon: 'bi-briefcase', color: 'warning', link: '/admin/jobs' },
          { label: 'Placements', value: data?.totalPlacements ?? 0, icon: 'bi-trophy', color: 'danger', link: '/admin/users' },
          { label: 'Placement %', value: `${data?.placementPercentage ?? 0}%`, icon: 'bi-percent', color: 'secondary', link: '/institution/analytics' },
        ].map(c => (
          <div className="col-6 col-md-4 col-lg-2" key={c.label}>
            <Link to={c.link} className="text-decoration-none">
              <div className="stat-card h-100">
                <div className="text-muted small mb-1"><i className={`bi ${c.icon} me-1`} />{c.label}</div>
                <div className={`stat-number text-${c.color}`}>{c.value}</div>
              </div>
            </Link>
          </div>
        ))}
      </div>

      <div className="row g-4">
        <div className="col-md-6">
          <div className="card">
            <div className="card-body">
              <h6 className="fw-bold mb-3">Quick Actions</h6>
              <div className="d-grid gap-2">
                <Link to="/admin/users" className="btn btn-outline-primary">
                  <i className="bi bi-people me-2" />Manage Users
                </Link>
                <Link to="/admin/companies" className="btn btn-outline-success">
                  <i className="bi bi-building me-2" />Approve Companies
                </Link>
                <Link to="/admin/jobs" className="btn btn-outline-warning">
                  <i className="bi bi-briefcase me-2" />Manage Jobs
                </Link>
                <Link to="/institution/analytics" className="btn btn-outline-info">
                  <i className="bi bi-graph-up me-2" />View Analytics
                </Link>
              </div>
            </div>
          </div>
        </div>
        <div className="col-md-6">
          <div className="card">
            <div className="card-body">
              <h6 className="fw-bold mb-3">Platform Health</h6>
              {[
                { label: 'Students Registered', value: data?.totalStudents ?? 0, max: 10000, color: 'primary' },
                { label: 'Companies Onboarded', value: data?.totalCompanies ?? 0, max: 500, color: 'success' },
                { label: 'Jobs Posted', value: data?.activeJobs ?? 0, max: 1000, color: 'warning' },
                { label: 'Placement Success', value: data?.placementPercentage ?? 0, max: 100, color: 'info', suffix: '%' },
              ].map(item => (
                <div key={item.label} className="mb-3">
                  <div className="d-flex justify-content-between small mb-1">
                    <span>{item.label}</span>
                    <span className="fw-semibold">{item.value}{item.suffix}</span>
                  </div>
                  <div className="progress" style={{ height: 8 }}>
                    <div className={`progress-bar bg-${item.color}`}
                         style={{ width: `${Math.min((item.value / item.max) * 100, 100)}%` }} />
                  </div>
                </div>
              ))}
            </div>
          </div>
        </div>
      </div>
    </div>
  )
}

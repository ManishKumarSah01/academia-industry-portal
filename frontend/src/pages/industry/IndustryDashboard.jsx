import React from 'react'
import { Link } from 'react-router-dom'
import { useAuth } from '../../context/AuthContext'
import { useFetch } from '../../hooks/useFetch'
import { getMyJobs, getCompanyApplications } from '../../api/jobApi'
import Loader from '../../components/common/Loader'
import StatusBadge from '../../components/common/StatusBadge'

export default function IndustryDashboard() {
  const { user } = useAuth()
  const { data: jobs, loading: jobsLoading } = useFetch(getMyJobs)
  const { data: appsPage, loading: appsLoading } = useFetch(getCompanyApplications)

  const apps = appsPage?.content ?? []

  if (jobsLoading || appsLoading) return <Loader />

  const activeJobs = (jobs ?? []).filter(j => j.active)
  const statusCounts = apps.reduce((acc, a) => {
    acc[a.status] = (acc[a.status] || 0) + 1
    return acc
  }, {})

  return (
    <div className="fade-in">
      <div className="bg-success text-white rounded-4 p-4 mb-4">
        <h4 className="fw-bold mb-1">Industry Dashboard</h4>
        <p className="mb-0 opacity-75">Manage your talent pipeline and job postings</p>
      </div>

      <div className="row g-3 mb-4">
        <div className="col-sm-6 col-md-3">
          <div className="stat-card">
            <div className="text-muted small mb-1"><i className="bi bi-briefcase me-1" />Active Jobs</div>
            <div className="stat-number">{activeJobs.length}</div>
          </div>
        </div>
        <div className="col-sm-6 col-md-3">
          <div className="stat-card success">
            <div className="text-muted small mb-1"><i className="bi bi-send me-1" />Total Applications</div>
            <div className="stat-number text-success">{apps.length}</div>
          </div>
        </div>
        <div className="col-sm-6 col-md-3">
          <div className="stat-card warning">
            <div className="text-muted small mb-1"><i className="bi bi-star me-1" />Shortlisted</div>
            <div className="stat-number text-warning">{statusCounts['SHORTLISTED'] ?? 0}</div>
          </div>
        </div>
        <div className="col-sm-6 col-md-3">
          <div className="stat-card secondary">
            <div className="text-muted small mb-1"><i className="bi bi-trophy me-1" />Selected</div>
            <div className="stat-number text-secondary">{statusCounts['SELECTED'] ?? 0}</div>
          </div>
        </div>
      </div>

      <div className="row g-4">
        <div className="col-lg-6">
          <div className="card">
            <div className="card-header bg-white border-0 d-flex justify-content-between align-items-center">
              <h6 className="fw-bold mb-0">Active Job Postings</h6>
              <Link to="/industry/jobs" className="btn btn-sm btn-primary">
                <i className="bi bi-plus me-1" />Post New Job
              </Link>
            </div>
            <div className="card-body pt-0">
              {activeJobs.length === 0 ? (
                <div className="text-center py-4 text-muted">
                  <i className="bi bi-briefcase fs-2 d-block mb-2" />
                  <small>No active jobs. Post your first job!</small>
                </div>
              ) : activeJobs.slice(0, 5).map(job => (
                <div key={job.id} className="d-flex align-items-center py-2 border-bottom">
                  <div className="flex-grow-1">
                    <div className="fw-semibold small">{job.title}</div>
                    <div className="text-muted small">{job.type} • {job.location}</div>
                  </div>
                  <span className={`badge ${job.type === 'INTERNSHIP' ? 'bg-info' : 'bg-success'} bg-opacity-10 text-${job.type === 'INTERNSHIP' ? 'info' : 'success'}`}>
                    {job.openings} slots
                  </span>
                </div>
              ))}
            </div>
          </div>
        </div>

        <div className="col-lg-6">
          <div className="card">
            <div className="card-header bg-white border-0 d-flex justify-content-between align-items-center">
              <h6 className="fw-bold mb-0">Recent Applications</h6>
              <Link to="/industry/applications" className="btn btn-sm btn-outline-primary">View All</Link>
            </div>
            <div className="card-body pt-0">
              {apps.length === 0 ? (
                <div className="text-center py-4 text-muted">
                  <i className="bi bi-people fs-2 d-block mb-2" />
                  <small>No applications yet</small>
                </div>
              ) : apps.slice(0, 5).map(app => (
                <div key={app.id} className="d-flex align-items-center py-2 border-bottom">
                  <div className="flex-grow-1">
                    <div className="fw-semibold small">{app.studentName}</div>
                    <div className="text-muted small">{app.jobTitle}</div>
                  </div>
                  <StatusBadge status={app.status} />
                </div>
              ))}
            </div>
          </div>
        </div>
      </div>
    </div>
  )
}

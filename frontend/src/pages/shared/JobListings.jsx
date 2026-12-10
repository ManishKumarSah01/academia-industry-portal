import React, { useState, useEffect } from 'react'
import { Link } from 'react-router-dom'
import { getAllJobs } from '../../api/jobApi'
import { applyForJob } from '../../api/studentApi'
import Loader from '../../components/common/Loader'
import { useAuth } from '../../context/AuthContext'

export default function JobListings() {
  const [jobs, setJobs] = useState([])
  const [loading, setLoading] = useState(true)
  const [page, setPage] = useState(0)
  const [totalPages, setTotalPages] = useState(0)
  const [filter, setFilter] = useState({ type: '', search: '' })
  const [applying, setApplying] = useState(null)
  const [toast, setToast] = useState('')
  const { user } = useAuth()

  useEffect(() => {
    setLoading(true)
    getAllJobs(page)
      .then(r => {
        setJobs(r.data.data?.content ?? [])
        setTotalPages(r.data.data?.totalPages ?? 0)
      })
      .catch(() => setJobs([]))
      .finally(() => setLoading(false))
  }, [page])

  const filtered = jobs.filter(j => {
    if (filter.type && j.type !== filter.type) return false
    if (filter.search && !j.title.toLowerCase().includes(filter.search.toLowerCase()) &&
        !j.companyName?.toLowerCase().includes(filter.search.toLowerCase())) return false
    return true
  })

  const handleApply = async (jobId) => {
    setApplying(jobId)
    try {
      await applyForJob(jobId, '')
      setToast('Application submitted successfully!')
      setTimeout(() => setToast(''), 3000)
    } catch (err) {
      setToast(err.response?.data?.message || 'Failed to apply')
      setTimeout(() => setToast(''), 3000)
    } finally {
      setApplying(null)
    }
  }

  return (
    <div className="container py-4">
      {toast && (
        <div className="position-fixed top-0 end-0 p-3" style={{ zIndex: 9999 }}>
          <div className="toast show align-items-center text-bg-primary border-0">
            <div className="d-flex">
              <div className="toast-body">{toast}</div>
              <button type="button" className="btn-close btn-close-white me-2 m-auto" onClick={() => setToast('')} />
            </div>
          </div>
        </div>
      )}

      <div className="d-flex justify-content-between align-items-center mb-4">
        <h4 className="fw-bold mb-0">
          <i className="bi bi-briefcase me-2 text-primary" />Jobs &amp; Internships
        </h4>
        <span className="text-muted small">{jobs.length} positions found</span>
      </div>

      {/* Filters */}
      <div className="card mb-4">
        <div className="card-body">
          <div className="row g-3">
            <div className="col-md-6">
              <input type="text" className="form-control" placeholder="Search by title or company..."
                value={filter.search} onChange={e => setFilter(f => ({ ...f, search: e.target.value }))} />
            </div>
            <div className="col-md-3">
              <select className="form-select" value={filter.type}
                onChange={e => setFilter(f => ({ ...f, type: e.target.value }))}>
                <option value="">All Types</option>
                <option value="JOB">Full-time Job</option>
                <option value="INTERNSHIP">Internship</option>
              </select>
            </div>
            <div className="col-md-3">
              <button className="btn btn-outline-secondary w-100"
                onClick={() => setFilter({ type: '', search: '' })}>
                <i className="bi bi-x-circle me-1" />Clear Filters
              </button>
            </div>
          </div>
        </div>
      </div>

      {loading ? <Loader /> : (
        <>
          <div className="row g-4">
            {filtered.map(job => (
              <div className="col-md-6 col-lg-4" key={job.id}>
                <div className="card h-100">
                  <div className="card-body">
                    <div className="d-flex align-items-start mb-3">
                      <div className="rounded-circle bg-primary text-white d-flex align-items-center justify-content-center me-3 flex-shrink-0"
                           style={{ width: 48, height: 48, fontSize: '1.2rem' }}>
                        {job.companyName?.[0]}
                      </div>
                      <div className="flex-grow-1">
                        <h6 className="fw-bold mb-1">{job.title}</h6>
                        <small className="text-muted">{job.companyName}</small>
                      </div>
                      <span className={`badge ${job.type === 'INTERNSHIP' ? 'bg-info' : 'bg-success'} bg-opacity-10 text-${job.type === 'INTERNSHIP' ? 'info' : 'success'}`}>
                        {job.type}
                      </span>
                    </div>

                    <div className="d-flex flex-wrap gap-2 mb-3">
                      {job.location && <span className="badge bg-light text-dark"><i className="bi bi-geo-alt me-1" />{job.location}</span>}
                      {job.workMode && <span className="badge bg-light text-dark"><i className="bi bi-laptop me-1" />{job.workMode}</span>}
                      {job.salaryRange && <span className="badge bg-light text-dark"><i className="bi bi-cash me-1" />{job.salaryRange}</span>}
                    </div>

                    {job.requiredSkills?.length > 0 && (
                      <div className="d-flex flex-wrap gap-1 mb-3">
                        {job.requiredSkills.slice(0, 4).map(s => (
                          <span key={s.id} className="badge bg-primary bg-opacity-10 text-primary small">{s.name}</span>
                        ))}
                        {job.requiredSkills.length > 4 && <span className="badge bg-secondary bg-opacity-10 text-secondary small">+{job.requiredSkills.length - 4}</span>}
                      </div>
                    )}

                    {job.applicationDeadline && (
                      <small className="text-muted d-block mb-3">
                        <i className="bi bi-calendar me-1" />Deadline: {new Date(job.applicationDeadline).toLocaleDateString()}
                      </small>
                    )}

                    <div className="d-flex gap-2">
                      <Link to={`/jobs/${job.id}`} className="btn btn-outline-primary btn-sm flex-grow-1">
                        View Details
                      </Link>
                      {user?.roles?.includes('ROLE_STUDENT') && (
                        <button
                          className="btn btn-primary btn-sm flex-grow-1"
                          onClick={() => handleApply(job.id)}
                          disabled={applying === job.id}
                        >
                          {applying === job.id ? <span className="spinner-border spinner-border-sm" /> : 'Apply Now'}
                        </button>
                      )}
                    </div>
                  </div>
                </div>
              </div>
            ))}

            {filtered.length === 0 && (
              <div className="col-12 text-center py-5 text-muted">
                <i className="bi bi-search fs-1 d-block mb-3" />
                <h5>No positions found</h5>
                <p>Try adjusting your search filters</p>
              </div>
            )}
          </div>

          {/* Pagination */}
          {totalPages > 1 && (
            <nav className="mt-4 d-flex justify-content-center">
              <ul className="pagination">
                <li className={`page-item ${page === 0 ? 'disabled' : ''}`}>
                  <button className="page-link" onClick={() => setPage(p => p - 1)}>Previous</button>
                </li>
                {[...Array(totalPages)].map((_, i) => (
                  <li key={i} className={`page-item ${page === i ? 'active' : ''}`}>
                    <button className="page-link" onClick={() => setPage(i)}>{i + 1}</button>
                  </li>
                ))}
                <li className={`page-item ${page === totalPages - 1 ? 'disabled' : ''}`}>
                  <button className="page-link" onClick={() => setPage(p => p + 1)}>Next</button>
                </li>
              </ul>
            </nav>
          )}
        </>
      )}
    </div>
  )
}

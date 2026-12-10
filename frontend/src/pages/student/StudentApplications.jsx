import React, { useState, useEffect } from 'react'
import { getMyApplications } from '../../api/studentApi'
import Loader from '../../components/common/Loader'
import StatusBadge from '../../components/common/StatusBadge'

const STEPS = [
  'APPLIED','UNDER_REVIEW','SHORTLISTED','INTERVIEW_SCHEDULED','SELECTED','OFFER_RELEASED','ACCEPTED'
]

export default function StudentApplications() {
  const [applications, setApplications] = useState([])
  const [loading, setLoading] = useState(true)
  const [selected, setSelected] = useState(null)
  const [page, setPage] = useState(0)
  const [totalPages, setTotalPages] = useState(0)

  useEffect(() => {
    getMyApplications(page).then(r => {
      setApplications(r.data.data?.content ?? [])
      setTotalPages(r.data.data?.totalPages ?? 0)
    }).finally(() => setLoading(false))
  }, [page])

  if (loading) return <Loader />

  return (
    <div className="fade-in">
      <h4 className="fw-bold mb-4">
        <i className="bi bi-send me-2 text-primary" />My Applications
        <span className="badge bg-primary ms-2">{applications.length}</span>
      </h4>

      {applications.length === 0 ? (
        <div className="text-center py-5 text-muted">
          <i className="bi bi-send fs-1 d-block mb-3" />
          <h5>No applications yet</h5>
          <a href="/jobs" className="btn btn-primary mt-2">Browse Opportunities</a>
        </div>
      ) : (
        <div className="row g-4">
          {/* Application List */}
          <div className="col-lg-5">
            {applications.map(app => (
              <div
                key={app.id}
                className={`card mb-3 cursor-pointer ${selected?.id === app.id ? 'border-primary' : ''}`}
                onClick={() => setSelected(app)}
                style={{ cursor: 'pointer' }}
              >
                <div className="card-body">
                  <div className="d-flex justify-content-between align-items-start">
                    <div>
                      <h6 className="fw-bold mb-1">{app.jobTitle}</h6>
                      <p className="text-muted small mb-2">{app.companyName}</p>
                    </div>
                    <StatusBadge status={app.status} />
                  </div>
                  <div className="d-flex gap-3 small text-muted">
                    <span><i className="bi bi-calendar me-1" />
                      {new Date(app.appliedAt).toLocaleDateString()}
                    </span>
                    {app.matchPercentage && (
                      <span className="text-primary fw-semibold">
                        {app.matchPercentage.toFixed(0)}% match
                      </span>
                    )}
                  </div>
                </div>
              </div>
            ))}
          </div>

          {/* Application Timeline */}
          {selected && (
            <div className="col-lg-7">
              <div className="card">
                <div className="card-body">
                  <h5 className="fw-bold mb-1">{selected.jobTitle}</h5>
                  <p className="text-muted mb-4">{selected.companyName}</p>

                  <div className="timeline mb-4">
                    {STEPS.map((step, i) => {
                      const currentIdx = STEPS.indexOf(selected.status)
                      const done = i <= currentIdx
                      const isCurrent = i === currentIdx
                      return (
                        <div className="timeline-item" key={step}>
                          <div className={`timeline-dot ${done ? 'bg-primary' : 'bg-secondary bg-opacity-25'}`} />
                          <div className={`ms-2 ${isCurrent ? 'fw-bold text-primary' : done ? 'text-muted' : 'text-muted opacity-50'}`}>
                            {step.replace(/_/g, ' ')}
                            {isCurrent && <span className="badge bg-primary ms-2 small">Current</span>}
                          </div>
                        </div>
                      )
                    })}
                  </div>

                  {selected.interviewDateTime && (
                    <div className="alert alert-info">
                      <i className="bi bi-calendar-check me-2" />
                      <strong>Interview:</strong> {new Date(selected.interviewDateTime).toLocaleString()}
                      {selected.interviewLink && (
                        <div className="mt-1">
                          <a href={selected.interviewLink} className="text-primary small" target="_blank" rel="noreferrer">
                            Join Interview Link
                          </a>
                        </div>
                      )}
                    </div>
                  )}

                  {selected.reviewerNotes && (
                    <div className="alert alert-secondary">
                      <strong>Reviewer Notes:</strong>
                      <p className="mb-0 mt-1">{selected.reviewerNotes}</p>
                    </div>
                  )}

                  {selected.offerLetterUrl && (
                    <a href={selected.offerLetterUrl} className="btn btn-success" target="_blank" rel="noreferrer">
                      <i className="bi bi-file-earmark me-1" />View Offer Letter
                    </a>
                  )}
                </div>
              </div>
            </div>
          )}
        </div>
      )}
    </div>
  )
}

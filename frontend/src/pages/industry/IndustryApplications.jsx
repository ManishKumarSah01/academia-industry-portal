import React, { useState, useEffect } from 'react'
import { getCompanyApplications, updateApplicationStatus } from '../../api/jobApi'
import StatusBadge from '../../components/common/StatusBadge'
import Loader from '../../components/common/Loader'

const NEXT_STATUSES = {
  APPLIED: ['UNDER_REVIEW', 'REJECTED'],
  UNDER_REVIEW: ['SHORTLISTED', 'REJECTED'],
  SHORTLISTED: ['INTERVIEW_SCHEDULED', 'REJECTED'],
  INTERVIEW_SCHEDULED: ['SELECTED', 'REJECTED'],
  SELECTED: ['OFFER_RELEASED'],
  OFFER_RELEASED: [],
}

export default function IndustryApplications() {
  const [applications, setApplications] = useState([])
  const [loading, setLoading] = useState(true)
  const [selected, setSelected] = useState(null)
  const [updating, setUpdating] = useState(null)
  const [interviewForm, setInterviewForm] = useState({ datetime: '', link: '', notes: '' })

  useEffect(() => {
    getCompanyApplications()
      .then(r => setApplications(r.data.data?.content ?? []))
      .finally(() => setLoading(false))
  }, [])

  const handleStatusChange = async (applicationId, status) => {
    setUpdating(applicationId)
    try {
      await updateApplicationStatus(applicationId, {
        status,
        notes: interviewForm.notes || undefined,
        interviewLink: interviewForm.link || undefined,
        interviewDateTime: interviewForm.datetime || undefined,
      })
      setApplications(apps => apps.map(a => a.id === applicationId ? { ...a, status } : a))
      if (selected?.id === applicationId) setSelected(s => ({ ...s, status }))
      setInterviewForm({ datetime: '', link: '', notes: '' })
    } catch (err) {
      alert(err.response?.data?.message || 'Failed to update status')
    } finally {
      setUpdating(null)
    }
  }

  if (loading) return <Loader />

  return (
    <div className="fade-in">
      <h4 className="fw-bold mb-4">
        <i className="bi bi-people me-2 text-primary" />Candidate Applications
        <span className="badge bg-primary ms-2">{applications.length}</span>
      </h4>

      <div className="row g-4">
        {/* Application list */}
        <div className="col-lg-5">
          {applications.length === 0 ? (
            <div className="text-center py-5 text-muted">
              <i className="bi bi-inbox fs-1 d-block mb-3" />
              <h5>No applications received</h5>
            </div>
          ) : applications.map(app => (
            <div
              key={app.id}
              className={`card mb-3 cursor-pointer ${selected?.id === app.id ? 'border-primary' : ''}`}
              onClick={() => setSelected(app)}
              style={{ cursor: 'pointer' }}
            >
              <div className="card-body">
                <div className="d-flex justify-content-between align-items-start">
                  <div>
                    <h6 className="fw-bold mb-1">{app.studentName}</h6>
                    <p className="text-muted small mb-2">{app.jobTitle}</p>
                  </div>
                  <StatusBadge status={app.status} />
                </div>
                {app.matchPercentage && (
                  <div className="d-flex align-items-center gap-2">
                    <div className="progress flex-grow-1" style={{ height: 5 }}>
                      <div className={`progress-bar ${app.matchPercentage >= 70 ? 'bg-success' : 'bg-warning'}`}
                           style={{ width: `${app.matchPercentage}%` }} />
                    </div>
                    <small className="fw-semibold text-primary">{app.matchPercentage?.toFixed(0)}% match</small>
                  </div>
                )}
              </div>
            </div>
          ))}
        </div>

        {/* Detail Panel */}
        {selected && (
          <div className="col-lg-7">
            <div className="card">
              <div className="card-body">
                <h5 className="fw-bold mb-1">{selected.studentName}</h5>
                <p className="text-muted small mb-1">{selected.studentEmail}</p>
                <p className="text-muted mb-3">Applied for: {selected.jobTitle}</p>

                <div className="mb-3">
                  <strong>Current Status:</strong> <StatusBadge status={selected.status} />
                </div>

                {selected.coverLetter && (
                  <div className="mb-3">
                    <strong className="small">Cover Letter</strong>
                    <p className="border rounded p-3 mt-1 small">{selected.coverLetter}</p>
                  </div>
                )}

                {/* Actions */}
                {NEXT_STATUSES[selected.status]?.length > 0 && (
                  <div className="mt-4">
                    <h6 className="fw-bold mb-3">Update Status</h6>

                    {selected.status === 'SHORTLISTED' && (
                      <div className="mb-3">
                        <label className="form-label small fw-semibold">Interview Details (optional)</label>
                        <input type="datetime-local" className="form-control mb-2"
                          value={interviewForm.datetime}
                          onChange={e => setInterviewForm(f => ({ ...f, datetime: e.target.value }))} />
                        <input type="url" className="form-control mb-2" placeholder="Interview link/URL"
                          value={interviewForm.link}
                          onChange={e => setInterviewForm(f => ({ ...f, link: e.target.value }))} />
                      </div>
                    )}

                    <textarea className="form-control mb-3" rows={2} placeholder="Add reviewer notes..."
                      value={interviewForm.notes}
                      onChange={e => setInterviewForm(f => ({ ...f, notes: e.target.value }))} />

                    <div className="d-flex gap-2 flex-wrap">
                      {NEXT_STATUSES[selected.status].map(status => (
                        <button
                          key={status}
                          className={`btn btn-sm ${status === 'REJECTED' ? 'btn-danger' : 'btn-primary'}`}
                          onClick={() => handleStatusChange(selected.id, status)}
                          disabled={updating === selected.id}
                        >
                          {updating === selected.id ? <span className="spinner-border spinner-border-sm me-1" /> : null}
                          {status.replace(/_/g, ' ')}
                        </button>
                      ))}
                    </div>
                  </div>
                )}
              </div>
            </div>
          </div>
        )}
      </div>
    </div>
  )
}

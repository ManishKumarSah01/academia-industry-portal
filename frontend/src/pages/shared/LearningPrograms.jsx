import React, { useState, useEffect } from 'react'
import { getAllPrograms, enrollInProgram } from '../../api/programApi'
import Loader from '../../components/common/Loader'
import { useAuth } from '../../context/AuthContext'

const TYPE_COLOR = {
  TRAINING: 'primary', CERTIFICATION: 'success', WORKSHOP: 'info',
  HACKATHON: 'warning', MENTORSHIP: 'secondary', FDP: 'danger'
}

export default function LearningPrograms() {
  const [programs, setPrograms] = useState([])
  const [loading, setLoading] = useState(true)
  const [enrolling, setEnrolling] = useState(null)
  const [toast, setToast] = useState('')
  const { user } = useAuth()

  useEffect(() => {
    getAllPrograms().then(r => setPrograms(r.data.data?.content ?? [])).finally(() => setLoading(false))
  }, [])

  const handleEnroll = async (programId) => {
    if (!user) { window.location.href = '/login'; return }
    setEnrolling(programId)
    try {
      await enrollInProgram(programId)
      setToast('Successfully enrolled!')
      setTimeout(() => setToast(''), 3000)
    } catch (err) {
      setToast(err.response?.data?.message || 'Enrollment failed')
      setTimeout(() => setToast(''), 3000)
    } finally {
      setEnrolling(null)
    }
  }

  if (loading) return <Loader />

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
        <div>
          <h4 className="fw-bold mb-0">
            <i className="bi bi-book me-2 text-primary" />Learning Programs
          </h4>
          <p className="text-muted small mb-0">Trainings, workshops, hackathons, and certifications by top companies</p>
        </div>
      </div>

      {programs.length === 0 ? (
        <div className="text-center py-5 text-muted">
          <i className="bi bi-book fs-1 d-block mb-3" /><h5>No programs available</h5>
        </div>
      ) : (
        <div className="row g-4">
          {programs.map(p => {
            const color = TYPE_COLOR[p.programType] || 'primary'
            return (
              <div className="col-md-6 col-lg-4" key={p.id}>
                <div className="card h-100">
                  <div className="card-body">
                    <div className="d-flex justify-content-between mb-3">
                      <span className={`badge bg-${color} bg-opacity-10 text-${color}`}>{p.programType}</span>
                      {p.certificateProvided && (
                        <span className="badge bg-success bg-opacity-10 text-success">
                          <i className="bi bi-award me-1" />Certificate
                        </span>
                      )}
                    </div>
                    <h6 className="fw-bold mb-2">{p.title}</h6>
                    <p className="text-muted small mb-3">{p.description?.slice(0, 120)}...</p>

                    <div className="d-flex flex-wrap gap-2 mb-3 small text-muted">
                      {p.duration && <span><i className="bi bi-clock me-1" />{p.duration}</span>}
                      {p.mode && <span><i className="bi bi-laptop me-1" />{p.mode}</span>}
                      {p.fees && <span><i className="bi bi-cash me-1" />{p.fees}</span>}
                      {p.maxParticipants && <span><i className="bi bi-people me-1" />{p.maxParticipants} seats</span>}
                    </div>

                    {p.applicationDeadline && (
                      <small className="text-muted d-block mb-3">
                        <i className="bi bi-calendar me-1" />
                        Apply by: {new Date(p.applicationDeadline).toLocaleDateString()}
                      </small>
                    )}

                    <button
                      className={`btn btn-${color} w-100`}
                      onClick={() => handleEnroll(p.id)}
                      disabled={enrolling === p.id}
                    >
                      {enrolling === p.id ? <span className="spinner-border spinner-border-sm me-2" /> : null}
                      Enroll Now
                    </button>
                  </div>
                </div>
              </div>
            )
          })}
        </div>
      )}
    </div>
  )
}

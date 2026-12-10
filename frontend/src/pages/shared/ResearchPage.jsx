import React, { useEffect, useState } from 'react'
import { getAllResearch, joinResearch } from '../../api/researchApi'
import Loader from '../../components/common/Loader'
import { useAuth } from '../../context/AuthContext'

export default function ResearchPage() {
  const [projects, setProjects] = useState([])
  const [loading, setLoading] = useState(true)
  const [joining, setJoining] = useState(null)
  const { user } = useAuth()

  useEffect(() => {
    getAllResearch()
      .then(r => setProjects(r.data.data?.content ?? []))
      .finally(() => setLoading(false))
  }, [])

  const handleJoin = async (id) => {
    setJoining(id)
    try {
      await joinResearch(id)
      alert('Successfully joined the research collaboration!')
    } catch (err) {
      alert(err.response?.data?.message || 'Failed to join')
    } finally {
      setJoining(null)
    }
  }

  if (loading) return <Loader />

  return (
    <div className="container py-4">
      <div className="d-flex justify-content-between align-items-center mb-4">
        <div>
          <h4 className="fw-bold mb-0">
            <i className="bi bi-lightbulb me-2 text-primary" />Research Collaboration
          </h4>
          <p className="text-muted small mb-0">Live industry projects, innovation challenges, and research opportunities</p>
        </div>
      </div>

      {projects.length === 0 ? (
        <div className="text-center py-5 text-muted">
          <i className="bi bi-lightbulb fs-1 d-block mb-3" />
          <h5>No research projects available</h5>
        </div>
      ) : (
        <div className="row g-4">
          {projects.map(p => (
            <div className="col-md-6 col-lg-4" key={p.id}>
              <div className="card h-100">
                <div className="card-body">
                  <div className="d-flex gap-2 mb-2">
                    <span className="badge bg-primary bg-opacity-10 text-primary">{p.type}</span>
                    <span className={`badge ${p.status === 'OPEN' ? 'bg-success' : 'bg-secondary'} bg-opacity-10 text-${p.status === 'OPEN' ? 'success' : 'secondary'}`}>
                      {p.status}
                    </span>
                  </div>
                  <h6 className="fw-bold mb-2">{p.title}</h6>
                  <p className="text-muted small mb-3">{p.description?.slice(0, 150)}...</p>

                  {p.domain && (
                    <span className="badge bg-light text-dark mb-3">
                      <i className="bi bi-tag me-1" />{p.domain}
                    </span>
                  )}

                  <div className="d-flex gap-2 mt-auto">
                    {user && p.status === 'OPEN' && (
                      <button
                        className="btn btn-primary btn-sm flex-grow-1"
                        onClick={() => handleJoin(p.id)}
                        disabled={joining === p.id}
                      >
                        {joining === p.id ? <span className="spinner-border spinner-border-sm" /> : 'Join Collaboration'}
                      </button>
                    )}
                  </div>
                </div>
              </div>
            </div>
          ))}
        </div>
      )}
    </div>
  )
}

import React, { useEffect, useState } from 'react'
import { getSkillGap } from '../../api/studentApi'
import Loader from '../../components/common/Loader'

export default function SkillGap() {
  const [matches, setMatches] = useState([])
  const [selected, setSelected] = useState(null)
  const [loading, setLoading] = useState(true)

  useEffect(() => {
    getSkillGap(20).then(r => {
      const data = r.data.data ?? []
      setMatches(data)
      if (data.length > 0) setSelected(data[0])
    }).finally(() => setLoading(false))
  }, [])

  if (loading) return <Loader />

  return (
    <div className="fade-in">
      <div className="d-flex justify-content-between align-items-center mb-4">
        <div>
          <h4 className="fw-bold mb-0">Skill Gap Analysis</h4>
          <p className="text-muted small mb-0">Your match percentage across all active job openings</p>
        </div>
      </div>

      {matches.length === 0 ? (
        <div className="text-center py-5 text-muted">
          <i className="bi bi-graph-up fs-1 d-block mb-3" />
          <h5>No matches available</h5>
          <p>Complete your profile and add skills to see matches.</p>
        </div>
      ) : (
        <div className="row g-4">
          {/* Match List */}
          <div className="col-lg-5">
            <div className="card">
              <div className="card-header bg-white border-0">
                <h6 className="fw-bold mb-0">Job Matches ({matches.length})</h6>
              </div>
              <div className="card-body p-0">
                {matches.map(m => (
                  <div
                    key={`${m.studentId}-${m.jobId}`}
                    className={`p-3 border-bottom cursor-pointer ${selected?.jobId === m.jobId ? 'bg-primary bg-opacity-10' : ''}`}
                    onClick={() => setSelected(m)}
                    style={{ cursor: 'pointer' }}
                  >
                    <div className="d-flex justify-content-between align-items-start">
                      <div>
                        <div className="fw-semibold small">{m.jobTitle}</div>
                        <div className="text-muted small">{m.companyName}</div>
                      </div>
                      <div className="text-end ms-2">
                        <span className={`fw-bold ${m.matchPercentage >= 70 ? 'text-success' : m.matchPercentage >= 50 ? 'text-warning' : 'text-danger'}`}>
                          {m.matchPercentage?.toFixed(0)}%
                        </span>
                      </div>
                    </div>
                    <div className="progress mt-2" style={{ height: 5 }}>
                      <div
                        className={`progress-bar ${m.matchPercentage >= 70 ? 'bg-success' : m.matchPercentage >= 50 ? 'bg-warning' : 'bg-danger'}`}
                        style={{ width: `${m.matchPercentage}%` }}
                      />
                    </div>
                  </div>
                ))}
              </div>
            </div>
          </div>

          {/* Match Details */}
          {selected && (
            <div className="col-lg-7">
              <div className="card">
                <div className="card-body">
                  <h5 className="fw-bold mb-1">{selected.jobTitle}</h5>
                  <p className="text-muted mb-4">{selected.companyName}</p>

                  {/* Overall Match */}
                  <div className="text-center mb-4">
                    <div className="display-4 fw-bold mb-1" style={{
                      color: selected.matchPercentage >= 70 ? '#16a34a' : selected.matchPercentage >= 50 ? '#d97706' : '#dc2626'
                    }}>
                      {selected.matchPercentage?.toFixed(0)}%
                    </div>
                    <div className="text-muted">Overall Match</div>
                  </div>

                  {/* Score Breakdown */}
                  <h6 className="fw-bold mb-3">Score Breakdown</h6>
                  {[
                    { label: 'Skill Match (50%)', value: selected.skillScore, weight: 50 },
                    { label: 'Assessment Score (20%)', value: selected.assessmentScore, weight: 20 },
                    { label: 'Project Score (20%)', value: selected.projectScore, weight: 20 },
                    { label: 'Certifications (10%)', value: selected.certificationScore, weight: 10 },
                  ].map(item => (
                    <div key={item.label} className="mb-3">
                      <div className="d-flex justify-content-between small mb-1">
                        <span className="text-muted">{item.label}</span>
                        <span className="fw-semibold">{item.value?.toFixed(0)}%</span>
                      </div>
                      <div className="progress" style={{ height: 8 }}>
                        <div className="progress-bar bg-primary" style={{ width: `${item.value}%` }} />
                      </div>
                    </div>
                  ))}

                  {/* Missing Skills */}
                  {selected.missingSkills?.length > 0 && (
                    <div className="mt-4">
                      <h6 className="fw-bold mb-2 text-danger">
                        <i className="bi bi-exclamation-triangle me-1" />Missing Skills
                      </h6>
                      <div className="d-flex flex-wrap gap-2">
                        {selected.missingSkills.map(s => (
                          <span key={s} className="badge bg-danger bg-opacity-10 text-danger">{s}</span>
                        ))}
                      </div>
                    </div>
                  )}

                  {/* Recommended Courses */}
                  {selected.recommendedCourses?.filter(Boolean).length > 0 && (
                    <div className="mt-4">
                      <h6 className="fw-bold mb-2 text-primary">
                        <i className="bi bi-lightbulb me-1" />Recommended Courses
                      </h6>
                      {selected.recommendedCourses.filter(Boolean).map(c => (
                        <div key={c} className="d-flex align-items-center gap-2 mb-1">
                          <i className="bi bi-play-circle text-primary" />
                          <small>{c}</small>
                        </div>
                      ))}
                    </div>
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

import React, { useState, useEffect } from 'react'
import { Link } from 'react-router-dom'
import { useAuth } from '../../context/AuthContext'
import { getMyApplications, getSkillGap, getStudentProfile } from '../../api/studentApi'
import { getMyResults } from '../../api/assessmentApi'
import Loader from '../../components/common/Loader'
import StatusBadge from '../../components/common/StatusBadge'

export default function StudentDashboard() {
  const { user } = useAuth()
  const [profile, setProfile] = useState(null)
  const [applications, setApplications] = useState([])
  const [matches, setMatches] = useState([])
  const [assessmentResults, setAssessmentResults] = useState([])
  const [loading, setLoading] = useState(true)

  useEffect(() => {
    Promise.all([
      getStudentProfile(),
      getMyApplications(0, 5),
      getSkillGap(5),
      getMyResults()
    ]).then(([profileRes, appRes, matchRes, assessRes]) => {
      setProfile(profileRes.data.data)
      setApplications(appRes.data.data?.content ?? [])
      setMatches(matchRes.data.data ?? [])
      setAssessmentResults(assessRes.data.data ?? [])
    }).catch(() => {}).finally(() => setLoading(false))
  }, [])

  if (loading) return <Loader />

  const profileScore = Math.min(
    ((profile?.bio ? 15 : 0) +
     (profile?.resumeUrl ? 20 : 0) +
     (profile?.skills?.length > 0 ? 25 : 0) +
     (profile?.projects?.length > 0 ? 20 : 0) +
     (profile?.certificates?.length > 0 ? 20 : 0)), 100
  )

  return (
    <div className="fade-in">
      {/* Welcome */}
      <div className="bg-primary text-white rounded-4 p-4 mb-4"
           style={{ background: 'linear-gradient(135deg, #2563eb, #7c3aed) !important' }}>
        <div className="row align-items-center">
          <div className="col">
            <h4 className="fw-bold mb-1">Welcome back, {user?.fullName?.split(' ')[0]}! 👋</h4>
            <p className="mb-0 opacity-75">Here's your career dashboard overview</p>
          </div>
          <div className="col-auto d-none d-md-block">
            <div className="text-center">
              <div className="display-6 fw-bold">{profileScore}%</div>
              <small className="opacity-75">Profile Complete</small>
            </div>
          </div>
        </div>
        <div className="mt-3">
          <div className="d-flex justify-content-between small mb-1">
            <span>Profile Completeness</span><span>{profileScore}%</span>
          </div>
          <div className="progress" style={{ height: 8 }}>
            <div className="progress-bar bg-warning" style={{ width: `${profileScore}%` }} />
          </div>
        </div>
      </div>

      {/* Stats Row */}
      <div className="row g-3 mb-4">
        <div className="col-sm-6 col-md-3">
          <div className="stat-card">
            <div className="text-muted small mb-1"><i className="bi bi-send me-1" />Applications</div>
            <div className="stat-number">{applications.length}</div>
          </div>
        </div>
        <div className="col-sm-6 col-md-3">
          <div className="stat-card success">
            <div className="text-muted small mb-1"><i className="bi bi-tools me-1" />Skills Added</div>
            <div className="stat-number text-success">{profile?.skills?.length ?? 0}</div>
          </div>
        </div>
        <div className="col-sm-6 col-md-3">
          <div className="stat-card warning">
            <div className="text-muted small mb-1"><i className="bi bi-award me-1" />Certifications</div>
            <div className="stat-number text-warning">{profile?.certificates?.length ?? 0}</div>
          </div>
        </div>
        <div className="col-sm-6 col-md-3">
          <div className="stat-card secondary">
            <div className="text-muted small mb-1"><i className="bi bi-star me-1" />Skill Score</div>
            <div className="stat-number text-secondary">
              {profile?.overallSkillScore ? `${profile.overallSkillScore}%` : 'N/A'}
            </div>
          </div>
        </div>
      </div>

      <div className="row g-4">
        {/* Top Job Matches */}
        <div className="col-lg-6">
          <div className="card">
            <div className="card-header bg-white border-0 d-flex justify-content-between align-items-center">
              <h6 className="fw-bold mb-0"><i className="bi bi-bullseye me-2 text-primary" />Best Matches</h6>
              <Link to="/student/skill-gap" className="btn btn-sm btn-outline-primary">View All</Link>
            </div>
            <div className="card-body pt-0">
              {matches.length === 0 ? (
                <div className="text-center py-4 text-muted">
                  <i className="bi bi-search d-block fs-2 mb-2" />
                  <small>Complete your profile to see matches</small>
                </div>
              ) : matches.map(m => (
                <div key={`${m.studentId}-${m.jobId}`} className="d-flex align-items-center py-2 border-bottom">
                  <div className="flex-grow-1">
                    <div className="fw-semibold small">{m.jobTitle}</div>
                    <div className="text-muted small">{m.companyName}</div>
                  </div>
                  <div className="text-end">
                    <div className={`fw-bold ${m.matchPercentage >= 70 ? 'text-success' : m.matchPercentage >= 50 ? 'text-warning' : 'text-danger'}`}>
                      {m.matchPercentage?.toFixed(0)}%
                    </div>
                    <div className="progress" style={{ width: 80, height: 4 }}>
                      <div className={`progress-bar ${m.matchPercentage >= 70 ? 'bg-success' : m.matchPercentage >= 50 ? 'bg-warning' : 'bg-danger'}`}
                           style={{ width: `${m.matchPercentage}%` }} />
                    </div>
                  </div>
                </div>
              ))}
            </div>
          </div>
        </div>

        {/* Recent Applications */}
        <div className="col-lg-6">
          <div className="card">
            <div className="card-header bg-white border-0 d-flex justify-content-between align-items-center">
              <h6 className="fw-bold mb-0"><i className="bi bi-clock-history me-2 text-primary" />Recent Applications</h6>
              <Link to="/student/applications" className="btn btn-sm btn-outline-primary">View All</Link>
            </div>
            <div className="card-body pt-0">
              {applications.length === 0 ? (
                <div className="text-center py-4 text-muted">
                  <i className="bi bi-send d-block fs-2 mb-2" />
                  <small>No applications yet</small><br />
                  <Link to="/jobs" className="btn btn-sm btn-primary mt-2">Browse Jobs</Link>
                </div>
              ) : applications.map(app => (
                <div key={app.id} className="d-flex align-items-center py-2 border-bottom">
                  <div className="flex-grow-1">
                    <div className="fw-semibold small">{app.jobTitle}</div>
                    <div className="text-muted small">{app.companyName}</div>
                  </div>
                  <StatusBadge status={app.status} />
                </div>
              ))}
            </div>
          </div>
        </div>

        {/* Assessment Results */}
        <div className="col-12">
          <div className="card">
            <div className="card-header bg-white border-0 d-flex justify-content-between align-items-center">
              <h6 className="fw-bold mb-0"><i className="bi bi-clipboard-data me-2 text-primary" />Assessment Results</h6>
              <Link to="/student/assessments" className="btn btn-sm btn-outline-primary">Take Tests</Link>
            </div>
            <div className="card-body pt-0">
              {assessmentResults.length === 0 ? (
                <div className="text-center py-4 text-muted">
                  <i className="bi bi-clipboard d-block fs-2 mb-2" />
                  <small>No assessments completed yet</small><br />
                  <Link to="/student/assessments" className="btn btn-sm btn-primary mt-2">Start Assessment</Link>
                </div>
              ) : (
                <div className="row g-3">
                  {assessmentResults.map(r => (
                    <div key={r.id} className="col-sm-6 col-md-4">
                      <div className="border rounded-3 p-3">
                        <div className="fw-semibold small mb-1">{r.assessmentTitle}</div>
                        <div className="text-muted small mb-2">{r.category}</div>
                        <div className="d-flex align-items-center gap-2">
                          <div className="progress flex-grow-1" style={{ height: 8 }}>
                            <div className={`progress-bar ${r.passed ? 'bg-success' : 'bg-danger'}`}
                                 style={{ width: `${r.percentage}%` }} />
                          </div>
                          <span className={`fw-bold small ${r.passed ? 'text-success' : 'text-danger'}`}>
                            {r.percentage?.toFixed(0)}%
                          </span>
                        </div>
                        <small className={`badge mt-1 ${r.passed ? 'bg-success' : 'bg-danger'} bg-opacity-10 text-${r.passed ? 'success' : 'danger'}`}>
                          {r.passed ? 'Passed' : 'Failed'}
                        </small>
                      </div>
                    </div>
                  ))}
                </div>
              )}
            </div>
          </div>
        </div>
      </div>
    </div>
  )
}

import React from 'react'
import { Link } from 'react-router-dom'
import { useAuth } from '../../context/AuthContext'

const FEATURES = [
  { icon: '🎯', title: 'Skill Assessment', desc: 'MCQ-based assessments across technical, aptitude, and soft skills with auto-scoring.' },
  { icon: '🗺️', title: 'Skill Gap Analysis', desc: 'Intelligent matching engine that computes your match % for every job opening.' },
  { icon: '🏢', title: 'Industry Connect', desc: 'Directly connect with top companies posting jobs, internships, and training programs.' },
  { icon: '🎓', title: 'Learning Programs', desc: 'Access workshops, certifications, hackathons, and industry-led training bootcamps.' },
  { icon: '🤝', title: 'Mentorship', desc: 'Get paired with industry mentors and academic faculty for career guidance.' },
  { icon: '🔬', title: 'Research Collaboration', desc: 'Work on live industry problems, innovation challenges, and joint publications.' },
  { icon: '📊', title: 'Institution Analytics', desc: 'Real-time dashboards for placement rates, skill distribution, and industry trends.' },
  { icon: '📄', title: 'Digital Portfolio', desc: 'Shareable profile URL with projects, certifications, and assessment scores.' },
]

const STATS = [
  { number: '5000+', label: 'Students Registered' },
  { number: '200+', label: 'Partner Companies' },
  { number: '85%', label: 'Placement Rate' },
  { number: '1200+', label: 'Opportunities Posted' },
]

export default function LandingPage() {
  const { user } = useAuth()

  return (
    <div>
      {/* Hero */}
      <section className="hero-section">
        <div className="container py-5">
          <div className="row align-items-center">
            <div className="col-lg-6">
              <div className="hero-badge">
                <i className="bi bi-award me-2" />SIH26044 — Smart India Hackathon 2024
              </div>
              <h1 className="display-4 fw-bold mb-4">
                Bridging the Gap Between
                <span className="text-warning"> Academia</span> &amp;
                <span className="text-info"> Industry</span>
              </h1>
              <p className="lead opacity-75 mb-4">
                A unified platform connecting students, industries, academicians, and institutions
                to close the skill gap, accelerate placements, and foster research collaboration.
              </p>
              <div className="d-flex gap-3 flex-wrap">
                {user ? (
                  <Link to="/student/dashboard" className="btn btn-warning btn-lg fw-semibold">
                    <i className="bi bi-speedometer2 me-2" />Go to Dashboard
                  </Link>
                ) : (
                  <>
                    <Link to="/register" className="btn btn-warning btn-lg fw-semibold">
                      <i className="bi bi-person-plus me-2" />Get Started Free
                    </Link>
                    <Link to="/login" className="btn btn-outline-light btn-lg">
                      Sign In
                    </Link>
                  </>
                )}
              </div>
            </div>
            <div className="col-lg-6 d-none d-lg-flex justify-content-center">
              <div className="p-4" style={{ fontSize: '8rem' }}>🏛️</div>
            </div>
          </div>
        </div>
      </section>

      {/* Stats */}
      <section className="py-5 bg-primary text-white">
        <div className="container">
          <div className="row text-center g-4">
            {STATS.map(s => (
              <div className="col-sm-6 col-md-3" key={s.label}>
                <div className="display-5 fw-bold">{s.number}</div>
                <div className="opacity-75">{s.label}</div>
              </div>
            ))}
          </div>
        </div>
      </section>

      {/* Features */}
      <section className="py-5">
        <div className="container">
          <div className="text-center mb-5">
            <h2 className="fw-bold">Everything You Need</h2>
            <p className="text-muted">One platform. All stakeholders. Complete ecosystem.</p>
          </div>
          <div className="row g-4">
            {FEATURES.map(f => (
              <div className="col-sm-6 col-lg-3" key={f.title}>
                <div className="card h-100 p-4 text-center">
                  <div className="feature-icon mx-auto bg-primary bg-opacity-10">{f.icon}</div>
                  <h6 className="fw-bold mb-2">{f.title}</h6>
                  <p className="text-muted small mb-0">{f.desc}</p>
                </div>
              </div>
            ))}
          </div>
        </div>
      </section>

      {/* Roles */}
      <section className="py-5 bg-light">
        <div className="container">
          <div className="text-center mb-5">
            <h2 className="fw-bold">Who Is This For?</h2>
          </div>
          <div className="row g-4">
            {[
              { role: 'Students', icon: '🎓', color: 'primary', desc: 'Assess skills, apply for jobs, track applications, build portfolio' },
              { role: 'Industry', icon: '🏢', color: 'success', desc: 'Post jobs, search talent, schedule interviews, release offers' },
              { role: 'Academicians', icon: '👨‍🏫', color: 'warning', desc: 'FDP programs, research collaborations, industry consultancy' },
              { role: 'Institutions', icon: '🏛️', color: 'danger', desc: 'Analytics dashboards, placement tracking, industry partnerships' },
            ].map(r => (
              <div className="col-sm-6 col-lg-3" key={r.role}>
                <div className="card h-100 p-4 text-center">
                  <div className={`feature-icon mx-auto bg-${r.color} bg-opacity-10`}>{r.icon}</div>
                  <h5 className="fw-bold">{r.role}</h5>
                  <p className="text-muted small">{r.desc}</p>
                  <Link to="/register" className={`btn btn-${r.color} btn-sm mt-auto`}>Join as {r.role}</Link>
                </div>
              </div>
            ))}
          </div>
        </div>
      </section>

      {/* CTA */}
      <section className="py-5 bg-dark text-white text-center">
        <div className="container">
          <h2 className="fw-bold mb-3">Ready to Close the Skill Gap?</h2>
          <p className="lead opacity-75 mb-4">Join thousands of students and companies on the platform.</p>
          <Link to="/register" className="btn btn-warning btn-lg fw-semibold">
            Start for Free <i className="bi bi-arrow-right ms-2" />
          </Link>
        </div>
      </section>
    </div>
  )
}

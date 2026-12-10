import React, { useState } from 'react'
import { Link, useNavigate } from 'react-router-dom'
import { useAuth } from '../../context/AuthContext'

const ROLES = [
  { value: 'ROLE_STUDENT', label: 'Student', icon: 'bi-mortarboard' },
  { value: 'ROLE_INDUSTRY', label: 'Industry', icon: 'bi-building' },
  { value: 'ROLE_ACADEMICIAN', label: 'Academician', icon: 'bi-person-workspace' },
  { value: 'ROLE_INSTITUTION', label: 'Institution', icon: 'bi-bank' },
]

export default function Register() {
  const [form, setForm] = useState({
    fullName: '', email: '', password: '', confirmPassword: '', role: 'ROLE_STUDENT', phone: ''
  })
  const [error, setError] = useState('')
  const [loading, setLoading] = useState(false)
  const { register } = useAuth()
  const navigate = useNavigate()

  const handleSubmit = async (e) => {
    e.preventDefault()
    if (form.password !== form.confirmPassword) {
      setError('Passwords do not match')
      return
    }
    if (form.password.length < 8) {
      setError('Password must be at least 8 characters')
      return
    }
    setError('')
    setLoading(true)
    try {
      const { confirmPassword, ...payload } = form
      await register(payload)
      navigate('/student/dashboard', { replace: true })
    } catch (err) {
      setError(err.response?.data?.message || 'Registration failed')
    } finally {
      setLoading(false)
    }
  }

  return (
    <div className="auth-wrapper">
      <div className="auth-card" style={{ maxWidth: 500 }}>
        <div className="text-center mb-4">
          <div className="fs-1 text-primary mb-2"><i className="bi bi-person-plus-fill" /></div>
          <h4 className="fw-bold">Create Account</h4>
          <p className="text-muted small">Join the Academia-Industry Portal</p>
        </div>

        {error && <div className="alert alert-danger py-2 small">{error}</div>}

        <form onSubmit={handleSubmit}>
          {/* Role selection */}
          <div className="mb-3">
            <label className="form-label fw-semibold small">I am a...</label>
            <div className="row g-2">
              {ROLES.map(r => (
                <div className="col-6" key={r.value}>
                  <div
                    className={`border rounded-3 p-2 text-center cursor-pointer ${form.role === r.value ? 'border-primary bg-primary bg-opacity-10' : ''}`}
                    onClick={() => setForm(f => ({ ...f, role: r.value }))}
                    style={{ cursor: 'pointer' }}
                  >
                    <i className={`bi ${r.icon} d-block mb-1`} />
                    <small className="fw-semibold">{r.label}</small>
                  </div>
                </div>
              ))}
            </div>
          </div>

          <div className="mb-3">
            <label className="form-label fw-semibold small">Full Name</label>
            <input type="text" className="form-control" placeholder="Your full name"
              value={form.fullName}
              onChange={e => setForm(f => ({ ...f, fullName: e.target.value }))} required />
          </div>
          <div className="mb-3">
            <label className="form-label fw-semibold small">Email</label>
            <input type="email" className="form-control" placeholder="you@example.com"
              value={form.email}
              onChange={e => setForm(f => ({ ...f, email: e.target.value }))} required />
          </div>
          <div className="mb-3">
            <label className="form-label fw-semibold small">Phone (optional)</label>
            <input type="tel" className="form-control" placeholder="+91 XXXXXXXXXX"
              value={form.phone}
              onChange={e => setForm(f => ({ ...f, phone: e.target.value }))} />
          </div>
          <div className="row g-2 mb-3">
            <div className="col-6">
              <label className="form-label fw-semibold small">Password</label>
              <input type="password" className="form-control" placeholder="Min 8 chars"
                value={form.password}
                onChange={e => setForm(f => ({ ...f, password: e.target.value }))} required />
            </div>
            <div className="col-6">
              <label className="form-label fw-semibold small">Confirm Password</label>
              <input type="password" className="form-control" placeholder="Repeat password"
                value={form.confirmPassword}
                onChange={e => setForm(f => ({ ...f, confirmPassword: e.target.value }))} required />
            </div>
          </div>

          <button className="btn btn-primary w-100 py-2" disabled={loading}>
            {loading ? <><span className="spinner-border spinner-border-sm me-2" />Creating account...</> : 'Create Account'}
          </button>
        </form>

        <p className="text-center mt-3 small">
          Already have an account? <Link to="/login" className="text-primary fw-semibold">Sign in</Link>
        </p>
      </div>
    </div>
  )
}

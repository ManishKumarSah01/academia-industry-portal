import React, { useState } from 'react'
import { Link, useNavigate, useLocation } from 'react-router-dom'
import { useAuth } from '../../context/AuthContext'

export default function Login() {
  const [form, setForm] = useState({ email: '', password: '' })
  const [error, setError] = useState('')
  const [loading, setLoading] = useState(false)
  const { login } = useAuth()
  const navigate = useNavigate()
  const location = useLocation()

  const from = location.state?.from?.pathname || null

  const getDefaultPath = (roles) => {
    if (!roles?.length) return '/student/dashboard'
    if (roles.includes('ROLE_ADMIN')) return '/admin/dashboard'
    if (roles.includes('ROLE_INDUSTRY')) return '/industry/dashboard'
    if (roles.includes('ROLE_ACADEMICIAN')) return '/academician/dashboard'
    if (roles.includes('ROLE_INSTITUTION')) return '/institution/dashboard'
    return '/student/dashboard'
  }

  const handleSubmit = async (e) => {
    e.preventDefault()
    setError('')
    setLoading(true)
    try {
      const user = await login(form.email, form.password)
      navigate(from || getDefaultPath(user.roles), { replace: true })
    } catch (err) {
      setError(err.response?.data?.message || 'Invalid email or password')
    } finally {
      setLoading(false)
    }
  }

  return (
    <div className="auth-wrapper">
      <div className="auth-card">
        <div className="text-center mb-4">
          <div className="fs-1 text-primary mb-2">
            <i className="bi bi-buildings-fill" />
          </div>
          <h4 className="fw-bold">Welcome Back!</h4>
          <p className="text-muted small">Sign in to Academia-Industry Portal</p>
        </div>

        {error && <div className="alert alert-danger py-2 small">{error}</div>}

        <form onSubmit={handleSubmit}>
          <div className="mb-3">
            <label className="form-label fw-semibold small">Email Address</label>
            <div className="input-group">
              <span className="input-group-text"><i className="bi bi-envelope" /></span>
              <input
                type="email" className="form-control"
                placeholder="you@example.com"
                value={form.email}
                onChange={e => setForm(f => ({ ...f, email: e.target.value }))}
                required
              />
            </div>
          </div>
          <div className="mb-3">
            <label className="form-label fw-semibold small">Password</label>
            <div className="input-group">
              <span className="input-group-text"><i className="bi bi-lock" /></span>
              <input
                type="password" className="form-control"
                placeholder="Enter password"
                value={form.password}
                onChange={e => setForm(f => ({ ...f, password: e.target.value }))}
                required
              />
            </div>
          </div>
          <div className="d-flex justify-content-end mb-3">
            <Link to="/forgot-password" className="text-primary small">Forgot password?</Link>
          </div>

          <button className="btn btn-primary w-100 py-2" disabled={loading}>
            {loading ? <><span className="spinner-border spinner-border-sm me-2" />Signing in...</> : 'Sign In'}
          </button>
        </form>

        <hr />
        <div className="text-center small text-muted">
          <div className="mb-2 fw-semibold">Demo Credentials</div>
          <div>Admin: admin@portal.com / Admin@123</div>
          <div>Student: student@portal.com / Student@123</div>
          <div>Industry: industry@portal.com / Industry@123</div>
        </div>
        <p className="text-center mt-3 small">
          Don't have an account? <Link to="/register" className="text-primary fw-semibold">Register</Link>
        </p>
      </div>
    </div>
  )
}

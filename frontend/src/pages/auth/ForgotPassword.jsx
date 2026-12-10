import React, { useState } from 'react'
import { Link } from 'react-router-dom'
import { forgotPassword } from '../../api/authApi'

export default function ForgotPassword() {
  const [email, setEmail] = useState('')
  const [status, setStatus] = useState('')
  const [error, setError] = useState('')
  const [loading, setLoading] = useState(false)

  const handleSubmit = async (e) => {
    e.preventDefault()
    setLoading(true)
    try {
      await forgotPassword(email)
      setStatus('Password reset instructions have been sent to your email.')
    } catch (err) {
      setError(err.response?.data?.message || 'Failed to send reset email')
    } finally {
      setLoading(false)
    }
  }

  return (
    <div className="auth-wrapper">
      <div className="auth-card">
        <div className="text-center mb-4">
          <div className="fs-1 text-primary mb-2"><i className="bi bi-shield-lock" /></div>
          <h4 className="fw-bold">Forgot Password</h4>
          <p className="text-muted small">Enter your email to receive a reset link</p>
        </div>

        {status && <div className="alert alert-success py-2 small">{status}</div>}
        {error && <div className="alert alert-danger py-2 small">{error}</div>}

        <form onSubmit={handleSubmit}>
          <div className="mb-3">
            <label className="form-label fw-semibold small">Email Address</label>
            <input type="email" className="form-control" placeholder="you@example.com"
              value={email} onChange={e => setEmail(e.target.value)} required />
          </div>
          <button className="btn btn-primary w-100" disabled={loading}>
            {loading ? <span className="spinner-border spinner-border-sm" /> : 'Send Reset Link'}
          </button>
        </form>
        <p className="text-center mt-3 small">
          <Link to="/login" className="text-primary"><i className="bi bi-arrow-left me-1" />Back to Login</Link>
        </p>
      </div>
    </div>
  )
}

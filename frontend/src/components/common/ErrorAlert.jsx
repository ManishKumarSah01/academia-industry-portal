import React from 'react'

export default function ErrorAlert({ message, onRetry }) {
  return (
    <div className="alert alert-danger d-flex align-items-center gap-3" role="alert">
      <i className="bi bi-exclamation-triangle-fill fs-5" />
      <div className="flex-grow-1">{message || 'Something went wrong'}</div>
      {onRetry && (
        <button className="btn btn-sm btn-outline-danger" onClick={onRetry}>
          <i className="bi bi-arrow-clockwise me-1" />Retry
        </button>
      )}
    </div>
  )
}

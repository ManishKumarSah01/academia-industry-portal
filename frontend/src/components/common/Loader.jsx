import React from 'react'

export default function Loader({ text = 'Loading...' }) {
  return (
    <div className="loading-container">
      <div className="text-center">
        <div className="spinner-border text-primary" style={{ width: '3rem', height: '3rem' }} />
        <p className="mt-3 text-muted">{text}</p>
      </div>
    </div>
  )
}

import React from 'react'

const STATUS_CONFIG = {
  APPLIED:              { label: 'Applied',              className: 'status-applied' },
  UNDER_REVIEW:         { label: 'Under Review',         className: 'status-under_review' },
  SHORTLISTED:          { label: 'Shortlisted',          className: 'status-shortlisted' },
  INTERVIEW_SCHEDULED:  { label: 'Interview Scheduled',  className: 'status-interview_scheduled' },
  SELECTED:             { label: 'Selected',             className: 'status-selected' },
  OFFER_RELEASED:       { label: 'Offer Released',       className: 'status-offer_released' },
  ACCEPTED:             { label: 'Accepted',             className: 'status-accepted' },
  REJECTED:             { label: 'Rejected',             className: 'status-rejected' },
}

export default function StatusBadge({ status }) {
  const config = STATUS_CONFIG[status] || { label: status, className: 'bg-secondary text-white' }
  return <span className={`badge-status ${config.className}`}>{config.label}</span>
}

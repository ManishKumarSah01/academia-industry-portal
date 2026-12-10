import React, { useState, useEffect } from 'react'
import { getAllAssessments, getAssessmentById, submitAssessment } from '../../api/assessmentApi'
import Loader from '../../components/common/Loader'

export default function AssessmentPage() {
  const [assessments, setAssessments] = useState([])
  const [active, setActive] = useState(null)
  const [questions, setQuestions] = useState([])
  const [answers, setAnswers] = useState({})
  const [result, setResult] = useState(null)
  const [loading, setLoading] = useState(true)
  const [submitting, setSubmitting] = useState(false)
  const [timeLeft, setTimeLeft] = useState(null)

  useEffect(() => {
    getAllAssessments()
      .then(r => setAssessments(r.data.data ?? []))
      .finally(() => setLoading(false))
  }, [])

  useEffect(() => {
    if (!timeLeft) return
    if (timeLeft <= 0) { handleSubmit(); return }
    const timer = setInterval(() => setTimeLeft(t => t - 1), 1000)
    return () => clearInterval(timer)
  }, [timeLeft])

  const startAssessment = async (assessment) => {
    const r = await getAssessmentById(assessment.id)
    const a = r.data.data
    setActive(a)
    setQuestions(a.questions ?? [])
    setAnswers({})
    setResult(null)
    setTimeLeft(a.durationMinutes * 60)
  }

  const handleSubmit = async () => {
    setSubmitting(true)
    try {
      const payload = {}
      Object.entries(answers).forEach(([qId, idx]) => { payload[qId] = idx })
      const r = await submitAssessment(active.id, payload)
      setResult(r.data.data)
      setActive(null)
      setTimeLeft(null)
    } catch (err) {
      alert(err.response?.data?.message || 'Submission failed')
    } finally {
      setSubmitting(false)
    }
  }

  const formatTime = (secs) => {
    const m = Math.floor(secs / 60)
    const s = secs % 60
    return `${m}:${s.toString().padStart(2, '0')}`
  }

  if (loading) return <Loader />

  // Result screen
  if (result) return (
    <div className="container py-4" style={{ maxWidth: 600 }}>
      <div className="card text-center p-5">
        <div className={`display-1 mb-3 ${result.passed ? '✅' : '❌'}`}>
          {result.passed ? '🎉' : '😔'}
        </div>
        <h4 className="fw-bold">{result.passed ? 'Congratulations!' : 'Better luck next time'}</h4>
        <div className="display-4 fw-bold my-3" style={{ color: result.passed ? '#16a34a' : '#dc2626' }}>
          {result.percentage?.toFixed(1)}%
        </div>
        <p className="text-muted">Score: {result.score}/{result.totalMarks} in {result.assessmentTitle}</p>
        <div className="d-flex gap-3 justify-content-center mt-3">
          <button className="btn btn-primary" onClick={() => { setResult(null); setActive(null) }}>
            Take Another
          </button>
        </div>
      </div>
    </div>
  )

  // Assessment in progress
  if (active) return (
    <div className="container py-4">
      <div className="d-flex justify-content-between align-items-center mb-4">
        <div>
          <h5 className="fw-bold mb-0">{active.title}</h5>
          <small className="text-muted">{active.category}</small>
        </div>
        <div className="d-flex align-items-center gap-3">
          <div className={`fw-bold fs-5 ${timeLeft < 60 ? 'text-danger' : 'text-primary'}`}>
            <i className="bi bi-clock me-1" />{formatTime(timeLeft)}
          </div>
          <span className="badge bg-primary">{Object.keys(answers).length}/{questions.length} answered</span>
        </div>
      </div>

      {questions.map((q, qi) => (
        <div key={q.id} className="card mb-3">
          <div className="card-body">
            <div className="d-flex gap-3 mb-3">
              <span className="badge bg-primary flex-shrink-0">{qi + 1}</span>
              <p className="mb-0 fw-semibold">{q.questionText}</p>
            </div>
            <div className="row g-2">
              {q.options?.map(opt => (
                <div key={opt.id} className="col-sm-6">
                  <div
                    className={`border rounded-3 p-3 cursor-pointer ${answers[q.id] === opt.optionIndex ? 'border-primary bg-primary bg-opacity-10' : 'border-light'}`}
                    onClick={() => setAnswers(a => ({ ...a, [q.id]: opt.optionIndex }))}
                    style={{ cursor: 'pointer' }}
                  >
                    <span className="badge bg-secondary me-2">{String.fromCharCode(65 + opt.optionIndex)}</span>
                    {opt.optionText}
                  </div>
                </div>
              ))}
            </div>
          </div>
        </div>
      ))}

      <div className="d-flex justify-content-end gap-3 mt-4">
        <button className="btn btn-outline-secondary" onClick={() => { setActive(null); setTimeLeft(null) }}>
          Cancel
        </button>
        <button className="btn btn-primary" onClick={handleSubmit} disabled={submitting}>
          {submitting ? <span className="spinner-border spinner-border-sm me-2" /> : null}
          Submit Assessment ({Object.keys(answers).length}/{questions.length})
        </button>
      </div>
    </div>
  )

  // Assessment List
  return (
    <div className="fade-in">
      <h4 className="fw-bold mb-4">
        <i className="bi bi-clipboard-check me-2 text-primary" />Skill Assessments
      </h4>
      <div className="row g-4">
        {assessments.map(a => (
          <div className="col-md-6 col-lg-4" key={a.id}>
            <div className="card h-100">
              <div className="card-body">
                <div className="d-flex align-items-start mb-3">
                  <div className="feature-icon bg-primary bg-opacity-10 me-3" style={{ width: 48, height: 48 }}>
                    <i className="bi bi-clipboard-check text-primary" />
                  </div>
                  <div>
                    <h6 className="fw-bold mb-1">{a.title}</h6>
                    <span className="badge bg-secondary bg-opacity-10 text-secondary">{a.category}</span>
                  </div>
                </div>
                <p className="text-muted small mb-3">{a.description}</p>
                <div className="d-flex gap-3 mb-3 small text-muted">
                  <span><i className="bi bi-question-circle me-1" />{a.totalQuestions} questions</span>
                  <span><i className="bi bi-clock me-1" />{a.durationMinutes} min</span>
                  <span><i className="bi bi-trophy me-1" />Pass: {a.passingScore}%</span>
                </div>
                <button className="btn btn-primary w-100" onClick={() => startAssessment(a)}>
                  Start Assessment
                </button>
              </div>
            </div>
          </div>
        ))}
        {assessments.length === 0 && (
          <div className="col-12 text-center py-5 text-muted">
            <i className="bi bi-clipboard-x fs-1 d-block mb-3" />
            <h5>No assessments available</h5>
          </div>
        )}
      </div>
    </div>
  )
}

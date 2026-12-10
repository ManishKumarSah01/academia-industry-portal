import React from 'react'
import { Link } from 'react-router-dom'
import { useAuth } from '../../context/AuthContext'
import { useFetch } from '../../hooks/useFetch'
import { getDashboard } from '../../api/analyticsApi'
import Loader from '../../components/common/Loader'
import { BarChart, Bar, XAxis, YAxis, Tooltip, ResponsiveContainer, CartesianGrid } from 'recharts'

export default function InstitutionDashboard() {
  const { user } = useAuth()
  const { data, loading } = useFetch(getDashboard)

  if (loading) return <Loader />

  return (
    <div className="fade-in">
      <div className="bg-dark text-white rounded-4 p-4 mb-4">
        <h4 className="fw-bold mb-1">Institution Dashboard</h4>
        <p className="mb-0 opacity-75">Monitor placement metrics and analytics</p>
      </div>

      <div className="row g-3 mb-4">
        {[
          { label: 'Total Students', value: data?.totalStudents ?? 0, icon: 'bi-people', color: 'primary' },
          { label: 'Companies', value: data?.totalCompanies ?? 0, icon: 'bi-building', color: 'success' },
          { label: 'Placements', value: data?.totalPlacements ?? 0, icon: 'bi-trophy', color: 'warning' },
          { label: 'Placement %', value: `${data?.placementPercentage ?? 0}%`, icon: 'bi-percent', color: 'info' },
        ].map(c => (
          <div className="col-6 col-md-3" key={c.label}>
            <div className="stat-card">
              <div className="text-muted small mb-1"><i className={`bi ${c.icon} me-1`} />{c.label}</div>
              <div className={`stat-number text-${c.color}`}>{c.value}</div>
            </div>
          </div>
        ))}
      </div>

      <div className="row g-4">
        <div className="col-12">
          <div className="card">
            <div className="card-body">
              <div className="d-flex justify-content-between mb-4">
                <h6 className="fw-bold mb-0">Monthly Placements</h6>
                <Link to="/institution/analytics" className="btn btn-sm btn-outline-primary">Full Analytics</Link>
              </div>
              <ResponsiveContainer width="100%" height={200}>
                <BarChart data={data?.monthlyPlacements ?? []}>
                  <CartesianGrid strokeDasharray="3 3" stroke="#f0f0f0" />
                  <XAxis dataKey="month" tick={{ fontSize: 12 }} />
                  <YAxis tick={{ fontSize: 12 }} />
                  <Tooltip />
                  <Bar dataKey="placements" fill="#2563eb" radius={[4,4,0,0]} />
                </BarChart>
              </ResponsiveContainer>
            </div>
          </div>
        </div>
      </div>
    </div>
  )
}

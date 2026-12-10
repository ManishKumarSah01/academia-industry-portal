import React, { useState, useEffect } from 'react'
import {
  BarChart, Bar, XAxis, YAxis, CartesianGrid, Tooltip, Legend,
  PieChart, Pie, Cell, LineChart, Line, ResponsiveContainer
} from 'recharts'
import { getDashboard } from '../../api/analyticsApi'
import Loader from '../../components/common/Loader'

const COLORS = ['#2563eb','#7c3aed','#16a34a','#d97706','#dc2626','#0891b2','#9333ea','#065f46']

export default function InstitutionAnalytics() {
  const [data, setData] = useState(null)
  const [loading, setLoading] = useState(true)

  useEffect(() => {
    getDashboard().then(r => setData(r.data.data)).finally(() => setLoading(false))
  }, [])

  if (loading) return <Loader />
  if (!data) return null

  const branchData = Object.entries(data.branchWiseStudents ?? {}).map(([k, v]) => ({ name: k, students: v }))
  const statusData = Object.entries(data.applicationStatusDistribution ?? {}).map(([k, v]) => ({ name: k, value: v }))
  const skillData = (data.topSkills ?? []).map(s => ({ name: s.name, count: s.count }))

  return (
    <div className="fade-in">
      <h4 className="fw-bold mb-4">
        <i className="bi bi-graph-up me-2 text-primary" />Institution Analytics Dashboard
      </h4>

      {/* KPI Cards */}
      <div className="row g-3 mb-4">
        {[
          { label: 'Total Students', value: data.totalStudents, icon: 'bi-mortarboard', color: 'primary' },
          { label: 'Partner Companies', value: data.totalCompanies, icon: 'bi-building', color: 'success' },
          { label: 'Total Placements', value: data.totalPlacements, icon: 'bi-trophy', color: 'warning' },
          { label: 'Internships', value: data.totalInternships, icon: 'bi-briefcase', color: 'info' },
          { label: 'Placement Rate', value: `${data.placementPercentage}%`, icon: 'bi-percent', color: 'danger' },
          { label: 'Active Jobs', value: data.activeJobs, icon: 'bi-send', color: 'secondary' },
        ].map(card => (
          <div className="col-6 col-md-4 col-lg-2" key={card.label}>
            <div className={`stat-card ${card.color}`} style={{ borderLeftColor: `var(--bs-${card.color})` }}>
              <div className={`text-${card.color} small mb-1`}>
                <i className={`bi ${card.icon} me-1`} />{card.label}
              </div>
              <div className="fw-bold fs-4">{card.value}</div>
            </div>
          </div>
        ))}
      </div>

      <div className="row g-4">
        {/* Monthly Placements */}
        <div className="col-lg-8">
          <div className="card">
            <div className="card-body">
              <h6 className="fw-bold mb-4">Monthly Placements (Last 6 Months)</h6>
              <ResponsiveContainer width="100%" height={280}>
                <LineChart data={data.monthlyPlacements ?? []}>
                  <CartesianGrid strokeDasharray="3 3" stroke="#f0f0f0" />
                  <XAxis dataKey="month" tick={{ fontSize: 12 }} />
                  <YAxis tick={{ fontSize: 12 }} />
                  <Tooltip />
                  <Legend />
                  <Line type="monotone" dataKey="placements" stroke="#2563eb" strokeWidth={3} dot={{ r: 5 }} />
                </LineChart>
              </ResponsiveContainer>
            </div>
          </div>
        </div>

        {/* Application Status Pie */}
        <div className="col-lg-4">
          <div className="card">
            <div className="card-body">
              <h6 className="fw-bold mb-4">Application Status Distribution</h6>
              <ResponsiveContainer width="100%" height={280}>
                <PieChart>
                  <Pie data={statusData.filter(s => s.value > 0)} dataKey="value" nameKey="name"
                       cx="50%" cy="50%" outerRadius={90} label={({ name, percent }) =>
                         `${name.replace('_', ' ')}: ${(percent * 100).toFixed(0)}%`}
                  >
                    {statusData.map((_, i) => <Cell key={i} fill={COLORS[i % COLORS.length]} />)}
                  </Pie>
                  <Tooltip />
                </PieChart>
              </ResponsiveContainer>
            </div>
          </div>
        </div>

        {/* Top Skills Bar Chart */}
        <div className="col-lg-6">
          <div className="card">
            <div className="card-body">
              <h6 className="fw-bold mb-4">Top Skills in Demand</h6>
              <ResponsiveContainer width="100%" height={260}>
                <BarChart data={skillData} layout="vertical">
                  <CartesianGrid strokeDasharray="3 3" stroke="#f0f0f0" />
                  <XAxis type="number" tick={{ fontSize: 11 }} />
                  <YAxis dataKey="name" type="category" tick={{ fontSize: 11 }} width={120} />
                  <Tooltip />
                  <Bar dataKey="count" fill="#2563eb" radius={[0, 4, 4, 0]} />
                </BarChart>
              </ResponsiveContainer>
            </div>
          </div>
        </div>

        {/* Branch-wise Students */}
        <div className="col-lg-6">
          <div className="card">
            <div className="card-body">
              <h6 className="fw-bold mb-4">Branch-wise Student Distribution</h6>
              {branchData.length === 0 ? (
                <div className="text-center py-5 text-muted">
                  <i className="bi bi-bar-chart fs-1 d-block mb-2" />
                  <small>No branch data available yet</small>
                </div>
              ) : (
                <ResponsiveContainer width="100%" height={260}>
                  <BarChart data={branchData}>
                    <CartesianGrid strokeDasharray="3 3" stroke="#f0f0f0" />
                    <XAxis dataKey="name" tick={{ fontSize: 11 }} />
                    <YAxis tick={{ fontSize: 11 }} />
                    <Tooltip />
                    <Bar dataKey="students" fill="#7c3aed" radius={[4, 4, 0, 0]} />
                  </BarChart>
                </ResponsiveContainer>
              )}
            </div>
          </div>
        </div>
      </div>
    </div>
  )
}

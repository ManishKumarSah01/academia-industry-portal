import React from 'react'
import { BrowserRouter, Routes, Route, Navigate } from 'react-router-dom'
import { AuthProvider } from './context/AuthContext'
import { NotificationProvider } from './context/NotificationContext'
import ProtectedRoute from './components/common/ProtectedRoute'
import DashboardLayout from './components/layout/DashboardLayout'
import PublicLayout from './components/layout/PublicLayout'

// Auth
import Login from './pages/auth/Login'
import Register from './pages/auth/Register'
import ForgotPassword from './pages/auth/ForgotPassword'

// Landing & shared public
import LandingPage from './pages/shared/LandingPage'
import JobListings from './pages/shared/JobListings'
import LearningPrograms from './pages/shared/LearningPrograms'
import ResearchPage from './pages/shared/ResearchPage'
import Notifications from './pages/shared/Notifications'

// Student
import StudentDashboard from './pages/student/StudentDashboard'
import StudentApplications from './pages/student/StudentApplications'
import SkillGap from './pages/student/SkillGap'
import AssessmentPage from './pages/student/AssessmentPage'

// Industry
import IndustryDashboard from './pages/industry/IndustryDashboard'
import IndustryApplications from './pages/industry/IndustryApplications'

// Institution
import InstitutionDashboard from './pages/institution/InstitutionDashboard'
import InstitutionAnalytics from './pages/institution/InstitutionAnalytics'

// Admin
import AdminDashboard from './pages/admin/AdminDashboard'

function App() {
  return (
    <BrowserRouter>
      <AuthProvider>
        <NotificationProvider>
          <Routes>
            {/* Public pages */}
            <Route path="/" element={<PublicLayout><LandingPage /></PublicLayout>} />
            <Route path="/login" element={<Login />} />
            <Route path="/register" element={<Register />} />
            <Route path="/forgot-password" element={<ForgotPassword />} />
            <Route path="/jobs" element={<PublicLayout><JobListings /></PublicLayout>} />
            <Route path="/programs" element={<PublicLayout><LearningPrograms /></PublicLayout>} />
            <Route path="/research" element={<PublicLayout><ResearchPage /></PublicLayout>} />

            {/* Student routes */}
            <Route path="/student/dashboard" element={
              <ProtectedRoute allowedRoles={['ROLE_STUDENT']}>
                <DashboardLayout><StudentDashboard /></DashboardLayout>
              </ProtectedRoute>
            } />
            <Route path="/student/applications" element={
              <ProtectedRoute allowedRoles={['ROLE_STUDENT']}>
                <DashboardLayout><StudentApplications /></DashboardLayout>
              </ProtectedRoute>
            } />
            <Route path="/student/skill-gap" element={
              <ProtectedRoute allowedRoles={['ROLE_STUDENT']}>
                <DashboardLayout><SkillGap /></DashboardLayout>
              </ProtectedRoute>
            } />
            <Route path="/student/assessments" element={
              <ProtectedRoute allowedRoles={['ROLE_STUDENT']}>
                <DashboardLayout><AssessmentPage /></DashboardLayout>
              </ProtectedRoute>
            } />
            <Route path="/student/mentorship" element={
              <ProtectedRoute allowedRoles={['ROLE_STUDENT']}>
                <DashboardLayout>
                  <div className="p-4"><h4>Mentorship — Coming Soon</h4></div>
                </DashboardLayout>
              </ProtectedRoute>
            } />
            <Route path="/student/profile" element={
              <ProtectedRoute allowedRoles={['ROLE_STUDENT']}>
                <DashboardLayout>
                  <div className="p-4"><h4>Student Profile — Coming Soon</h4></div>
                </DashboardLayout>
              </ProtectedRoute>
            } />

            {/* Industry routes */}
            <Route path="/industry/dashboard" element={
              <ProtectedRoute allowedRoles={['ROLE_INDUSTRY']}>
                <DashboardLayout><IndustryDashboard /></DashboardLayout>
              </ProtectedRoute>
            } />
            <Route path="/industry/applications" element={
              <ProtectedRoute allowedRoles={['ROLE_INDUSTRY']}>
                <DashboardLayout><IndustryApplications /></DashboardLayout>
              </ProtectedRoute>
            } />
            <Route path="/industry/jobs" element={
              <ProtectedRoute allowedRoles={['ROLE_INDUSTRY']}>
                <DashboardLayout>
                  <div className="p-4"><h4>Job Postings — Coming Soon</h4></div>
                </DashboardLayout>
              </ProtectedRoute>
            } />
            <Route path="/industry/students" element={
              <ProtectedRoute allowedRoles={['ROLE_INDUSTRY']}>
                <DashboardLayout>
                  <div className="p-4"><h4>Find Talent — Coming Soon</h4></div>
                </DashboardLayout>
              </ProtectedRoute>
            } />

            {/* Academician routes */}
            <Route path="/academician/dashboard" element={
              <ProtectedRoute allowedRoles={['ROLE_ACADEMICIAN']}>
                <DashboardLayout>
                  <div className="p-4"><h4>Academician Dashboard — Coming Soon</h4></div>
                </DashboardLayout>
              </ProtectedRoute>
            } />
            <Route path="/academician/profile" element={
              <ProtectedRoute allowedRoles={['ROLE_ACADEMICIAN']}>
                <DashboardLayout>
                  <div className="p-4"><h4>Academician Profile — Coming Soon</h4></div>
                </DashboardLayout>
              </ProtectedRoute>
            } />

            {/* Institution routes */}
            <Route path="/institution/dashboard" element={
              <ProtectedRoute allowedRoles={['ROLE_INSTITUTION', 'ROLE_ADMIN']}>
                <DashboardLayout><InstitutionDashboard /></DashboardLayout>
              </ProtectedRoute>
            } />
            <Route path="/institution/analytics" element={
              <ProtectedRoute allowedRoles={['ROLE_INSTITUTION', 'ROLE_ADMIN']}>
                <DashboardLayout><InstitutionAnalytics /></DashboardLayout>
              </ProtectedRoute>
            } />

            {/* Admin routes */}
            <Route path="/admin/dashboard" element={
              <ProtectedRoute allowedRoles={['ROLE_ADMIN']}>
                <DashboardLayout><AdminDashboard /></DashboardLayout>
              </ProtectedRoute>
            } />
            <Route path="/admin/users" element={
              <ProtectedRoute allowedRoles={['ROLE_ADMIN']}>
                <DashboardLayout>
                  <div className="p-4"><h4>User Management — Coming Soon</h4></div>
                </DashboardLayout>
              </ProtectedRoute>
            } />
            <Route path="/admin/companies" element={
              <ProtectedRoute allowedRoles={['ROLE_ADMIN']}>
                <DashboardLayout>
                  <div className="p-4"><h4>Company Management — Coming Soon</h4></div>
                </DashboardLayout>
              </ProtectedRoute>
            } />
            <Route path="/admin/jobs" element={
              <ProtectedRoute allowedRoles={['ROLE_ADMIN']}>
                <DashboardLayout>
                  <div className="p-4"><h4>Job Management — Coming Soon</h4></div>
                </DashboardLayout>
              </ProtectedRoute>
            } />

            {/* Shared authenticated */}
            <Route path="/notifications" element={
              <ProtectedRoute>
                <DashboardLayout><Notifications /></DashboardLayout>
              </ProtectedRoute>
            } />

            {/* Fallback */}
            <Route path="/unauthorized" element={
              <div className="text-center py-5">
                <h2>403 — Unauthorized</h2>
                <a href="/" className="btn btn-primary mt-3">Go Home</a>
              </div>
            } />
            <Route path="*" element={<Navigate to="/" replace />} />
          </Routes>
        </NotificationProvider>
      </AuthProvider>
    </BrowserRouter>
  )
}

export default App

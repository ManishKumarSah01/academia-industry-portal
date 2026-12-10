import React from 'react'
import Navbar from './Navbar'

export default function PublicLayout({ children }) {
  return (
    <div>
      <Navbar />
      <main>{children}</main>
      <footer className="bg-dark text-light py-4 mt-5">
        <div className="container text-center">
          <p className="mb-0 opacity-75">
            &copy; 2024 Academia-Industry Collaboration Portal | SIH26044
          </p>
        </div>
      </footer>
    </div>
  )
}

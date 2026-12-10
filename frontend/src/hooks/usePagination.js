import { useState, useCallback } from 'react'

export function usePagination(initialPage = 0, initialSize = 10) {
  const [page, setPage] = useState(initialPage)
  const [size] = useState(initialSize)
  const [totalPages, setTotalPages] = useState(0)

  const nextPage = useCallback(() => setPage(p => Math.min(p + 1, totalPages - 1)), [totalPages])
  const prevPage = useCallback(() => setPage(p => Math.max(p - 1, 0)), [])
  const goToPage = useCallback((p) => setPage(p), [])

  return { page, size, totalPages, setTotalPages, nextPage, prevPage, goToPage }
}

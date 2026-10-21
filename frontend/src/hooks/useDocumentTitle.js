import { useEffect } from 'react'
import { AIRLINE } from '../utils/constants'

export function useDocumentTitle(title) {
  useEffect(() => {
    document.title = title ? `${title} | ${AIRLINE.name}` : AIRLINE.name
  }, [title])
}

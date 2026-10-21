import { useEffect } from 'react'
import { AIRLINE } from '../utils/constants'

/** Sets the browser tab title, e.g. "My trips | Rythm Airways". */
export function useDocumentTitle(title?: string): void {
  useEffect(() => {
    document.title = title ? `${title} | ${AIRLINE.name}` : AIRLINE.name
  }, [title])
}

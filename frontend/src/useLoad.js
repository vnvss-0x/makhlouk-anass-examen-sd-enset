import { useCallback, useEffect, useState } from 'react'
import { api } from './api'

/** Loads a query endpoint; returns [data, reload, error]. */
export function useLoad(path) {
  const [data, setData] = useState([])
  const [error, setError] = useState(null)
  const reload = useCallback(
    () => api(path).then((d) => { setData(d ?? []); setError(null) }).catch((e) => setError(e.message)),
    [path]
  )
  useEffect(() => { reload() }, [reload])
  return [data, reload, error]
}

/** Commands are processed asynchronously: give the projection a moment before reloading. */
export const afterProjection = (reload) => setTimeout(reload, 500)

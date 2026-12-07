// Every call goes through the API gateway, which routes /<service-name>/** via Eureka.
const GATEWAY = import.meta.env.VITE_GATEWAY_URL ?? 'http://localhost:9999'

export async function api(path, { method = 'GET', body } = {}) {
  const res = await fetch(GATEWAY + path, {
    method,
    headers: { 'Content-Type': 'application/json' },
    body: body && JSON.stringify(body),
  })
  const text = await res.text()
  if (!res.ok) {
    let detail = text
    try { detail = JSON.parse(text).detail ?? text } catch { /* plain text */ }
    throw new Error(detail || `HTTP ${res.status}`)
  }
  return text ? JSON.parse(text) : null
}

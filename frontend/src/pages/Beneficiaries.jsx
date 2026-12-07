import { useState } from 'react'
import { api } from '../api'
import { afterProjection, useLoad } from '../useLoad'

const EMPTY = { nom: '', prenom: '', rib: '', type: 'PHYSIQUE' }
const BASE = '/beneficiary-service'

export default function Beneficiaries() {
  const [beneficiaries, reload, error] = useLoad(`${BASE}/queries/beneficiaries`)
  const [form, setForm] = useState(EMPTY)
  const [editing, setEditing] = useState(null)
  const [msg, setMsg] = useState('')
  const [events, setEvents] = useState(null)

  const set = (k) => (e) => setForm({ ...form, [k]: e.target.value })
  const fail = (err) => setMsg(err.message)

  const submit = (e) => {
    e.preventDefault()
    const call = editing
      ? api(`${BASE}/commands/beneficiaries/${editing}`, { method: 'PUT', body: form })
      : api(`${BASE}/commands/beneficiaries`, { method: 'POST', body: form })
    call.then(() => { setForm(EMPTY); setEditing(null); setMsg(''); afterProjection(reload) }).catch(fail)
  }
  const edit = (b) => { setEditing(b.id); setForm({ nom: b.nom, prenom: b.prenom ?? '', rib: b.rib, type: b.type }) }
  const remove = (id) => api(`${BASE}/commands/beneficiaries/${id}`, { method: 'DELETE' }).then(() => afterProjection(reload)).catch(fail)
  const showEvents = (id) => api(`${BASE}/commands/beneficiaries/${id}/events`).then(setEvents).catch(fail)

  return (
    <section>
      <h2>Bénéficiaires</h2>
      <form onSubmit={submit}>
        <input placeholder="Nom" value={form.nom} required onChange={set('nom')} />
        <input placeholder="Prénom" value={form.prenom} onChange={set('prenom')} />
        <input placeholder="RIB (24 chiffres)" value={form.rib} required size={28} onChange={set('rib')} />
        <select value={form.type} onChange={set('type')}>
          <option value="PHYSIQUE">Personne physique</option>
          <option value="MORALE">Personne morale</option>
        </select>
        <button>{editing ? 'Modifier' : 'Ajouter'}</button>
        {editing && <button type="button" onClick={() => { setEditing(null); setForm(EMPTY) }}>Annuler</button>}
      </form>
      <p className="hint">Exemple de RIB valide : 011780000001234567890187</p>
      {(msg || error) && <p className="error">{msg || error}</p>}
      <table>
        <thead><tr><th>Nom</th><th>Prénom</th><th>RIB</th><th>Type</th><th></th></tr></thead>
        <tbody>
          {beneficiaries.map((b) => (
            <tr key={b.id}>
              <td>{b.nom}</td><td>{b.prenom}</td><td>{b.rib}</td><td>{b.type}</td>
              <td>
                <button onClick={() => edit(b)}>Modifier</button>
                <button onClick={() => remove(b.id)}>Supprimer</button>
                <button onClick={() => showEvents(b.id)}>Événements</button>
              </td>
            </tr>
          ))}
        </tbody>
      </table>
      {events && (
        <>
          <h3>Event Store (Axon Server) <button onClick={() => setEvents(null)}>Fermer</button></h3>
          <pre>{JSON.stringify(events, null, 2)}</pre>
        </>
      )}
    </section>
  )
}

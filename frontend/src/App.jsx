import { useState } from 'react'
import Beneficiaries from './pages/Beneficiaries'
import Transfers from './pages/Transfers'
import Assistant from './pages/Assistant'

const PAGES = { 'Bénéficiaires': Beneficiaries, Virements: Transfers, Assistant }

export default function App() {
  const [page, setPage] = useState('Bénéficiaires')
  const Page = PAGES[page]
  return (
    <>
      <nav>
        <strong>Ma Banque</strong>
        {Object.keys(PAGES).map((p) => (
          <button key={p} className={p === page ? 'active' : ''} onClick={() => setPage(p)}>{p}</button>
        ))}
      </nav>
      <main><Page /></main>
    </>
  )
}

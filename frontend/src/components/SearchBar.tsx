import { useState, type FormEvent } from 'react'

interface SearchBarProps {
  loading: boolean
  onSearch: (query: string) => void
}

export default function SearchBar({ loading, onSearch }: SearchBarProps) {
  const [query, setQuery] = useState('')

  function handleSubmit(event: FormEvent) {
    event.preventDefault()
    const term = query.trim()
    if (term) onSearch(term)
  }

  return (
    <form onSubmit={handleSubmit} className="flex gap-2">
      <input
        type="search"
        value={query}
        onChange={(event) => setQuery(event.target.value)}
        placeholder="Product name or barcode"
        aria-label="Product name or barcode"
        className="min-w-0 flex-1 rounded-lg border border-slate-300 bg-white px-3 py-2 text-base outline-none focus:border-emerald-600 focus:ring-2 focus:ring-emerald-200"
      />
      <button
        type="submit"
        disabled={loading || !query.trim()}
        className="rounded-lg bg-emerald-600 px-4 py-2 font-medium text-white hover:bg-emerald-700 disabled:cursor-not-allowed disabled:opacity-50"
      >
        {loading ? 'Searching…' : 'Search'}
      </button>
    </form>
  )
}

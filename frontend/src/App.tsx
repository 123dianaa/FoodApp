import { useEffect, useState } from 'react'
import { deleteProduct, fetchSavedProducts, saveProduct, searchProducts } from './api/products'
import ProductCard from './components/ProductCard'
import SavedProducts from './components/SavedProducts'
import SearchBar from './components/SearchBar'
import type { Product } from './types'

function messageOf(error: unknown): string {
  return error instanceof Error ? error.message : 'Something went wrong'
}

export default function App() {
  const [results, setResults] = useState<Product[] | null>(null)
  const [saved, setSaved] = useState<Product[]>([])
  const [searching, setSearching] = useState(false)
  const [loadingSaved, setLoadingSaved] = useState(true)
  const [error, setError] = useState<string | null>(null)

  useEffect(() => {
    fetchSavedProducts()
      .then(setSaved)
      .catch((cause) => setError(messageOf(cause)))
      .finally(() => setLoadingSaved(false))
  }, [])

  const savedBarcodes = new Set(saved.map((product) => product.barcode))

  async function handleSearch(query: string) {
    setSearching(true)
    setError(null)
    try {
      setResults(await searchProducts(query))
    } catch (cause) {
      setResults(null)
      setError(messageOf(cause))
    } finally {
      setSearching(false)
    }
  }

  async function handleSave(product: Product) {
    setError(null)
    try {
      const created = await saveProduct(product)
      setSaved((current) => [...current, created])
    } catch (cause) {
      setError(messageOf(cause))
    }
  }

  async function handleDelete(product: Product) {
    if (!product.id) return
    setError(null)
    try {
      await deleteProduct(product.id)
      setSaved((current) => current.filter((item) => item.id !== product.id))
    } catch (cause) {
      setError(messageOf(cause))
    }
  }

  return (
    <div className="min-h-screen bg-slate-50 text-slate-800">
      <header className="border-b border-slate-200 bg-white">
        <div className="mx-auto max-w-5xl px-4 py-4">
          <h1 className="text-xl font-bold text-slate-900">FoodApp</h1>
          <p className="text-sm text-slate-500">Find products and their macros per 100 g</p>
        </div>
      </header>

      <main className="mx-auto max-w-5xl px-4 py-4">
        <SearchBar loading={searching} onSearch={handleSearch} />

        {error && (
          <div role="alert" className="mt-3 rounded-lg border border-red-200 bg-red-50 px-3 py-2 text-sm text-red-800">
            {error}
          </div>
        )}

        <div className="mt-6 grid grid-cols-1 gap-8 md:grid-cols-2">
          <section aria-labelledby="results-heading" className="min-w-0">
            <h2 id="results-heading" className="mb-3 text-lg font-semibold text-slate-900">
              Search results
            </h2>
            {searching && (
              <p role="status" className="flex items-center gap-2 text-sm text-slate-500">
                <span className="h-4 w-4 animate-spin rounded-full border-2 border-slate-300 border-t-emerald-600" />
                Searching Open Food Facts…
              </p>
            )}
            {!searching && results === null && (
              <p className="text-sm text-slate-500">Type a product name or a barcode to start.</p>
            )}
            {!searching && results?.length === 0 && (
              <p className="text-sm text-slate-500">No products found. Try a different name or barcode.</p>
            )}
            {!searching && results && results.length > 0 && (
              <ul className="grid grid-cols-1 gap-3">
                {results.map((product) => {
                  const alreadySaved = savedBarcodes.has(product.barcode)
                  return (
                    <ProductCard
                      key={product.barcode}
                      product={product}
                      action={
                        <button
                          type="button"
                          disabled={alreadySaved}
                          onClick={() => handleSave(product)}
                          className="shrink-0 rounded-lg bg-emerald-600 px-3 py-1 text-sm font-medium text-white hover:bg-emerald-700 disabled:cursor-not-allowed disabled:bg-slate-200 disabled:text-slate-500"
                        >
                          {alreadySaved ? 'Saved' : 'Save'}
                        </button>
                      }
                    />
                  )
                })}
              </ul>
            )}
          </section>

          <section aria-labelledby="saved-heading" className="min-w-0">
            <h2 id="saved-heading" className="mb-3 text-lg font-semibold text-slate-900">
              Saved products ({saved.length})
            </h2>
            <SavedProducts products={saved} loading={loadingSaved} onDelete={handleDelete} />
          </section>
        </div>
      </main>
    </div>
  )
}

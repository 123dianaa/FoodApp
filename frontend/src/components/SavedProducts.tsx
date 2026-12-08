import type { Product } from '../types'
import ProductCard from './ProductCard'

interface SavedProductsProps {
  products: Product[]
  loading: boolean
  onDelete: (product: Product) => void
}

export default function SavedProducts({ products, loading, onDelete }: SavedProductsProps) {
  if (loading) {
    return <p className="text-sm text-slate-500">Loading saved products…</p>
  }
  if (products.length === 0) {
    return <p className="text-sm text-slate-500">Nothing saved yet. Search for a product and press Save.</p>
  }
  return (
    <ul className="grid grid-cols-1 gap-3">
      {products.map((product) => (
        <ProductCard
          key={product.id}
          product={product}
          action={
            <button
              type="button"
              onClick={() => onDelete(product)}
              className="shrink-0 rounded-lg border border-red-200 px-3 py-1 text-sm font-medium text-red-700 hover:bg-red-50"
            >
              Delete
            </button>
          }
        />
      ))}
    </ul>
  )
}

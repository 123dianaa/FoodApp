import type { ReactNode } from 'react'
import type { Product } from '../types'

interface ProductCardProps {
  product: Product
  action: ReactNode
}

function formatAmount(value: number): string {
  return Number.isInteger(value) ? String(value) : value.toFixed(1)
}

export default function ProductCard({ product, action }: ProductCardProps) {
  const { kcal, protein, fat, carbs } = product.macrosPer100g
  const macros = [
    { label: 'kcal', value: formatAmount(kcal) },
    { label: 'protein', value: `${formatAmount(protein)} g` },
    { label: 'fat', value: `${formatAmount(fat)} g` },
    { label: 'carbs', value: `${formatAmount(carbs)} g` },
  ]

  return (
    <li className="flex min-w-0 gap-3 rounded-xl border border-slate-200 bg-white p-3 shadow-sm">
      {product.imageUrl ? (
        <img
          src={product.imageUrl}
          alt=""
          loading="lazy"
          className="h-16 w-16 shrink-0 rounded-lg bg-slate-100 object-contain"
        />
      ) : (
        <div className="h-16 w-16 shrink-0 rounded-lg bg-slate-100" aria-hidden="true" />
      )}
      <div className="min-w-0 flex-1">
        <div className="flex items-start justify-between gap-2">
          <div className="min-w-0">
            <h3 className="line-clamp-2 break-words font-semibold text-slate-900">{product.name}</h3>
            <p className="truncate text-sm text-slate-500">
              {product.brand || 'Unknown brand'} · {product.barcode}
            </p>
          </div>
          {action}
        </div>
        {product.hasNutritionData ? (
          <>
            <dl className="mt-2 flex flex-wrap gap-1 text-center">
              {macros.map((macro) => (
                <div key={macro.label} className="min-w-14 flex-1 rounded-md bg-slate-50 px-1 py-1">
                  <dd className="text-sm font-semibold text-slate-900">{macro.value}</dd>
                  <dt className="text-xs text-slate-500">{macro.label}</dt>
                </div>
              ))}
            </dl>
            <p className="mt-1 text-right text-xs text-slate-400">per 100 g</p>
          </>
        ) : (
          <p className="mt-2">
            <span
              title="Open Food Facts has no complete nutrition values for this product"
              className="inline-block rounded-full bg-amber-100 px-2 py-0.5 text-xs font-medium text-amber-800"
            >
              no data
            </span>
          </p>
        )}
      </div>
    </li>
  )
}

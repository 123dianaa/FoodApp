import type { Product } from '../types'

async function request<T>(path: string, init?: RequestInit): Promise<T> {
  let response: Response
  try {
    response = await fetch(`/api/products${path}`, init)
  } catch {
    throw new Error('Cannot reach the server. Check your connection and try again.')
  }
  if (!response.ok) {
    throw new Error(await readErrorMessage(response))
  }
  return response.status === 204 ? (undefined as T) : response.json()
}

async function readErrorMessage(response: Response): Promise<string> {
  try {
    const body = await response.json()
    if (typeof body.message === 'string') return body.message
  } catch {
    // response had no JSON body
  }
  return `Request failed (${response.status})`
}

export function searchProducts(query: string): Promise<Product[]> {
  return request(`/search?query=${encodeURIComponent(query)}`)
}

export function fetchSavedProducts(): Promise<Product[]> {
  return request('')
}

export function saveProduct(product: Product): Promise<Product> {
  const { barcode, name, brand, imageUrl, macrosPer100g, hasNutritionData } = product
  return request('', {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify({ barcode, name, brand, imageUrl, macrosPer100g, hasNutritionData }),
  })
}

export function deleteProduct(id: string): Promise<void> {
  return request(`/${encodeURIComponent(id)}`, { method: 'DELETE' })
}

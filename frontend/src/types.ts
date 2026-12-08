export interface MacroNutrients {
  kcal: number
  protein: number
  fat: number
  carbs: number
}

export interface Product {
  id: string | null
  barcode: string
  name: string
  brand: string | null
  imageUrl: string | null
  macrosPer100g: MacroNutrients
  hasNutritionData: boolean
}

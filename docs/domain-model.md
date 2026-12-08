# FoodApp — доменна модель (UML класів)

> Діаграма в нотації з лекції #03: видимість `+ - # ~`, кратності, заповнений ромб = композиція, порожній = агрегація, `«interface»`. GitHub рендерить блок Mermaid прямо в README. Та сама діаграма є в `domain-model.puml` (PlantUML).

```mermaid
classDiagram
    direction LR

    %% ===== nutrition =====
    class MacroNutrients {
        <<value object>>
        -double kcal
        -double protein
        -double fat
        -double carbs
        +ZERO$ MacroNutrients
        +of(kcal, protein, fat, carbs)$ MacroNutrients
        +plus(other MacroNutrients) MacroNutrients
        +scale(factor double) MacroNutrients
        +deficitTo(target MacroNutrients) MacroNutrients
    }
    class DailyGoal {
        -MacroNutrients target
        +remaining(consumed MacroNutrients) MacroNutrients
        +isReached(consumed MacroNutrients) boolean
    }

    %% ===== units =====
    class Dimension {
        <<enumeration>>
        MASS
        VOLUME
        COUNT
    }
    class MeasurementUnit {
        <<enumeration>>
        GRAM
        KILOGRAM
        MILLILITER
        LITER
        TABLESPOON
        TEASPOON
        PIECE
        -Dimension dimension
        -double factorToBase
        +toBase(amount double) double
    }
    class Quantity {
        <<value object>>
        -double amount
        -MeasurementUnit unit
        +plus(other Quantity) Quantity
        +times(factor double) Quantity
        +hasSameDimensionAs(other Quantity) boolean
    }
    class ConversionProfile {
        <<value object>>
        -double gramsPerMilliliter
        -Double gramsPerPiece
        +canConvert(from Dimension, to Dimension) boolean
    }
    class UnitConverter {
        +toGrams(q Quantity, p ConversionProfile) double
        +convert(q Quantity, target MeasurementUnit, p ConversionProfile) Quantity
    }

    %% ===== product =====
    class Product {
        -String id
        -String name
        -String barcode
        -MacroNutrients macrosPer100g
        -ConversionProfile conversionProfile
        +macrosForGrams(grams double) MacroNutrients
        +getName() String
        +getConversionProfile() ConversionProfile
    }
    class FoodDataProvider {
        <<interface>>
        +findByName(query String) List~Product~
        +findByBarcode(barcode String) Optional~Product~
    }
    class OpenFoodFactsClient {
        -HttpClient http
        +findByName(query String) List~Product~
        +findByBarcode(barcode String) Optional~Product~
        -toProduct(json OffProductDto) Product
    }

    %% ===== recipe =====
    class Ingredient {
        -Product product
        -Quantity quantity
        +calculateMacros(c UnitConverter) MacroNutrients
        +scale(factor double) Ingredient
    }
    class Recipe {
        -String id
        -String name
        -int servings
        -List~Ingredient~ ingredients
        +addIngredient(p Product, q Quantity) void
        +removeIngredient(p Product) void
        +calculateTotalMacros(c UnitConverter) MacroNutrients
        +calculateMacrosPerServing(c UnitConverter) MacroNutrients
        +scale(newServings int) Recipe
        +getIngredients() List~Ingredient~
    }

    %% ===== planning =====
    class MealType {
        <<enumeration>>
        BREAKFAST
        LUNCH
        DINNER
        SNACK
    }
    class PlannedMeal {
        -LocalDate date
        -MealType type
        -Recipe recipe
        -int servings
        +calculateMacros(c UnitConverter) MacroNutrients
        +ingredientsToBuy() List~Ingredient~
    }
    class MealPlan {
        -LocalDate weekStart
        -List~PlannedMeal~ meals
        +planMeal(date, type, recipe, servings) void
        +removeMeal(date, type) void
        +mealsOn(date LocalDate) List~PlannedMeal~
        +macrosOn(date LocalDate, c UnitConverter) MacroNutrients
        +toShoppingList(c UnitConverter) ShoppingList
    }

    %% ===== shopping =====
    class ShoppingItem {
        -Product product
        -Quantity quantity
        -boolean bought
        +mergeWith(q Quantity, c UnitConverter) ShoppingItem
        +markBought() void
    }
    class ShoppingList {
        -List~ShoppingItem~ items
        +add(p Product, q Quantity, c UnitConverter) void
        +getItems() List~ShoppingItem~
    }

    %% ===== recommendation =====
    class MealRecommendationStrategy {
        <<interface>>
        +score(remaining MacroNutrients, candidate MacroNutrients) double
    }
    class ClosestMacroMatchStrategy {
        +score(remaining MacroNutrients, candidate MacroNutrients) double
    }
    class MealRecommender {
        -MealRecommendationStrategy strategy
        -UnitConverter converter
        +suggest(remaining MacroNutrients, candidates List~Recipe~, limit int) List~MealSuggestion~
    }
    class MealSuggestion {
        <<value object>>
        -Recipe recipe
        -int servings
        -double score
    }

    %% ===== relations =====
    MeasurementUnit --> "1" Dimension
    Quantity --> "1" MeasurementUnit
    Product *-- "1" MacroNutrients : macrosPer100g
    Product *-- "1" ConversionProfile
    DailyGoal *-- "1" MacroNutrients : target
    UnitConverter ..> Quantity
    UnitConverter ..> ConversionProfile

    FoodDataProvider <|.. OpenFoodFactsClient
    FoodDataProvider ..> Product : creates

    Recipe "1" *-- "1..*" Ingredient : ingredients
    Ingredient "0..*" --> "1" Product
    Ingredient *-- "1" Quantity

    MealPlan "1" *-- "0..*" PlannedMeal : meals
    PlannedMeal "0..*" o-- "1" Recipe
    PlannedMeal --> "1" MealType
    MealPlan ..> ShoppingList : creates

    ShoppingList "1" *-- "0..*" ShoppingItem : items
    ShoppingItem "0..*" --> "1" Product
    ShoppingItem *-- "1" Quantity

    MealRecommendationStrategy <|.. ClosestMacroMatchStrategy
    MealRecommender o-- "1" MealRecommendationStrategy : strategy
    MealRecommender ..> MealSuggestion : creates
    MealSuggestion --> "1" Recipe
    MealRecommender ..> DailyGoal : uses remaining()
```

## Пакети

| Пакет | Класи | Відповідальність |
|---|---|---|
| `nutrition` | `MacroNutrients`, `DailyGoal` | КБЖВ як значення, денна ціль і дефіцит |
| `unit` | `MeasurementUnit`, `Dimension`, `Quantity`, `ConversionProfile`, `UnitConverter` | одиниці виміру і перерахунок між ними |
| `product.domain` | `Product`, `FoodDataProvider` | продукт і контракт зовнішнього джерела даних |
| `product.openfoodfacts` | `OpenFoodFactsClient` | адаптер Open Food Facts, реалізує `FoodDataProvider` |
| `recipe` | `Recipe`, `Ingredient` | рецепт, підрахунок КБЖВ, масштабування |
| `planning` | `MealPlan`, `PlannedMeal`, `MealType` | тижневий план |
| `shopping` | `ShoppingList`, `ShoppingItem` | список покупок зі зведенням одиниць |
| `recommendation` | `MealRecommender`, `MealRecommendationStrategy`, `ClosestMacroMatchStrategy`, `MealSuggestion` | підказка страв під дефіцит |

## Рішення для захисту

**1. Інкапсуляція.** Усі поля `private`, сеттерів немає. Стан змінюється тільки методами з доменним змістом (`addIngredient`, `planMeal`, `markBought`). Колекції віддаються як незмінні копії (`List.copyOf`), щоб ніхто не обійшов інваріанти через `getIngredients().add(...)`. Інваріанти перевіряються в конструкторі: `servings > 0`, `amount >= 0`, КБЖВ не від'ємні.

**2. Value objects.** `MacroNutrients`, `Quantity`, `ConversionProfile`, `MealSuggestion` незмінні (у Java 21 це `record`). Операції повертають новий об'єкт: `a.plus(b)`, `m.scale(1.5)`. Тому їх безпечно ділити між об'єктами, і немає проблеми "хтось змінив мої макроси". Рівність за значенням, не за посиланням.

**3. Композиція замість спадкування.** У моделі немає жодного `extends` між доменними класами. Перевіряли тест "is-a": `Ingredient` не є `Product`, а *має* продукт і кількість. `PlannedMeal` не є `Recipe`, а посилається на нього. Єдине спадкування тут це реалізація інтерфейсів (`..|>`).

**4. Композиція vs агрегація (головне питання на захисті).**
- `Recipe *-- Ingredient`: інгредієнт не існує без рецепта, видаляється разом з ним. Заповнений ромб.
- `MealPlan *-- PlannedMeal`, `ShoppingList *-- ShoppingItem`: те саме.
- `PlannedMeal o-- Recipe`: рецепт живе сам по собі, його можна запланувати багато разів; видалення плану не видаляє рецепт. Порожній ромб.
- `Ingredient --> Product`: проста асоціація, продукт спільний для багатьох інгредієнтів.

**5. Інтерфейси як контракти.**
- `FoodDataProvider` відокремлює домен від Open Food Facts. Домен не знає про HTTP і JSON; `OpenFoodFactsClient` мапить відповідь API у `Product`. У тестах підставляємо фейковий провайдер, а в майбутньому можна додати локальну базу продуктів без змін у домені (принцип Dependency Inversion, OCP).
- `MealRecommendationStrategy` це патерн Strategy (GoF). `MealRecommender` не знає, *як* оцінювати страву; можна додати `HighProteinStrategy` без зміни рекомендатора. Поліморфізм у чистому вигляді.

**6. Масштабування рецепта.** `Recipe.scale(newServings)` повертає **новий** `Recipe`: коефіцієнт `newServings / servings` множиться на кожен `Ingredient` (`Quantity.times`). Оригінал не змінюється. Це також CQS: метод-запит не має побічних ефектів.

**7. Одиниці виміру.** Кожна `MeasurementUnit` знає свою `Dimension` (маса, об'єм, штуки) і множник до базової одиниці (г, мл, шт). Ложка = 15 мл, чайна ложка = 5 мл. Перехід між вимірами (мл → г, шт → г) залежить від продукту, тому ці дані живуть у `ConversionProfile` продукту (щільність, вага однієї штуки). `UnitConverter` це stateless доменний сервіс, що поєднує ці дві речі. Він передається в методи підрахунку як параметр, тож `Recipe` лишається простим об'єктом без залежностей від Spring.

**8. Список покупок.** `MealPlan.toShoppingList()` проходить усі `PlannedMeal`, масштабує інгредієнти під кількість порцій і додає в `ShoppingList.add(product, quantity, converter)`. Якщо такий продукт уже є, `ShoppingItem.mergeWith` зводить кількості: той самий вимір додається напряму (2 ложки + 100 мл = 130 мл), інший вимір конвертується через профіль продукту (3 шт яєць + 120 г = 300 г при 60 г/шт).

**9. Підказка страв.** `DailyGoal.remaining(consumed)` дає дефіцит (`MacroNutrients.deficitTo`, від'ємні значення обрізаються до 0). `MealRecommender.suggest` рахує КБЖВ на порцію кожного кандидата, оцінює стратегією і повертає топ-N `MealSuggestion`. `ClosestMacroMatchStrategy`: зважена відстань між дефіцитом і макросами страви, з штрафом за перевищення калорій.

**10. Чистий код.** Назви англійською без польських і українських символів, методи короткі, запити (`calculate*`, `mealsOn`) окремо від команд (`addIngredient`, `planMeal`).

## Припущення (позначені, можна змінити)

1. **Один користувач.** Немає `User`; `DailyGoal` і `MealPlan` належать "поточному користувачу". Якщо потрібні акаунти, додаємо `UserProfile *-- DailyGoal` і `UserProfile *-- MealPlan`.
2. **План прив'язаний до дат** (`LocalDate`), а не до днів тижня, щоб зберігати історію тижнів.
3. **КБЖВ продукту на 100 г**, як в Open Food Facts. Для рідин API теж дає на 100 г/мл; вважаємо щільність 1.0, якщо невідомо.
4. **Якщо конвертація неможлива** (штуки без ваги штуки), у списку покупок лишається окремий рядок для цього виміру, без вигадування ваги.
5. Репозиторії (`RecipeRepository`, `MealPlanRepository`) і JPA-сутності не на діаграмі: це шар інфраструктури, піде в C3/C4.
6. `Product` кешується в нашій БД після першого запиту до Open Food Facts, тож рецепти не залежать від доступності API.

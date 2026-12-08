# FoodApp — Meal Planner & Macro Tracker

Academic OOP project (Politechnika Wrocławska). A mobile-first web app for weekly meal planning, macro tracking (kcal, protein, fat, carbs), recipe scaling, shopping lists with unit conversion, and meal suggestions for the daily macro gap.

**Milestone 1 (current):** search products in Open Food Facts by name or barcode, save them to the local database, list and delete saved products. Recipes, meal plans, shopping lists and recommendations from the diagrams below are not implemented yet.

## Quick start

Requires Docker with Docker Compose.

```bash
docker compose up --build
```

| What | URL |
|---|---|
| Application (nginx + React SPA) | http://localhost:3000 |
| Backend API (Spring Boot) | http://localhost:8080/api/products |
| PostgreSQL | localhost:5432, database / user / password: `foodapp` |

Stop with `docker compose down` (add `-v` to also drop the database volume).

## API

| Method | Path | Description |
|---|---|---|
| GET | `/api/products/search?query=` | Search Open Food Facts. A numeric query is treated as a barcode, anything else as a product name. |
| POST | `/api/products` | Save a product. Returns `409` if the barcode is already saved. |
| GET | `/api/products` | List saved products. |
| DELETE | `/api/products/{id}` | Delete a saved product. Returns `404` if it does not exist. |

Each product carries `hasNutritionData`. It is `false` when Open Food Facts does not provide all four values (kcal, protein, fat, carbs) per 100 g; the UI then shows a "no data" badge instead of zeros.

If Open Food Facts does not answer within 5 seconds or fails, search returns `502`.

## Local development

Requires JDK 21, Maven, and Node.js 20+.

```bash
docker compose up db          # database only

cd backend
mvn spring-boot:run           # API on :8080
mvn test                      # unit tests

cd frontend
npm install
npm run dev                   # Vite dev server, proxies /api to :8080
npm run build                 # type-check and production build
```

## Project structure

```
backend/    Spring Boot 3, Java 21, Maven
  nutrition/              MacroNutrients (value object)
  product/domain/         Product, FoodDataProvider, ProductRepository, ProductCatalogService, exceptions
  product/api/            ProductController, ProductRequest, ProductResponse
  product/openfoodfacts/  OpenFoodFactsClient and Open Food Facts DTOs
  common/web/             ApiExceptionHandler
frontend/   React 18, TypeScript, Vite, Tailwind CSS; served by nginx in Docker
docs/       Source of the diagrams below
```

## Use case diagram

Source: [docs/use-case.md](docs/use-case.md)

```mermaid
flowchart LR
    U(["👤 Користувач"])
    OFF(["🌐 Open Food Facts API<br/>«system»"])

    subgraph FoodApp["FoodApp (межа системи)"]
        direction TB
        UC1(["UC1 Знайти продукт"])
        UC2(["UC2 Сканувати штрих-код"])
        UC3(["UC3 Створити рецепт"])
        UC4(["UC4 Масштабувати рецепт"])
        UC5(["UC5 Обчислити КБЖВ"])
        UC6(["UC6 Встановити денну ціль"])
        UC7(["UC7 Скласти тижневий план"])
        UC8(["UC8 Переглянути денний баланс"])
        UC9(["UC9 Підказати страву під дефіцит"])
        UC10(["UC10 Згенерувати список покупок"])
        UC11(["UC11 Звести одиниці виміру"])
    end

    U --- UC1
    U --- UC3
    U --- UC4
    U --- UC6
    U --- UC7
    U --- UC8
    U --- UC10

    UC1 --- OFF
    UC2 --- OFF

    UC2 -.->|«extend»| UC1
    UC3 -.->|«include»| UC1
    UC3 -.->|«include»| UC5
    UC4 -.->|«include»| UC5
    UC8 -.->|«include»| UC5
    UC9 -.->|«extend»| UC8
    UC10 -.->|«include»| UC11
```

## Domain model (UML class diagram)

Source: [docs/domain-model.md](docs/domain-model.md)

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

## Architecture (C4)

Source: [docs/ARCHITECTURE.md](docs/ARCHITECTURE.md)

### C1 — Context

```mermaid
---
title: C1 - Diagram kontekstowy FoodApp
---
flowchart TB
  user["<b>Użytkownik</b><br/><i>[Osoba]</i><br/>Planuje posiłki i kontroluje<br/>kcal, białko, tłuszcz, węglowodany"]
  foodapp["<b>FoodApp</b><br/><i>[System]</i><br/>Planer posiłków i licznik makroskładników:<br/>przepisy, plan tygodniowy, lista zakupów,<br/>podpowiedzi posiłków"]
  off["<b>Open Food Facts</b><br/><i>[System zewnętrzny]</i><br/>Otwarta baza produktów spożywczych:<br/>nazwy, kody kreskowe, wartości odżywcze"]

  user -- "Wyszukuje produkty, tworzy przepisy,<br/>planuje tydzień, generuje listę zakupów<br/><i>[HTTPS]</i>" --> foodapp
  foodapp -- "Pobiera dane produktów<br/>po nazwie lub kodzie kreskowym<br/><i>[HTTPS, REST/JSON]</i>" --> off

  classDef person fill:#08427b,stroke:#052e56,color:#fff
  classDef system fill:#1168bd,stroke:#0b4884,color:#fff
  classDef ext fill:#999999,stroke:#6b6b6b,color:#fff
  class user person
  class foodapp system
  class off ext
```

### C2 — Containers

```mermaid
---
title: C2 - Diagram kontenerów FoodApp (Docker Compose)
---
flowchart TB
  user["<b>Użytkownik</b><br/><i>[Osoba]</i>"]

  subgraph foodapp ["FoodApp [System]"]
    spa["<b>Aplikacja SPA</b><br/><i>[Kontener: React, TypeScript, Tailwind CSS]</i><br/>Interfejs użytkownika<br/>działający w przeglądarce"]
    web["<b>Serwer WWW</b><br/><i>[Kontener: nginx, port 3000]</i><br/>Serwuje pliki SPA,<br/>przekazuje /api/** do backendu"]
    api["<b>API aplikacji</b><br/><i>[Kontener: Java 21, Spring Boot 3, port 8080]</i><br/>Logika domenowa,<br/>REST API w formacie JSON"]
    db[("<b>Baza danych</b><br/><i>[Kontener: PostgreSQL 16]</i><br/>Cele dzienne, przepisy,<br/>plany, cache produktów z OFF")]
  end

  off["<b>Open Food Facts</b><br/><i>[System zewnętrzny]</i>"]

  user -- "Otwiera aplikację<br/><i>[HTTPS]</i>" --> web
  web -- "Dostarcza pliki<br/>HTML/JS/CSS" --> spa
  spa -- "Wywołuje /api/**<br/><i>[HTTPS, JSON]</i>" --> web
  web -- "Przekazuje żądania<br/><i>[HTTP, JSON]</i>" --> api
  api -- "Czyta i zapisuje<br/><i>[JDBC / JPA]</i>" --> db
  api -- "Wyszukuje produkty<br/><i>[HTTPS, REST/JSON]</i>" --> off

  classDef person fill:#08427b,stroke:#052e56,color:#fff
  classDef container fill:#438dd5,stroke:#2e6295,color:#fff
  classDef ext fill:#999999,stroke:#6b6b6b,color:#fff
  class user person
  class spa,web,api,db container
  class off ext
  style foodapp fill:none,stroke:#444,stroke-dasharray:5 5
```

### C3 — Components (backend API)

```mermaid
---
title: C3 - Diagram komponentów kontenera API aplikacji (Spring Boot)
---
flowchart TB
  spa["<b>Aplikacja SPA</b><br/><i>[Kontener: React, TypeScript]</i>"]

  subgraph api ["API aplikacji [Kontener: Spring Boot 3]"]
    ctrl["<b>Kontrolery REST</b><br/><i>[Komponent: Spring MVC]</i><br/>Mapują żądania i DTO,<br/>bez logiki biznesowej"]

    products["<b>ProductCatalogService</b><br/><i>[Komponent: @Service]</i><br/>Szukanie po nazwie<br/>i kodzie kreskowym, cache"]
    recipes["<b>RecipeService</b><br/><i>[Komponent: @Service]</i><br/>Konstruktor przepisów,<br/>skalowanie porcji, KBŻW"]
    plan["<b>MealPlanService</b><br/><i>[Komponent: @Service]</i><br/>Plan tygodniowy,<br/>suma KBŻW na dzień"]
    shopping["<b>ShoppingListService</b><br/><i>[Komponent: @Service]</i><br/>Scala składniki z planu<br/>w listę zakupów"]
    suggest["<b>MealRecommender</b><br/><i>[Komponent: @Service + strategie]</i><br/>Liczy deficyt KBŻW dnia,<br/>proponuje przepisy"]

    provider["<b>FoodDataProvider</b><br/><i>[Komponent: interfejs +<br/>OpenFoodFactsClient]</i><br/>Adapter zewnętrznego API"]
    units["<b>UnitConverter</b><br/><i>[Komponent: interfejs + strategie]</i><br/>g, ml, szt., łyżki<br/>do wspólnej jednostki"]
    repos["<b>Repozytoria</b><br/><i>[Komponent: Spring Data JPA]</i><br/>Dostęp do danych"]
  end

  off["<b>Open Food Facts</b><br/><i>[System zewnętrzny]</i>"]
  db[("<b>Baza danych</b><br/><i>[Kontener: PostgreSQL 16]</i>")]

  spa -- "JSON/HTTPS<br/>(przez nginx)" --> ctrl
  ctrl --> products & recipes & plan & shopping & suggest
  suggest -- "czyta spożycie dnia" --> plan
  suggest -- "szuka kandydatów" --> recipes
  shopping -- "czyta plan" --> plan
  shopping -- "normalizuje jednostki" --> units
  recipes -- "dane produktów" --> products
  products -- "pobiera produkty" --> provider
  provider -- "HTTPS, JSON" --> off
  products & recipes & plan --> repos
  repos -- "SQL / JDBC" --> db

  classDef container fill:#438dd5,stroke:#2e6295,color:#fff
  classDef component fill:#85bbf0,stroke:#5d82a8,color:#000
  classDef ext fill:#999999,stroke:#6b6b6b,color:#fff
  class spa,db container
  class ctrl,products,recipes,plan,shopping,suggest,provider,units,repos component
  class off ext
  style api fill:none,stroke:#444,stroke-dasharray:5 5
```

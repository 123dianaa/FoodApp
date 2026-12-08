# Project: Meal Planner & Macro Tracker

## Overview

Academic Object-Oriented Programming (OOP) project for Politechnika Wrocławska.
A mobile-first web application for weekly meal planning, macro tracking (kcal, protein, fat, carbs), recipe scaling, smart shopping list generation with unit conversion, and daily macro-gap meal recommendations.

## Tech Stack

- **Backend:** Java 21, Spring Boot 3 (Spring Web, Spring Data JPA, Validation), Maven
- **Database:** PostgreSQL 16
- **Frontend:** React 18, TypeScript, Vite, Tailwind CSS (mobile-first responsive UI)
- **External API:** Open Food Facts REST API (search by product name and barcode)
- **Infrastructure:** Docker & Docker Compose (single-command startup: `docker compose up --build`)

## OOP & Clean Code Rules (Strictly Enforced for Grading)

1. **Encapsulation:** All entity/model fields must be `private`. Expose behavior through well-defined methods, not anemic getters/setters where domain logic belongs.
2. **Composition over Inheritance:** Use inheritance only for genuine "is-a" relationships. Prefer composition and interfaces (`implements`) for services, converters, and recommendation strategies.
3. **Loose Coupling & High Cohesion:** Depend on interfaces between layers/modules (e.g., `FoodDataProvider` interface implemented by `OpenFoodFactsClient`, `UnitConverter`, `MealRecommendationStrategy`).
4. **Clean Code (Robert C. Martin):**
   - English identifiers only (no Polish diacritics).
   - Class names = nouns (`Recipe`, `Ingredient`, `UnitConverter`), method names = verbs (`calculateMacros`, `scaleToServings`).
   - Small, single-responsibility methods (one level of abstraction per method).
   - No redundant comments explaining _what_ the code does; code must be self-documenting.
   - Use Java `record` for immutable DTOs and value objects (e.g., `MacroNutrients`).
5. **Testing:** Write JUnit 5 unit tests for domain logic (macro calculations, recipe scaling, unit conversion, meal recommendation).

## Full Target Domain Model

- `MacroNutrients` (value object / embeddable: calories, protein, fat, carbs per 100g or total)
- `Product` (barcode, name, brand, macrosPer100g, imageUrl — cached/saved from Open Food Facts)
- `MeasurementUnit` (enum: `GRAM`, `MILLILITER`, `PIECE`, `TABLESPOON`, `TEASPOON`)
- `Ingredient` (product, quantity, unit — belongs to a `Recipe`)
- `Recipe` (name, baseServings, list of `Ingredient`, methods: `calculateTotalMacros()`, `calculateMacrosPerServing()`, `scale(int targetServings)`)
- `MealPlan` & `PlannedMeal` (7-day weekly schedule assigning recipes + servings to days/meal slots)
- `ShoppingList` & `UnitConverter` (aggregates ingredients from `MealPlan`, converts and merges units into normalized quantities)
- `DailyGoal` & `MealRecommender` (calculates remaining macro deficit and suggests the best-matching recipe)

## Documentation

- Maintain `README.md` with up-to-date **Mermaid** diagrams:
  - UML Class Diagram of the domain model
  - UML Use Case Diagram
  - C4 Context / Container overview

## Workflow Rules

- Always verify changes by compiling and running tests (`mvn test` / `npm run build`) before finishing a task.
- Keep Dockerfiles and `docker-compose.yml` working at all times.

# Architektura FoodApp (model C4)

> Для README: блоки `mermaid` нижче GitHub рендерить сам. Текст діаграм польською (для викладача), пояснення українською (для підготовки до захисту). Версія 1, 2026-12-08.

## C1 - Diagram kontekstowy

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

**Що показує.** FoodApp як одна «чорна скринька», хто нею користується і з якими зовнішніми системами вона говорить. Технологій тут немає навмисно.

**Як пояснити на захисті.** «Є один актор, користувач, який планує харчування. Наша система залежить лише від однієї зовнішньої системи, Open Food Facts, звідки беремо назви, штрих-коди і КБЖВ продуктів. Усе інше (рецепти, плани, списки покупок) — наші власні дані.»

## C2 - Diagram kontenerów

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

**Що показує.** Чотири окремо запущені частини (контейнери в сенсі C4, і водночас сервіси в Docker Compose, крім SPA, яка працює в браузері):

| Kontener | Технологія | Відповідальність |
|---|---|---|
| Aplikacja SPA | React + TypeScript + Tailwind | UI, жодної бізнес-логіки, лише виклики REST |
| Serwer WWW | nginx, порт 3000 | віддає зібрану SPA, проксіює `/api/**` на бекенд |
| API aplikacji | Java 21 + Spring Boot 3, порт 8080 | уся логіка: підрахунок КБЖВ, масштабування, план, список покупок, підказки |
| Baza danych | PostgreSQL 16 | постійні дані + кеш продуктів з OFF |

**Ключові аргументи.** Браузер бачить лише один origin (nginx), тому немає проблем з CORS. Тільки бекенд звертається до Open Food Facts, тож зовнішнє API можна замінити, не чіпаючи фронтенд. Логіка домену зосереджена в одному місці, у Java, де її видно з погляду ООП.

## C3 - Diagram komponentów (API aplikacji)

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

**Що показує.** Внутрішню будову контейнера «API aplikacji». Шари: контролери → сервіси → репозиторії, плюс два інтерфейси, які несуть основний ООП-зміст.

**Де тут ООП (головне для захисту):**
- **Інтерфейси як контракти.** `FoodDataProvider` — інтерфейс, `OpenFoodFactsClient` — його реалізація (патерн Adapter). Сервіс залежить від абстракції, а не від HTTP-клієнта, тому в тестах підставляємо фейковий провайдер (DIP, low coupling).
- **Strategy.** `UnitConverter` має окремі стратегії для г, мл, штук і ложок. Нова одиниця = новий клас, без змін у `ShoppingListService` (Open/Closed).
- **Strategy для підказок.** `MealRecommender` делегує вибір страви інтерфейсу `MealRecommendationStrategy` (напр. `ClosestMacroMatchStrategy`, `HighProteinStrategy`).
- **Композиція замість наслідування.** `MealRecommender` не наслідує інші сервіси, а використовує `MealPlanService` і `RecipeService` через конструктор (dependency injection).
- **Тонкі контролери.** Контролери лише мапують DTO; логіка в сервісах і доменних класах (high cohesion, SRP).
- **Інкапсуляція в домені.** Класи `Recipe`, `Ingredient`, `Quantity`, `MacroNutrients`, `MealPlan`, `DailyGoal` навмисно не показані на C3: це рівень C4 (код), тобто діаграма класів UML, яку робимо окремо. `Quantity` і `MacroNutrients` — незмінні value objects (`record`). Узгоджено з [доменною моделлю](domain-model.md).

## Припущення першої версії (перевірити)

1. Один користувач, без класу `User` і без ролей (як у доменній моделі).
2. Автентифікацію (логін) на діаграмах не показано; якщо вона буде, це ще один компонент на C3 (Spring Security) і таблиця користувачів. **Відкрите питання.**
3. nginx працює як reverse proxy для `/api/**`; браузер не ходить напряму на порт 8080.
4. Продукти з Open Food Facts кешуються в PostgreSQL, щоб не дублювати запити і мати власні ID для рецептів.
5. Бекенд — моноліт, поділений на пакети за функціями (product, recipe, plan, shopping, suggestion), а не мікросервіси.
6. Штрих-код вводиться як число (без сканування камерою) — у першій версії.
7. Платформа WWW (фото теми допускає «mobilna lub WWW»).
8. Рівень C4 (Code) робимо як окрему UML-діаграму класів, згідно з лекцією #03 (порядок C1 → C2 → C3 → діаграма класів).

## Можливі питання на захисті

- *Чим контейнер відрізняється від компонента?* Контейнер запускається окремо (окремий процес або застосунок у браузері), компонент — це група класів усередині одного контейнера, без окремого запуску.
- *Чому Open Food Facts не викликається з фронтенду?* Щоб логіка і залежність від зовнішнього API були в одному місці за інтерфейсом `FoodDataProvider`; фронтенд не знає, звідки дані.
- *Чому SPA і nginx — два контейнери?* nginx працює на сервері, SPA виконується в браузері користувача; це різні середовища виконання.

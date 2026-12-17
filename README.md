# Recipe App

An Android app for saving recipes and turning them into a shopping list.
Built with Kotlin and Jetpack Compose for the ATU Sligo Mobile Applications assignment.

**Student:** Horuiaf Uzzaman (S00272951)

## Design
- Prototype (view-only, no sign-in): https://www.figma.com/proto/vSdVotBf6k5eZOiQQj04Nv/Recipe-App?node-id=2-355&p=f&t=mezLaduPHpBZR7Jx-0&scaling=scale-down&content-scaling=fixed&page-id=1%3A2&starting-point-node-id=2%3A355
- Wireframes and IA diagram: https://www.figma.com/design/vSdVotBf6k5eZOiQQj04Nv/Recipe-App?node-id=1-2&p=f

## The problem
Recipes end up spread across websites, screenshots and notes, and writing a shopping list from them by hand is slow.
This app keeps recipes in one place, turns a recipe's ingredients into a shopping list in one tap, and has a hands-free cooking mode for when your hands are messy.

## Features
- **Recipes:** add, view, search, edit and delete recipes (name, time, ingredients, steps, photo)
- **Photo of the dish:** taken in the app with CameraX
- **Shopping list:** add items by hand or from a recipe, tick them off, delete them
- **Automatic cleanup:** WorkManager clears bought items once a day
- **Cooking mode:** one big step at a time
  - Light sensor: switches to dark colours in a dim kitchen
  - Proximity sensor: wave over the phone to go to the next step
- **Light, dark or system theme** (Settings)
- **Portrait and landscape:** bottom bar in portrait, navigation rail in landscape; the detail screen uses two columns in landscape
- Empty states and form validation (for example "Name is required")

## Screens
| Screen | What it does | Room |
|---|---|---|
| Onboarding | Start screen, "Get started" | - |
| Recipe list | All recipes, search, + button | Read |
| Recipe detail | Photo, ingredients, steps, actions | Read, Delete |
| Add / Edit recipe | Form with validation and photo | Create, Update |
| Camera | CameraX preview and capture | Saves photo path |
| Cooking mode | Steps one at a time with 2 sensors | Read |
| Shopping list | To buy / Bought lists | Create, Read, Update, Delete |
| Settings | Theme choice, info | - |

## How it is built
- **Language / UI:** Kotlin, Jetpack Compose, Material 3
- **Navigation:** Navigation Compose (`NavHost`, `NavController`, `RecipeScreen` enum for routes)
- **State:** `RecipeViewModel` (AndroidViewModel) exposing `StateFlow`; screens receive state and callbacks only
- **Data:** Room
  - `Recipe` and `ShoppingItem` entities (a shopping item can link to a recipe with `recipeId`)
  - `RecipeDao`, `ShoppingDao` (DAO queries return `Flow`)
  - `RecipeDatabase` (single instance)
- **Background work:** `ClearBoughtWorker` (CoroutineWorker)
  - Periodic: once a day, only when the battery is not low (scheduled in `MainActivity`)
  - One-time: when the user taps "Clear bought items"; the result is shown in a Toast and in Logcat (tag `ClearBoughtWorker`)
- **Camera:** CameraX `LifecycleCameraController`, permission request, rotation fix, photo saved as JPEG in app storage, path stored in Room
- **Sensors:** `SensorManager` with `TYPE_LIGHT` and `TYPE_PROXIMITY`, registered and unregistered with `DisposableEffect`; shows "not available" if a sensor is missing

### Project structure
```
app/src/main/java/com/example/recipeapp/
├── MainActivity.kt          starts the app, schedules daily WorkManager task
├── RecipeApp.kt             NavHost, app bar, bottom bar / navigation rail
├── data/                    Room entities, DAOs, database, photo storage
├── ui/                      screens and RecipeViewModel
└── worker/                  ClearBoughtWorker
```

## How to run
1. Clone the repo and open it in Android Studio
2. Let Gradle sync
3. Run on an emulator or device (minimum Android 8.0, API 26)
4. Emulator camera: Device Manager → Edit → Advanced → Back camera: **VirtualScene**
5. Emulator sensors: Extended Controls (⋮) → Virtual sensors → Additional sensors → move **Light** and **Proximity**

## Tests
| Type | File | What it checks |
|---|---|---|
| Local unit | `app/src/test/.../RecipeTest.kt` | Ingredients and steps text is split into lists correctly |
| Instrumented (Room) | `app/src/androidTest/.../RecipeDaoTest.kt` | Create, Read, Update, Delete with an in-memory database, and the "delete bought items" query |
| Compose UI / navigation | `app/src/androidTest/.../RecipeNavigationTest.kt` | Start screen, Get started, + button, empty-name error, Shopping tab |

Run them from Android Studio: right-click the `test` or `androidTest` folder → **Run Tests**.
All 14 tests pass (4 local, 10 instrumented).

## Known limitations
- The theme choice is not saved after the app closes
- Ingredients are stored as text, one per line, rather than as a separate table

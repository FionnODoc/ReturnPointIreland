# ReturnPoint Ireland

A personal Android directory of Irish deposit return points: the shops and
machines where you can return cans and bottles. You keep your own list of
places, record how each one takes returns, add a photo and a location, and see
them all on a map.

Mobile App Development 1, Assignment 2 (Project X Part II), SETU.
Fionn O Dochartaigh, 20106639.

## Features

### From Assignment 1

- Add a return point with name, address, town, county and return method
  (reverse vending machine, manual at the counter, or unknown), plus notes.
- County and return method are chosen from dropdown lists. Required fields are
  checked before saving.
- List all return points in a RecyclerView, with a message when the list is empty.
- Edit a return point, or delete it after a confirmation dialog.
- Search by name, address or town (not case sensitive).
- Filter by county and by return method. Search and filters work together, and
  Reset clears them.
- "Map" button on each row opens the address in a maps app using an implicit
  `geo:` intent.
- Toolbar menu navigation.

### Added in Assignment 2

- **JSON persistence**: return points are saved to `return_points.json` in the
  app's private storage with Gson and reloaded when the app starts.
- **Delete all**: overflow menu item on the list screen, with a confirmation dialog.
- **Photo**: choose a photo for each return point with the system picker. It is
  shown on the form and in the list.
- **Last visited date**: picked with a Material date picker (no future dates).
- **Location**: optional latitude and longitude on the form, validated
  (both or neither, latitude -90 to 90, longitude -180 to 180).
- **Map picker**: "Set location on map" opens an OpenStreetMap view. Tap to
  place the marker and "Use this location" fills in the coordinates. When
  editing, the map opens at the saved location.
- **Map of all return points**: from the main menu. Each point with a location
  has a marker; tapping it shows the name, address, return method and photo.
  The map zooms to fit all markers, and says so when no point has a location.
- **Splash screen** using the AndroidX SplashScreen API.
- **Night mode** toggle in the main menu, remembered between launches.

## Screens

| Screen | Class |
|---|---|
| Main (menu) | `MainActivity` |
| List, search, filters | `ReturnPointListActivity` + `ReturnPointAdapter` |
| Add / Edit form | `AddEditActivity` |
| Pick a location | `MapPickerActivity` |
| Map of all points | `MapListActivity` |

Data lives in `ReturnPointStore`, shared through the `AppData` object, which
`MainApp` (the `Application` class) sets up when the app starts.

## Data

`ReturnPointStore` keeps the list in memory and writes it to
`return_points.json` after every add, update or delete. Three demo records,
labelled "Demo", are added only the first time the app runs.

The fields added in Assignment 2 (`imageUri`, `lastVisited`, `latitude`,
`longitude`) are optional, so they are nullable with a default of `null`.
JSON saved before they existed still loads, with those fields empty.

## Running the app

1. Open the project in Android Studio.
2. Let Gradle sync.
3. Run the `app` configuration on an emulator or device (Android 7.0, API 24 or
   later). The maps need an internet connection to load tiles.

Built with Kotlin and XML layouts. Libraries: AndroidX AppCompat, Core KTX,
Activity, ConstraintLayout, RecyclerView, SplashScreen, Material Components,
Gson and osmdroid.

## Git

- Each feature was built on its own `feature/tNN-<name>` branch and merged into
  `main` with a merge commit. From `t16` onwards each feature also has a GitHub
  issue and a pull request that closes it.
- Tags: `v0.1-crud` (add, list, edit, delete), `v1.0` (Assignment 1),
  `v2.0` (Assignment 2).

## References

- SETU Mobile App Development 1 (2026), https://tutors.dev/course/mobile-app-dev-1-2026-setu
  - Topic 4 lab: Building a Simple Android CRUD App for PlacedMark.
  - Topic 5 lab: Refactoring the app with adapter.
  - Topic 6 lab: Refactoring the RecyclerView (delete confirmation dialog).
  - Topic 7 lab: Add an Image Picker and Validate Placemarks.
  - Topic 8 lab: Add Map support via OSM.
  - Topic 9 lab: Add JSON Persistence.
  - Topic 10 lab: Add a new Map List activity with ConstraintLayout.
- Android Developers, Common intents: Maps, https://developer.android.com/guide/components/intents-common#Maps
- Android Developers, Splash screens, https://developer.android.com/develop/ui/views/launch/splash-screen
- Android Developers, Implement dark theme, https://developer.android.com/develop/ui/views/theming/darktheme
- Material Components for Android, Date pickers, https://m3.material.io/components/date-pickers
- osmdroid, https://github.com/osmdroid/osmdroid
- Map data © OpenStreetMap contributors, https://www.openstreetmap.org/copyright


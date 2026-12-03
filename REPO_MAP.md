# MONOLITH — карта репозитория

Android HOME-лаунчер с каталогом приложений и поиском. Карта охватывает основные точки входа ветки `main`.

## Где искать по задаче

| Задача | С чего начать |
|---|---|
| Главный экран и состояние | [MainActivity.kt](app/src/main/java/dev/monolith/launcher/MainActivity.kt) → [LauncherViewModel.kt](app/src/main/java/dev/monolith/launcher/LauncherViewModel.kt) → [LauncherViewModelTest.kt](app/src/test/java/dev/monolith/launcher/LauncherViewModelTest.kt) |
| Каталог и поиск | [AppCatalog.kt](app/src/main/java/dev/monolith/launcher/data/AppCatalog.kt) → [SmartAppSearch.kt](app/src/main/java/dev/monolith/launcher/data/SmartAppSearch.kt) → [AdaptiveSearchSelection.kt](app/src/main/java/dev/monolith/launcher/data/AdaptiveSearchSelection.kt) → [AdaptiveSearchSelectionTest.kt](app/src/test/java/dev/monolith/launcher/data/AdaptiveSearchSelectionTest.kt) |
| Панель действий приложения | [LauncherActionShortcuts.kt](app/src/main/java/dev/monolith/launcher/ui/LauncherActionShortcuts.kt) → [AppShortcutCatalog.kt](app/src/main/java/dev/monolith/launcher/data/AppShortcutCatalog.kt) |
| Приёмка на устройстве | [DEVICE_ACCEPTANCE.md](docs/DEVICE_ACCEPTANCE.md) → [ROADMAP.md](docs/ROADMAP.md) → [SIGNING.md](docs/SIGNING.md) |

## Дерево ключевых файлов

- [.github/workflows/](.github/workflows)
- [app/src/](app/src)
  - [main/java/dev/monolith/launcher/](app/src/main/java/dev/monolith/launcher)
    - [data/](app/src/main/java/dev/monolith/launcher/data)
      - [AdaptiveSearchSelection.kt](app/src/main/java/dev/monolith/launcher/data/AdaptiveSearchSelection.kt)
      - [AppCatalog.kt](app/src/main/java/dev/monolith/launcher/data/AppCatalog.kt)
      - [AppShortcutCatalog.kt](app/src/main/java/dev/monolith/launcher/data/AppShortcutCatalog.kt)
      - [SmartAppSearch.kt](app/src/main/java/dev/monolith/launcher/data/SmartAppSearch.kt)
    - [LauncherViewModel.kt](app/src/main/java/dev/monolith/launcher/LauncherViewModel.kt)
    - [MainActivity.kt](app/src/main/java/dev/monolith/launcher/MainActivity.kt)
    - [ui/LauncherActionShortcuts.kt](app/src/main/java/dev/monolith/launcher/ui/LauncherActionShortcuts.kt)
  - [test/java/dev/monolith/launcher/](app/src/test/java/dev/monolith/launcher)
    - [data/AdaptiveSearchSelectionTest.kt](app/src/test/java/dev/monolith/launcher/data/AdaptiveSearchSelectionTest.kt)
    - [LauncherViewModelTest.kt](app/src/test/java/dev/monolith/launcher/LauncherViewModelTest.kt)
- [docs/](docs)
  - [DEVICE_ACCEPTANCE.md](docs/DEVICE_ACCEPTANCE.md)
  - [ROADMAP.md](docs/ROADMAP.md)
  - [SIGNING.md](docs/SIGNING.md)
- [README.md](README.md)

## Как продолжить работу

Чтобы посмотреть остальные отслеживаемые файлы выбранной части проекта, выполните из корня:

```sh
git ls-files -- app/src/main/java/dev/monolith/launcher
```

Структура сверена с коммитом `0b5f7bee3e12`. При продолжении в другой ревизии проверьте, какие пути добавились, исчезли или переехали:

```sh
git diff --name-status --diff-filter=ADR -M 0b5f7bee3e12 HEAD
```

При переносе указанного файла или появлении нового основного модуля обновите его маршрут в этой карте вместе с изменением.

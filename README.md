# 🌿 PhytoTick

<p align="center"><strong>Распознавай растения. Узнавай больше. Заботься правильно.</strong></p>

<p align="center">
  <img src="https://img.shields.io/badge/Android-10%2B-3DDC84?logo=android&logoColor=white">
  <img src="https://img.shields.io/badge/Kotlin-7F52FF?logo=kotlin&logoColor=white">
  <img src="https://img.shields.io/badge/Jetpack_Compose-4285F4?logo=jetpackcompose&logoColor=white">
  <img src="https://img.shields.io/badge/TypeScript-3178C6?logo=typescript&logoColor=white">
  <img src="https://img.shields.io/badge/Cloudflare-F38020?logo=cloudflare&logoColor=white">
  <img src="https://img.shields.io/badge/Firebase-FFCA28?logo=firebase&logoColor=black">
</p>
<p align="center">
  <img src="https://img.shields.io/github/v/release/zZeer0xxce/PhytoTick?color=8C9D76&label=Release">
  <img src="https://img.shields.io/github/downloads/zZeer0xxce/PhytoTick/total?color=4A6B41&label=Downloads">
  <img src="https://img.shields.io/github/actions/workflow/status/zZeer0xxce/PhytoTick/ci.yml?branch=main&label=CI%2FCD">
  <img src="https://img.shields.io/badge/Status-MVP-8C9D76">
</p>
<p align="center">
  <a href="https://phytotick.myfkalka.ru/">Сайт проекта</a> ·
  <a href="https://github.com/zZeer0xxce/PhytoTick/releases/latest">Скачать приложение</a> ·
  <a href="https://www.figma.com/design/1m9hiF0A1Krt1wWyPSJx74/Untitled?node-id=0-1&t=BqnVZAaEKAOIYbhL-1">Figma</a> ·
  <a href="docs/">Документация</a>
</p>

---

## О проекте

**PhytoTick** — мобильное Android-приложение для распознавания комнатных растений по фотографии, получения рекомендаций по уходу и ведения персональной коллекции растений. Проект начинался как учебная разработка и вырос в работающий MVP с мобильным клиентом, серверным API, базой данных и интеграцией внешних сервисов.

## Скачать приложение

<p align="center">
  <a href="https://github.com/zZeer0xxce/PhytoTick/releases/latest"><img src="https://img.shields.io/badge/Скачать_APK-PhytoTick-4A6B41?style=for-the-badge&logo=android&logoColor=white" alt="Скачать PhytoTick"></a>
</p>
<p align="center"><strong>PhytoTick v1.0.0 — первый публичный релиз</strong></p>
<p align="center">Отсканируйте QR-код камерой смартфона, чтобы перейти на страницу релиза.</p>
<p align="center">
  <a href="https://github.com/zZeer0xxce/PhytoTick/releases/tag/v1.0.0"><img src="docs/assets/phytotick-qr.png" width="280" alt="QR-код для скачивания PhytoTick"></a>
</p>
<p align="center"><a href="https://github.com/zZeer0xxce/PhytoTick/releases/tag/v1.0.0">Страница релиза v1.0.0</a></p>

### Системные требования

| Параметр | Требование |
|---|---|
| ОС | Android 10 или новее (API 29+) |
| Интернет | Авторизация и работа с API |
| Камера | Фотографирование растений |

### Установка

1. Перейдите на страницу релиза.
2. Скачайте APK из раздела Assets.
3. Откройте файл на Android-устройстве.
4. При необходимости разрешите установку из данного источника.
5. Установите и запустите PhytoTick.

APK подписан ключом разработчика. Самостоятельно развёртывать сервер для использования приложения не требуется.

## Содержание

- [Возможности](#возможности)
- [Скриншоты](#скриншоты)
- [Дизайн](#дизайн)
- [Технологии](#технологии)
- [Архитектура](#архитектура)
- [Серверная часть и API](#серверная-часть-и-api)
- [Внешние сервисы](#внешние-сервисы)
- [Безопасность](#безопасность)
- [Запуск проекта](#запуск-проекта)
- [Тестирование](#тестирование)
- [CI/CD](#cicd)
- [Структура репозитория](#структура-репозитория)
- [Документация](#документация)
- [История разработки](#история-разработки)
- [Планы развития](#планы-развития)

## Возможности

### 📷 Распознавание растений

- Фотографирование растений и выбор изображения из галереи.
- Распознавание видов через Pl@ntNet API.
- Отображение научных и распространённых названий.
- Получение дополнительной информации и добавление растения в коллекцию.

### 🪴 Персональная коллекция

- Добавление растений и сохранение фотографий.
- Просмотр информации о растениях.
- Взаимодействие с собственным API.
- Серверная поддержка записей и расписаний ухода.

### 💧 Рекомендации по уходу

Справочная информация через Perenual API: полив, освещение и условия содержания. Рекомендации и результаты распознавания могут содержать неточности.

### 🔐 Авторизация

- Firebase Authentication.
- Проверка Firebase ID token на сервере.
- Защищённое взаимодействие с API.

### 🌍 Локализация

- Частичная поддержка русского и английского языков.
- Перевод описаний через Google ML Kit после загрузки языковой модели.
- Сохранение оригинальных и научных названий растений.

## Скриншоты

Скриншоты актуальной версии будут добавлены при обновлении документации.

<!--
<p align="center">
  <img src="docs/screenshots/home.png" width="220" alt="Главная">
  <img src="docs/screenshots/collection.png" width="220" alt="Коллекция">
  <img src="docs/screenshots/recognition.png" width="220" alt="Распознавание">
</p>
<p align="center">
  <img src="docs/screenshots/result.png" width="220" alt="Результат">
  <img src="docs/screenshots/plant.png" width="220" alt="Карточка растения">
  <img src="docs/screenshots/settings.png" width="220" alt="Настройки">
</p>
-->

## Дизайн

Jetpack Compose и Material Design 3, природные зелёные оттенки и светлая и тёмная темы.

| Назначение | Светлая тема | Тёмная тема |
|---|---|---|
| Фон | `#FFFBF3` | `#1C2318` |
| Поверхность | `#FFFFFF` | `#243020` |
| Основной цвет | `#8C9D76` | `#3D5C33` |
| Акцент | `#4A6B41` | `#C3D6AA` |

<details>
<summary>Палитры дизайн-системы</summary>
<img src="docs/design/01_palette_light%201.png" alt="Светлая тема" width="100%">
<img src="docs/design/02_palette_dark%201.png" alt="Тёмная тема" width="100%">
</details>

В исходной дизайн-системе предусмотрены Nunito для заголовков и Inter для основного текста.

- [Макеты Figma](https://www.figma.com/design/1m9hiF0A1Krt1wWyPSJx74/Untitled?node-id=0-1&t=BqnVZAaEKAOIYbhL-1)
- [Интерактивный прототип](https://www.figma.com/proto/1m9hiF0A1Krt1wWyPSJx74/Untitled?node-id=108-1736&p=f&t=hAWLryB82nDkfg2x-0&scaling=scale-down&content-scaling=fixed&page-id=91%3A3&starting-point-node-id=108%3A1736&show-proto-sidebar=1)
- [Дизайн-система](docs/05-design-system.docx)
- [Карта навигации](diagrams/navigation_map.png)

## Технологии

| Область | Android |
|---|---|
| Язык и UI | Kotlin, Jetpack Compose, Material 3 |
| Архитектура | Clean Architecture, MVVM |
| DI | Dagger Hilt |
| Навигация | Navigation Compose |
| Асинхронность | Coroutines, Flow |
| Сеть | Retrofit, OkHttp |
| JSON | Gson, Kotlin Serialization |
| Хранение | Room, DataStore |
| Камера | CameraX |
| Авторизация | Firebase Authentication |
| Перевод | Google ML Kit |
| Сборка | Gradle Kotlin DSL, KSP, Ktlint |
| SDK | min 29, target 37, compile 37 |

| Область | Backend |
|---|---|
| Язык и фреймворк | TypeScript, Hono |
| Платформа | Cloudflare Workers |
| База данных | Cloudflare D1 (SQLite) |
| Авторизация | Firebase ID Token |
| Развёртывание | Wrangler |
| Тестирование | Vitest, Postman |
| CI/CD | GitHub Actions |

## Архитектура

- **Presentation** — Compose, ViewModel и состояния интерфейса.
- **Domain** — бизнес-логика и модели.
- **Data** — репозитории, сеть и локальное хранение.

```mermaid
flowchart TD
    U["Пользователь"] --> A["Android / Compose"]
    A --> V["ViewModel"]
    V --> R["Repositories"]
    R --> L["Room / DataStore"]
    R --> API["Retrofit / OkHttp"]
    A --> ML["Google ML Kit"]
    A --> F["Firebase Authentication"]
    F -. ID Token .-> API
    API --> W["Cloudflare Worker / Hono"]
    W --> D["Cloudflare D1"]
    W --> P["Pl@ntNet API"]
    W --> PE["Perenual API"]
```

<details>
<summary>Диаграмма компонентов</summary>
<img src="diagrams/diagram-components.drawio.png" alt="Диаграмма компонентов" width="100%">
</details>

## Серверная часть и API

Production API: `https://server.butrinovila.workers.dev/`

[Проверить состояние API](https://server.butrinovila.workers.dev/health)

| Маршрут | Назначение |
|---|---|
| `/health` | Проверка состояния сервера |
| `/api/v1/auth` | Авторизация |
| `/api/v1/users` | Пользователи |
| `/api/v1/plants` | Растения |
| `/api/v1/care-records` | Записи ухода |
| `/api/v1/plants/:plantId/schedule` | Расписание ухода |

Защищённые маршруты используют заголовок:

```http
Authorization: Bearer <firebase_id_token>
```

## Внешние сервисы

| Сервис | Назначение |
|---|---|
| [Pl@ntNet](https://plantnet.org/) | Распознавание растений |
| [Perenual](https://perenual.com/) | Справочная информация и уход |
| [Firebase](https://firebase.google.com/docs/auth) | Аутентификация |
| [Google ML Kit](https://developers.google.com/ml-kit/language/translation) | Перевод |
| [Cloudflare Workers](https://developers.cloudflare.com/workers/) | Серверная логика |
| [Cloudflare D1](https://developers.cloudflare.com/d1/) | Хранение данных |

## Безопасность

- HTTPS и проверка Firebase ID token на сервере.
- Валидация запросов и защита авторизованных маршрутов.
- Ключи внешних API хранятся в Cloudflare Secrets, а не в APK.
- GitHub Actions Secrets используются для развёртывания.
- Release APK подписан ключом разработчика.
- Файлы `.dev.vars`, ключи подписи и пароли не должны попадать в Git.

## Запуск проекта

```bash
git clone https://github.com/zZeer0xxce/PhytoTick.git
cd PhytoTick
```

### Android

1. Откройте `android/` в Android Studio.
2. Установите Android SDK 37 и совместимый с AGP JDK.
3. Настройте Firebase Authentication и добавьте `android/app/google-services.json`.
4. Выполните синхронизацию Gradle и запустите приложение на устройстве с API 29+.

При использовании собственного Firebase-проекта согласуйте его настройки с backend. Адрес сервера задаётся через `BuildConfig.BASE_URL` в `android/app/build.gradle.kts`.

Сборка Debug APK (PowerShell):

```powershell
cd android
.\gradlew.bat assembleDebug
```

Linux/macOS: `./gradlew assembleDebug`.

Результат: `android/app/build/outputs/apk/debug/app-debug.apk`.

### Backend

Требуются Node.js, npm, Wrangler, Cloudflare и Firebase.

```bash
cd server
npm ci
```

Настройте D1, Firebase и секреты внешних сервисов. Для локальной разработки используйте `server/.dev.vars` (не добавляйте его в Git).

```bash
npx wrangler d1 migrations apply <DATABASE_NAME> --local
npm run dev
```

Имя базы определяется конфигурацией Wrangler.

### Release APK

Android Studio → Build → Generate Signed App Bundle or APK → APK → release.

Для обновлений используйте тот же ключ подписи. В v1.0.0 минификация R8 отключена. APK публикуется в GitHub Releases, а не в истории Git.

## Тестирование

Ранее зафиксированные результаты серверного тестирования:

| Инструмент | Успешно | Ошибки |
|---|---:|---:|
| Vitest | 53 | 0 |
| Postman | 46 | 0 |

Это результаты этапа тестирования backend, а не новый прогон для v1.0.0.

```bash
cd server
npm test -- --run
```

[Документация тестирования](docs/11-server-testing.docx)

Android (PowerShell из каталога `android/`):

```powershell
.\gradlew.bat testDebugUnitTest
.\gradlew.bat connectedDebugAndroidTest
.\gradlew.bat ktlintCheck
```

Перед публикацией Release APK выполнена ручная проверка приложения.

## CI/CD

[GitHub Actions workflow](.github/workflows/ci.yml) предусматривает автоматическое тестирование backend и развёртывание Cloudflare Worker после успешных проверок при push в `main`.

```mermaid
flowchart LR
    A[Push / PR] --> B[Установка зависимостей]
    B --> C[Vitest]
    C --> D{Тесты пройдены?}
    D -->|Нет| E[Ошибка CI]
    D -->|Да| F{Push в main?}
    F -->|Да| G[Deploy Cloudflare Worker]
    F -->|Нет| H[Проверка завершена]
```

Автоматическая сборка подписанного Android APK по тегу запланирована на будущие версии.

## Структура репозитория

```text
PhytoTick/
├── .github/workflows/
├── android/
├── server/
├── docs/
│   ├── assets/
│   │   └── phytotick-qr.png
│   └── design/
├── diagrams/
├── CHANGELOG.md
└── README.md
```

## Документация

| Документ | Описание |
|---|---|
| [01-idea.docx](docs/01-idea.docx) | Идея проекта |
| [02-tz.docx](docs/02-tz.docx) | Техническое задание |
| [03-stack.docx](docs/03-stack.docx) | Технологический стек |
| [04-architecture.docx](docs/04-architecture.docx) | Архитектура |
| [05-design-system.docx](docs/05-design-system.docx) | Дизайн-система |
| [11-server-testing.docx](docs/11-server-testing.docx) | Тестирование backend |

- [Диаграмма компонентов — Draw.io](diagrams/diagram-components.drawio)
- [Диаграмма компонентов — PNG](diagrams/diagram-components.drawio.png)
- [Карта навигации](diagrams/navigation_map.png)

## История разработки

| Этап | Статус |
|---|---|
| Идея и техническое задание | Завершён |
| Архитектура и дизайн | Завершён |
| Backend и API | Реализован |
| Android MVP | Реализован |
| Тестирование | Продолжается |
| [v1.0.0 — первый публичный релиз](https://github.com/zZeer0xxce/PhytoTick/releases/tag/v1.0.0) | Опубликован |

История изменений: [CHANGELOG.md](CHANGELOG.md).

## Планы развития

- [x] Android MVP, распознавание и коллекция растений.
- [x] Интеграция ML Kit и собственная иконка.
- [x] Подписанный APK и GitHub Release.
- [x] QR-код на страницу релиза.
- [ ] Полная локализация и улучшение перевода.
- [ ] Расширение возможностей ухода и напоминаний.
- [ ] Улучшение offline-режима и производительности.
- [ ] Настройка R8.
- [ ] Расширение тестового покрытия.
- [ ] Автоматическая сборка и публикация APK по тегам.

---

<p align="center"><strong>🌿 PhytoTick — Grow smarter. Care better.</strong></p>
<p align="center"><a href="https://phytotick.myfkalka.ru/">Сайт проекта</a> · <a href="https://github.com/zZeer0xxce/PhytoTick/releases/latest">Скачать приложение</a></p>

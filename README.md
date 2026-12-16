# ServManager — мобильный клиент для мониторинга и управления серверами

**ServManager** — Android-приложение для удалённого мониторинга серверной инфраструктуры (Linux / Windows), контроля критических метрик (CPU, RAM, Disk, Uptime), обработки инцидентов и безопасного выполнения shell-команд через защищённую очередь с биометрическим подтверждением.

---

## Скачать релиз (APK)

* **Актуальная версия:** `v1.0` (подписанный Release APK с минификацией R8)
* **Прямая ссылка на скачивание:** [ServManager-v1.0.apk](https://github.com/fear67/ServManager/releases/download/v1.0-rc/ServManager.apk) 
* **QR-код для установки на смартфон:** `docs/apk-qr.png`

---

## Ключевой функционал

1. **Безопасная аутентификация и контроль доступа:**
   * Вход по email и паролю через Supabase Auth с автоматическим обновлением истекших JWT-токенов (`TokenAuthenticator`).
   * Двухфакторная аутентификация (TOTP / Google Authenticator / Яндекс Ключ) при входе и привязке в настройках.
   * Биометрическая блокировка входа и подтверждение критических операций (перезагрузка, выключение, отправка команд в терминал) через `BiometricAuthenticator`.
2. **Управление парком серверов и группами:**
   * Регистрация серверов (Linux / Windows) с автоматической генерацией уникального токена агента и готовой команды развёртывания.
   * Группировка серверов по окружениям/командам, поиск по имени и IP-адресу.
   * Офлайн-доступность по стратегии **Cache-First** (локальная БД Room с автоматической синхронизацией и удалением устаревших записей).
3. **Мониторинг телеметрии и управление инцидентами:**
   * Отслеживание CPU, RAM, Disk (ГБ и %), Uptime и статуса связи в реальном времени.
   * Автоматическое определение потери связи (`Offline`) при превышении настраиваемого `heartbeat_timeout`.
   * Фиксация инцидентов при превышении порогов с гистерезисом 5%, защита от дублирования алертов и автозакрытие (`resolved`) при нормализации нагрузки.
4. **Защищённый терминал и управление питанием:**
   * Последовательное выполнение команд через очередь (`Commands_queue`) без необходимости открывать SSH-порты наружу.
   * Валидация команд (`TerminalCommandValidator`) с блокировкой деструктивных шаблонов и инъекций.
   * Кроссплатформенное управление питанием (`Reboot` / `Power Off`) с учётом ОС сервера.
5. **Локализация и темы оформления:**
   * Поддержка светлой и тёмной темы (`ServManagerTheme`).
   * Мгновенное переключение языка интерфейса (`System` / `English` / `Русский`).

---

## Скриншоты приложения

| Список серверов | Обзор сервера и телеметрия | Защищённый терминал |
| :---: | :---: | :---: |
| ![Servers](docs/screeshots/servers.jpg) | ![Overview](docs/screeshots/overview.jpg) | ![Terminal](docs/screeshots/terminal.jpg) |

---

## Технологический стек и архитектура

* **Язык:** Kotlin 2.x, Coroutines, Flow
* **UI:** Jetpack Compose, Material 3, Navigation Compose
* **Архитектура:** Clean Architecture (`domain`, `data`, `presentation`, `di`) + MVI (`UiState`, `Intent`, `Effect`)
* **DI:** Hilt (Dagger)
* **Сеть и BaaS:** Retrofit 2, OkHttp 4 (`AuthInterceptor`, `TokenAuthenticator`), Kotlinx Serialization, Supabase (PostgreSQL, Auth MFA, PostgREST, RLS)
* **Локальное хранилище:** Room (кэширование серверов, логов, инцидентов, команд и профиля), `SharedPreferences` (`SessionStorage`)
* **Аппаратный слой:** AndroidX Biometric (`BiometricAuthenticator` в `domain/hardware` → `BiometricAuthenticatorImpl` в `data/hardware`)
* **Агент мониторинга:** Python 3 (`psutil`, `requests`) для Linux и Windows
* **Тестирование:** JUnit 4, MockK, Turbine, `kotlinx-coroutines-test` (45 Unit-тестов), Compose UI Test (9 UI-тестов), отчет покрытия JaCoCo (`domain.usecase` — 90%, `data.local.mappers` — 98%)

---

## Инструкция по запуску

### 1. Android-приложение
1. Клонируйте репозиторий:
   ```bash
   git clone https://github.com/fear67/ServManager.git
   cd MobileAppServManager
   ```
2. Откройте проект в **Android Studio** (JDK 17, Gradle 9.x).
3. Выполните синхронизацию Gradle и запустите конфигурацию `app` на устройстве/эмуляторе (Android 7.0+ / API 24+) или установите готовый `ServManager.apk`.

### 2. Серверный агент мониторинга (`servmanager_agent.py`)

Зарегистрируйте сервер в приложении **ServManager**, скопируйте его `ID` и `Token` (или готовую команду из карточки настроек сервера) и выполните шаги ниже на целевом сервере.

#### Установка на Linux (Ubuntu / Debian)
1. Установите зависимости Python и разрешите выполнение системных команд без запроса пароля:
   ```bash
   sudo apt update
   sudo apt install -y python3-venv python3-pip
   echo "\$USER ALL=(ALL) NOPASSWD: ALL" | sudo tee /etc/sudoers.d/servmanager
   sudo chmod 0440 /etc/sudoers.d/servmanager
   ```
2. Создайте директорию, скачайте скрипт из репозитория и установите библиотеки:
   ```bash
   mkdir -p ~/servmanager && cd ~/servmanager
   curl -fsSL "https://githubusercontent.com<USER>/<REPO>/main/servmanager_agent.py" -o servmanager_agent.py
   python3 -m venv venv
   ./venv/bin/pip install requests psutil
   ```
3. Запустите агент в фоновом режиме (или настройте службу `systemd` для автозапуска после перезагрузки):
   ```bash
   nohup ./venv/bin/python servmanager_agent.py --id <SERVER_UUID> --token <SERVER_TOKEN> > agent.log 2>&1 &
   ```

#### Установка на Windows
1. Создайте рабочую директорию и скачайте скрипт из репозитория:
   ```cmd
   mkdir C:\ServManager
   cd /d C:\ServManager
   curl -L "https://githubusercontent.com<USER>/<REPO>/main/servmanager_agent.py" -o servmanager_agent.py
   ```
2. Установите зависимости и запустите агент:
   ```cmd
   pip install requests psutil
   python servmanager_agent.py --id <SERVER_UUID> --token <SERVER_TOKEN>
   ```

---

## Запуск тестов и отчёта покрытия

* **Модульные тесты (45 тестов):**
  ```bash
  ./gradlew testDebugUnitTest
  ```
* **UI-тесты Jetpack Compose (9 экранов):**
  ```bash
  ./gradlew connectedDebugAndroidTest
  ```
* **Отчёт покрытия кода:**
  ```bash
  ./gradlew createDebugUnitTestCoverageReport
  ```
  HTML-отчёт доступен в `docs/index.html` и `app/build/reports/coverage/test/debug/index.html`.

---

## Документация проекта (`docs/`)

* [Концепция проекта](docs/01-Idea.docx)
* [Техническое задание и пользовательские сценарии](docs/02-tz.docx)
* [Обоснование технологического стека](docs/03-stack.docx)
* [Архитектура приложения и схема БД](docs/04-architecture.docx)
* [Дизайн-система и макеты](docs/design/)
* [Спецификация серверной части и API](docs/06-backend.docx)
* [Тестирование серверного агента](docs/07-server-testing.docx)
* [Тест-план, тест-кейсы и баг-репорты приложения](docs/08-app-testing.docx)
* [HTML-отчёт покрытия кода тестами](docs/index.html)
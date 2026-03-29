# kulsinbai-media-bot

Telegram-бот для управленческой и маркетинговой аналитики. Подключается к ClickHouse, читает данные из amoCRM (загруженные отдельным Python ETL) и отправляет готовые отчёты в Telegram.

---

## Краткое описание

Бот не выполняет загрузку данных сам — он только **читает уже подготовленные данные** из ClickHouse. Выгрузка и трансформация данных из amoCRM выполняется отдельным Python ETL-процессом. Бот формирует отчёты по двум воронкам (Детейлинг и Мойка), считает обращения, продажи, отказы и причины отказов, форматирует результат и отправляет его в чат по команде пользователя.

---

## Возможности бота

- **Старт и справка:** `/start`, `/help`
- **Отчёты по периодам (реальные данные из ClickHouse):**
  - `/today` — за вчера
  - `/week` — за текущую неделю (понедельник → вчера)
  - `/prevweek` — за предыдущую неделю (пн–вс)
  - `/month` — за текущий месяц (1-е число → вчера)
  - `/prevmonth` — за предыдущий месяц (полный календарный месяц)

По каждой воронке выводятся: обращения по источникам, продажи (успешные/отказы), потенциально недополученная выручка, причины отказов. В конце — сводный итог по всем воронкам.

---

## Технологии

| Технология        | Назначение                    |
|-------------------|-------------------------------|
| Java 21           | Язык и платформа              |
| Spring Boot 3.3   | Каркас приложения             |
| Maven             | Сборка и зависимости          |
| Telegram Bot API  | Общение с пользователем (Long Polling) |
| ClickHouse        | Хранилище отчётных данных     |
| JDBC (clickhouse-jdbc) | Доступ к ClickHouse     |

---

## Архитектура проекта

- **Тонкий слой Telegram:** `KulsinbaiTelegramBot` только принимает обновления и передаёт их в `CommandService`. Бизнес-логики в боте нет.
- **Маршрутизация команд:** `CommandService` разбирает текст сообщения, определяет команду и вызывает `ReportService.getReport(ReportType)`.
- **Логика отчётов:** `ReportService` определяет период через `ReportPeriodService`, запрашивает данные из `ReportRepository` по каждой воронке, собирает текст отчёта и возвращает его. Общий метод `buildFullReport(start, end)` используется для всех типов отчётов с реальными данными.
- **Расчёт периодов:** `ReportPeriodService` по типу отчёта и опорной дате (вчера) считает `startDate` и `endDate` в timezone Asia/Yekaterinburg.
- **Данные:** `ReportRepository` (реализация `ClickHouseReportRepository`) выполняет SQL к таблицам `default_db.leads_fact` и `default_db.loss_reasons_dim_v2`. Все даты в запросах фильтруются по переданному диапазону и таймзоне.
- **Конфигурация:** `ReportAppProperties` — clientId, timezone, список воронок (pipelineId → название), параметры подключения к ClickHouse. Секреты задаются через переменные окружения или локальный конфиг, в репозиторий не коммитятся.

---

## Структура проекта

```
kulsinbai-media-bot/
├── src/
│   ├── main/
│   │   ├── java/ru/kulsinbai/bot/
│   │   │   ├── KulsinbaiMediaBotApplication.java   # Точка входа
│   │   │   ├── config/                             # Конфигурация
│   │   │   │   ├── ClickHouseConfig.java
│   │   │   │   ├── ReportAppProperties.java
│   │   │   │   ├── StartupLogConfig.java
│   │   │   │   └── TelegramConfig.java
│   │   │   ├── dto/                                # DTO ответов и отчётов
│   │   │   ├── model/                              # ReportType, ReportPeriod
│   │   │   ├── repository/                         # Доступ к ClickHouse
│   │   │   ├── service/                            # CommandService, ReportService, ReportPeriodService
│   │   │   ├── telegram/                          # KulsinbaiTelegramBot
│   │   │   └── util/                              # ReportFormatUtils
│   │   └── resources/
│   │       └── application.yml
│   └── test/
│       └── java/ru/kulsinbai/bot/
│           ├── service/ReportPeriodServiceTest.java
│           └── util/ReportFormatUtilsTest.java
├── pom.xml
├── mvnw, mvnw.cmd
└── README.md
```

---

## Требования для запуска

- **Java 21** (OpenJDK или Oracle JDK)
- **Maven 3.6+** (или встроенный Maven Wrapper `./mvnw` / `mvnw.cmd`)
- **Токен Telegram-бота** — получить у [@BotFather](https://t.me/botfather) (`/newbot`)
- **Доступ к ClickHouse** — хост, порт, база, пользователь и пароль (данные уже должны быть загружены Python ETL в таблицы `leads_fact` и `loss_reasons_dim_v2`)

---

## Конфигурация

### application.yml

В репозитории лежит базовый `application.yml` с нейтральными значениями или плейсхолдерами. Секреты и адреса окружения **не должны** попадать в Git.

Основные секции:

```yaml
# Spring Boot
spring.main.banner-mode: off

# Логирование
logging.pattern.console: "%d{HH:mm:ss} [%level] %logger{36} - %msg%n"
logging.level.com.clickhouse: ERROR

# Telegram Bot (значения лучше задать через переменные или application-local.yml)
bot:
  token: ${TELEGRAM_BOT_TOKEN:}
  name: ${TELEGRAM_BOT_NAME:kulsinbai_media_bot}

# Приложение и ClickHouse
app:
  client-id: ${APP_CLIENT_ID:}
  timezone: Asia/Yekaterinburg
  pipelines:
    9524230: Детейлинг
    10636486: Мойка
  clickhouse:
    host: ${CLICKHOUSE_HOST:localhost}
    port: ${CLICKHOUSE_PORT:8123}
    database: ${CLICKHOUSE_DATABASE:default_db}
    username: ${CLICKHOUSE_USERNAME:}
    password: ${CLICKHOUSE_PASSWORD:}
```

### application-local.yml (локальные секреты)

Рекомендуется хранить реальные токены и пароли в отдельном файле, который **не коммитится** в Git. Пример шаблона — `application-local.example.yml` (см. ниже). Скопируйте его в `application-local.yml`, подставьте свои значения. Spring Boot подхватит `application-local.yml` автоматически, если он лежит рядом с `application.yml`.

### application-local.example.yml

Создайте файл `src/main/resources/application-local.example.yml` как образец для разработчиков:

```yaml
# Скопируйте в application-local.yml и заполните значения.
# application-local.yml не коммитится в Git.

bot:
  token: "ВАШ_ТОКЕН_ОТ_BOTFATHER"
  name: kulsinbai_media_bot

app:
  client-id: "1"
  clickhouse:
    host: "your-clickhouse-host"
    port: 8123
    database: "default_db"
    username: "user"
    password: "your-password"
```

### Безопасное хранение секретов

- **Не коммитить** в репозиторий: `application-local.yml`, любые файлы с реальными токенами и паролями.
- Добавить в `.gitignore`: `application-local.yml` (см. раздел «Что не хранится в Git»).
- В CI/CD использовать переменные окружения или секреты пайплайна вместо файлов с паролями.
- В `application.yml` в репозитории использовать плейсхолдеры или переменные: `${TELEGRAM_BOT_TOKEN}`, `${CLICKHOUSE_PASSWORD}` и т.д.

---

## Запуск проекта локально

### Windows (PowerShell или cmd)

```cmd
.\mvnw.cmd spring-boot:run
```

С профилем и переопределением конфига:

```cmd
.\mvnw.cmd spring-boot:run -Dspring-boot.run.profiles=local
```

### macOS / Linux

```bash
./mvnw spring-boot:run
```

Сборка JAR без запуска:

```bash
./mvnw clean package -DskipTests
java -jar target/kulsinbai-media-bot-0.0.1-SNAPSHOT.jar
```

Переменные окружения можно задать перед запуском:

```bash
export TELEGRAM_BOT_TOKEN=your-token
export CLICKHOUSE_HOST=your-host
export CLICKHOUSE_PASSWORD=your-password
./mvnw spring-boot:run
```

---

## Список Telegram-команд

| Команда     | Описание |
|------------|----------|
| `/start`   | Запуск бота, приветствие |
| `/help`    | Список доступных команд |
| `/today`   | Отчёт за вчера (один день) |
| `/week`    | Отчёт за текущую неделю (пн → вчера) |
| `/prevweek`| Отчёт за предыдущую неделю (пн–вс) |
| `/month`   | Отчёт за текущий месяц (1-е число → вчера) |
| `/prevmonth` | Отчёт за предыдущий месяц (полный месяц) |

---

## Логика периодов отчётов

Опорная дата для расчёта периодов — **вчера** (`LocalDate.now().minusDays(1)`), чтобы не включать неполный текущий день.

| Тип        | startDate | endDate | Пример (если вчера 06.03.2026) |
|------------|-----------|---------|----------------------------------|
| YESTERDAY  | вчера     | вчера   | 06.03.2026 |
| WEEK       | понедельник недели вчера | вчера | 02.03 – 06.03 |
| PREV_WEEK  | пн пред. недели | вс пред. недели | 24.02 – 02.03 |
| MONTH      | 1-е число месяца вчера | вчера | 01.03 – 06.03 |
| PREV_MONTH | 1-е число пред. месяца | последний день пред. месяца | 01.02 – 28.02 |

Неделя считается понедельник–воскресенье. Везде используется таймзона **Asia/Yekaterinburg** в запросах к ClickHouse.

---

## Источник данных и связь с Python ETL

- **ClickHouse** — единственный источник данных для бота. Таблицы: `default_db.leads_fact`, `default_db.loss_reasons_dim_v2`.
- **Python ETL** — отдельный процесс (вне этого репозитория): выгружает данные из amoCRM, преобразует и загружает в ClickHouse. Бот **не выполняет** выгрузку или загрузку; он только **читает** уже подготовленные данные.
- В `leads_fact`: обращения по `created_at`, сделки по `closed_at`, статусы (142 — успех, 143 — отказ), источники, суммы, причины отказов. Справочник причин — в `loss_reasons_dim_v2`.
- Отчёты строятся по воронкам из конфига: `9524230` (Детейлинг), `10636486` (Мойка).

---

## Что не хранится в Git

- Файл с локальными секретами: `application-local.yml`
- Реальные значения: токен бота, пароль ClickHouse, учётные данные БД
- Сборка и кэши: каталог `target/`, артефакты IDE (`.idea`, `.iml` и т.п.) — см. текущий `.gitignore`

Рекомендуемое дополнение в **.gitignore**:

```gitignore
# Локальные секреты (не коммитить)
application-local.yml
**/application-local.yml
```

---

## Возможные дальнейшие доработки

- Добавление новых воронок или периодов через конфиг без изменения кода.
- Кэширование отчётов на короткий интервал для снижения нагрузки на ClickHouse.
- Ограничение доступа к боту по списку разрешённых `chat_id`.
- Метрики и health-check для мониторинга (Spring Boot Actuator).
- Переход на webhook вместо Long Polling при деплое за балансировщиком.

---

## Примечания по безопасности

- Токен бота и учётные данные ClickHouse — конфиденциальные данные. Храните их только в переменных окружения или в неподключаемом к Git файле (`application-local.yml`).
- Не логируйте токены и пароли; в коде не должно быть хардкода секретов.
- Доступ к ClickHouse желательно ограничить по сети (firewall, приватная сеть) и использовать отдельного пользователя с минимальными правами только на нужные таблицы.
- При деплое используйте секреты вашей CI/CD или облачного провайдера вместо файлов в репозитории.

---

## Лицензия и контакты

Проект предназначен для внутренней аналитики. По вопросам доработок и развёртывания обращайтесь к команде проекта.

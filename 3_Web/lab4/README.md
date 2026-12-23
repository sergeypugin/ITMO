# Лабораторная работа №4 | Веб-программирование

- Студент: Пугин Сергей Евгеньевич
- Группа: P3219
- Вариант: 8679
- Публичная страница-переход: https://se.ifmo.ru/~s365809/web/lab4/

## О проекте

Сценарий тот же, что и в ЛР3 -- веб-приложение проверки попадания точки в область, -- но на этот раз на Spring Web MVC: вместо сервлетов и JSP -- контроллеры с аннотациями `@Controller`, шаблоны Thymeleaf и конфигурация через Java-классы (`WebConfig`, `AppInitializer`) без `web.xml`.

Приложение состоит из двух страниц:

- `/workspace` -- форма с точкой (`X`, `Y`, `R`), график на canvas и таблица результатов; проверка уходит AJAX-запросом `POST /check` и возвращается JSON-ом, страница не перезагружается
- `/stats` -- счётчики (всего проверок, попаданий, промахов) и дата последней очистки, кнопка очистки с модальным окном подтверждения

Главное отличие от ЛР3 -- хранение результатов. `ResultsStore` помечен `@ApplicationScope`, то есть живёт в `ServletContext` и общий для всех пользователей и сессий: счётчики в статистике считаются по всем, кто когда-либо проверял точки с момента запуска приложения. Внутри -- `CopyOnWriteArrayList` (вместимость 1000 последних результатов) и `LongAdder` для счётчиков, так что store безопасен при параллельных запросах.

Общие стили, шрифты, валидация, каркас отрисовки графика и всплывающие уведомления находятся в `3_Web/common/`; фигуру конкретного варианта рисует локальный `js/shape.js`. Maven включает общие файлы в WAR при сборке.

Формат ответа `POST /check`: контроллер отдаёт уже готовые строковые представления (например, `executionTimeMsText`), а шаблон просто выводит их. Так форматирование, включая русскую десятичную запятую, гарантированно одинаковое и в таблице, отрендеренной сервером, и в строках, которые `app.js` добавляет из JSON.

### Тесты

Впервые в лабах появилась серверная часть с юнит- и интеграционными тестами -- 15 штук, запускаются обычным `mvn test`:

- `AreaCheckerTest` -- проверка формулы варианта 8679 на границах областей
- `WorkspaceSmokeTest` -- редирект с `/`, рендер страницы, попадание/промах через `POST /check`, ответы 400 на мусорные параметры, дробный R, выход за диапазоны X и Y и на отсутствующий параметр, сохранение в хранилище
- `StatsSmokeTest` -- корректность счётчиков и очистка

Тесты используют `MockMvc` из `spring-test`: контроллеры вызываются без запуска настоящего сервера, поэтому всё работает даже локально (подробности про JDK ниже). Тестовые зависимости объявлены со `<scope>test</scope>` и в итоговый WAR не попадают.

Порт `20716` закрыт снаружи, поэтому приложение доступно по адресу `http://localhost:20716/lab4/` после команды `ssh -p 2222 -L 20716:localhost:20716 s365809@helios.cs.ifmo.ru`.

> [!note]
>
> ЛР3 и ЛР4 живут на одном WildFly и отличаются контекстами: `/lab3/` и `/lab4/`. Отдельный HTTP-порт поднимать не нужно.
>
> Ещё нюанс: локальный WildFly с JDK 25 не запускается (JEP 486 запрещает `Policy.setPolicy`), поэтому локально ограничиваемся `mvn test`, а полноценный прогон -- на Helios, где в `standalone.conf` прописан JDK 21.

## Поток приложения

Страница workspace рендерится Thymeleaf'ом, а проверка точки уходит отдельным AJAX-запросом и обновляет таблицу и график без перезагрузки страницы:
```mermaid
graph TD
    Browser[Браузер] -->|GET /| Home[HomeController]
    Home -->|redirect| Workspace[GET /workspace]
    Workspace -->|CheckController + Thymeleaf| Page[workspace.html: форма, график, таблица]
    Page -->|POST /check: fetch| Check[CheckController]
    Check -->|валидация: 400 при мусоре| Check
    Check -->|проверка| Service[AreaChecker]
    Check -->|сохранить результат| Store[ResultsStore в application scope]
    Check -->|JSON PointView| Js[app.js: таблица и график]
    Browser -->|GET /stats| Stats[StatsController]
    Stats -->|счётчики из ResultsStore| StatsPage[stats.html]
    StatsPage -->|POST /stats/clear| Stats
```

После проверки `app.js` добавляет строку в таблицу, перерисовывает точку на графике и подставляет последние `X`, `Y`, `R` в форму. История проверок и счётчики статистики общие для всех пользователей, потому что хранилище одно на приложение.

## Сборка

Нужны JDK 21 или новее и Maven 3.8.4 или новее. Приложение рассчитано на WildFly 42.0.0.Final с Jakarta EE 11 web-профилем: API сервлетов предоставляется сервером, Spring Web MVC 6.2 и Thymeleaf 3.1 кладутся в WAR из Maven. Ограничение памяти Maven задано в `.mvn/jvm.config`, переменные окружения не требуются. Из корня репозитория:

```bash
cd 3_Web/lab4
mvn test
mvn clean package
```

Результат: `target/lab4.war`. Деплой и проверка описаны в [DEPLOY.md](DEPLOY.md).

## Структура

```text
lab4/
├── README.md
├── DEPLOY.md
├── LMS.md
├── hm_images_LMS_md/
├── pom.xml
├── .mvn/jvm.config
└── src/
    ├── main/
    │   ├── java/app/
    │   │   ├── config/WebConfig.java
    │   │   ├── init/AppInitializer.java
    │   │   ├── controller/
    │   │   │   ├── HomeController.java
    │   │   │   ├── CheckController.java
    │   │   │   └── StatsController.java
    │   │   ├── model/
    │   │   │   ├── PointResult.java
    │   │   │   └── PointView.java
    │   │   ├── service/AreaChecker.java
    │   │   └── store/ResultsStore.java
    │   └── webapp/
    │       ├── WEB-INF/views/
    │       │   ├── workspace.html
    │       │   ├── stats.html
    │       │   └── components/
    │       │       ├── head.html
    │       │       └── header.html
    │       ├── css/lab4.css
    │       └── js/
    │           ├── app.js
    │           ├── shape.js
    │           └── stats.js
    ├── redirect/
    │   ├── index.html
    │   └── js/copy.js
    └── test/java/app/
        ├── AreaCheckerTest.java
        ├── WorkspaceSmokeTest.java
        └── StatsSmokeTest.java
```

Развёртывание страницы-перехода не требует отдельной сборки: URL приложения уже указан в `src/redirect/index.html`, поэтому файл можно сразу копировать на `se.ifmo.ru`:
```bash
scp -P 2222 -r 3_Web/common/. s365809@helios.cs.ifmo.ru:public_html/web/common/
scp -P 2222 3_Web/lab4/src/redirect/index.html s365809@helios.cs.ifmo.ru:public_html/web/lab4/index.html
```

Сборка WAR также добавляет `common/` из `3_Web/common/`; каталог `target/` создаётся Maven и в исходную структуру не входит.

Но прежде всего в гайде должно быть объяснения того, что такое рефлексия, ибо при объяснении чуть ли не каждого второго механизма спринг вылетает это непонятное слово



## Блок 1. Spring Core (Ядро и магия под капотом) — 8 вопросов

### 1. Spring Framework. Отличия от Jakarta EE

Разница проста: всё дело в модели программирования: по спецификации Jakarta EE каждый класс наш наследовался от какого-то другого и в конечном итоге должен был наследоваться от какого-то класса Jakarta EE. Spring же предоставляет IoC и сам берёт на себя задачи по созданию и управлению объектами, предоставляя нам возможность не наследоваться вообще от какого-либо класса

### 2. Spring Core. CDI и IoC

IoC - Inversion of Control, т.е. контроль над созданием и управлением объектами передаётся контейнеру. Как уже было сказано, в этом ключевое отличие то Jakarta EE

DI - Dependency Injection, т.е. внедрение зависимостей самим контейнером Spring. Существует три вида:
- Constructor DI (Предпочитаемее, ибо поля можно сделать final)
- Setter DI (для необязательных зависимостей вместе с `@Autowired`, чтобы не создавать лишний раз объекты)
- Field DI (прячет зависимости: плохая практика, но пойдёт для тестов)

CDI - Context Dependency Injection, т.е. создание зависимостей с учётом контекста (речь идёт о Scope, т.е. объекты создаются на конкретный период: `protoype` -> на каждое обращение, `ApplicationScope` -> на каждый запуск приложения и т.д.)

### 3. Spring Core. `ApplicationContext`

ApplicationContext -- это как раз и есть реализация IoC-контейнером, наследующийся от `BeanFactory`, предоставляющий:
- раннюю инициализацию синглтонов
- AOP через проксирование
- событийную модель
- многое-многое другое

### 4. Spring Core. Настройка сканирования и конфигурация

Вопрос попонятнее: "Способы создания бинов". Ответ (по таймлайну):
- XML-описание
- Java Config:
  - `@Bean` (для классов, существующих не в коде, а в `jar`-архивах, например, Thymeleaf)
  - `@Configuration` для описания фабричных методов создания бинов
- стереотипные аннотации (`@Component`, `@Service`, `@Repository`, `@Controller` и др.)

### 5. Spring Core. Стратегии поиска бинов. `@Qualifier` и `@Primary`

Ищем по типу. Нашлось 0 -- ошибка, нашлось 1 -- берём, нашлось несколько -- ошибка.

Для устранения конфликтов есть:
1. `@Qualifier` — указывает конкретный бин при наличии нескольких кандидатов
2. `@Primary` — указывает на предпочитаемый бин при наличии нескольких кандидатов
3. попытаться найти для типа `SomeType` бин по имени `someType`

### 6. Spring Core. Области видимости бинов

Область видимости бина определяет его время жизни и число создаваемых его экземпляров.

1. `singleton` — один экземпляр на всё приложение (по умолчанию)
2. `prototype` — новый экземпляр на каждый запрос
3. `request` — один экземпляр на каждый HTTP-запрос
4. `session` — один экземпляр на каждый HTTP-сессию
5. `application` — один экземпляр на всё приложение
6. `websocket` — один экземпляр на каждую WebSocket-сессию

### 7. Spring Core. `PostConstruct` и трёхфазный конструктор

При обращении к private-полям вылетает ошибка NullPointerException, ибо конструкторы вызываются лениво. Поэтому придумали `PostConstruct` — вызываем метод только после конструктора.

### 8. Spring Core. `Environment`

Класс, хранящий информацию о среде выполнения приложения: порты, профили, переменные окружения и пр.

## Блок 2. Spring Web MVC и Шаблонизаторы (То, на чём написана ЛР4) — 7 вопросов

### 1. Spring Web MVC. Конфигурация без SpringBoot
### 2. Spring Web MVC. Общая архитектура

Spring Web MVC -- это реализация Model 2.

```mermaid
flowchart TD
    Client(["Браузер (HTTP-запрос)"]) -->|"1. Запрос (GET /workspace или POST /check)"| DS["DispatcherServlet<br/>(Front Controller)"]

    DS -->|"2. Кто обработает?"| HM["HandlerMapping<br/>(карта @GetMapping / @PostMapping / статики)"]
    HM -->|"3. HandlerExecutionChain<br/>(метод + интерцепторы)"| DS

    DS -->|"4. Вызови обработчик"| HA["HandlerAdapter<br/>(парсит @RequestParam, готовит Model)"]
    HA -->|"5. Вызов метода"| Ctrl["@Controller<br/>(CheckController / StatsController)"]

    Ctrl <-->|"6. Бизнес-логика и хранение"| Service["@Service / Store<br/>(AreaChecker, ResultsStore)"]
    Ctrl -->|"7. Возврат результата"| HA

    HA -->|"8а. Если @ResponseBody (POST /check)"| JMC["HttpMessageConverter<br/>(Jackson JSON)"]
    JMC -->|"9а. Записывает JSON в ответ"| Client

    HA -->|"8б. ModelAndView (имя вьюхи + Model)"| DS
    DS -->|"9б. Найди шаблон по имени"| VR["ViewResolver<br/>(ThymeleafViewResolver)"]
    VR -->|"10. Передаёт шаблон"| View["View (Thymeleaf)<br/>(/WEB-INF/views/*.html)"]
    View -->|"11. Рендерит HTML"| Client
```

### 3. Spring Web MVC. `DispatcherServlet`
### 4. Spring Web MVC. `HandlerMapping` и `HandlerAdapter`
### 5. Spring Web MVC. `Controller` и `Model`
### 6. Spring Web MVC. `View` и `ViewResolver`
### 7. Принцип шаблонизации. Шаблонизаторы FreeMarker, Thymeleaf

FreeMarker быстрее: парсит шаблоны в AST и кэширует. НО Thymeleaf удобнее тем, что теги Thymeleaf -- игнорируются браузером при локальном просмотре, а теги FreeMarker -- нет.

## Блок 3. Spring Boot (Как упростили то, что ты настраивал руками) — 2 вопроса
### 1. Spring Boot. Концепция, какие проблемы Spring решает, стартеры

чтобы выбросить AppInitializer.java + автонастройка версий вместо pom.xml + вау-команды с созданием всего одного jar-архива `java -Xmx256m -Dserver.port=20716 -jar lab4.jar` вместо Wildfly +

### 2. Spring Boot. `ConfigurationProperties`


## Блок 4. Базы данных: ORM, Hibernate, JPA, Spring Data — 5 вопросов

### 1. ORM (объектно-реляционное отображение), Hibernate ORM

Вместо JDBC-запросов `"INSERT INTO point_results (x, y, r, hit, ...) VALUES (?, ?, ?, ?, ...)"` можно прибегнуть к ORM (Object-Relational Mapping) — технологии автоматического преобразования данных между объектной моделью в Java (классы, поля, ссылки, списки) и реляционной моделью в базе данных.

Тогда запросики к БД можно писать через:
- HQL (Hibernate Query Language) -- обращаться к объектам
- Criteria API -- цепочки Java-методов
- Native SQL -- хардкодные SQL-запросы на уровне базы данных для трудных запросов

### 2. JPA (Java Persistence API), базовые аннотации, JPQL

JPA (Java Persistence API, ныне Jakarta Persistence) -- спецификация для ORM в Java

```java
import jakarta.persistence.*;
import java.io.Serializable;
import java.util.Date;

@Entity // 1. Говорит JPA: этот класс соответствует таблице в базе данных
@Table(name = "point_results") // 2. Задаёт имя таблицы (если не указать — назовёт PointResult)
public class PointResult implements Serializable {

    @Id // 3. Обязательный первичный ключ! Без @Id сущность не скомпилируется в JPA
    @GeneratedValue(strategy = GenerationType.IDENTITY) // 4. Автогенерация ID силами БД (SERIAL/AUTO_INCREMENT)
    private Long id;

    @Column(nullable = false) // 5. Настройка столбца: NOT NULL
    private double x;

    private double y;
    private double r;
    private boolean hit;

    @Column(name = "checked_at", nullable = false)
    private Date checkedAt;

    @Column(name = "execution_time_ms") // В БД принято snake_case вместо camelCase
    private double executionTimeMs;

    @Transient // 6. Бонус: поле, которое НЕ нужно сохранять в базу (только для памяти Java)
    private String temporaryNote;

    // 7. ОБЯЗАТЕЛЬНЫЙ пустой конструктор!
    // Hibernate создаёт объекты из строк БД через рефлексию (так же, как и в JavaBeans).
    protected PointResult() {
    }

    // Обычный конструктор для создания из кода...
}
```

JPQL (Jakarta Persistence Query Language) — это язык запросов в JPA, чтобы оперировать не с талицами, а с их дублёрами-объектами

*Нативный SQL:*
```sql
SELECT * FROM point_results WHERE hit = true AND execution_time_ms < 1.0
```
*JPQL:*
```sql
SELECT p FROM PointResult p WHERE p.hit = true AND p.executionTimeMs < 1.0
```

> Важно, т.к. JPQL сможет разобраться с "диалектами" SQL: PostgreSQL, MySQL, Oracle и т.д.

### 3. Взаимодействие компонентов в типовом Java приложении для реализации ORM

```mermaid
flowchart LR
    App["1. Бизнес-логика / Репозиторий<br/>(ResultsStore / CheckController)"] -->|"Вызов методов JPA<br/>(persist, find, createQuery)"| JPA["2. JPA API (jakarta.persistence)<br/>(EntityManager, @Entity, JPQL)"]
    JPA -->|"Делегирует провайдеру"| ORM["3. ORM-провайдер (Hibernate ORM)<br/>(Кэш 1-го уровня, Dirty Checking, генерация SQL)"]
    ORM -->|"Запрашивает соединение и гонит SQL"| JDBC["4. JDBC API + Пул соединений<br/>(DataSource, HikariCP, PreparedStatement)"]
    JDBC -->|"Передаёт байты драйверу"| Driver["5. JDBC-драйвер<br/>(postgresql-42.x.jar)"]
    Driver -->|"TCP/IP бинарный протокол БД"| DB[("6. База данных<br/>(PostgreSQL / Oracle)")]
```

### 4. `EntityManager`. Основные методы интерфейса. «Управляемый приложением» и «управляемый контейнером»
### 5. Spring Data JPA. Репозитории

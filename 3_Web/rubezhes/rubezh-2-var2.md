# РК №2 (вариант 2)

Тема: JSP, JSTL, Spring Core, Spring MVC, Thymeleaf, JPA (EntityManager)

## Описание

1. Spring Core. `ApplicationContext`, включая пример создания и использования вне Spring Web MVC
2. Маркетплейс Oson. Список товаров с фильтрацией на Spring Web MVC (шаблонизатор -- Thymeleaf). Показать работу с БД через `EntityManager`

## Тестовая часть

#### Вопрос 1. Выберите корректные утверждения о библиотеках тегов JSTL.

- [x] Core содержит средства условной обработки и циклов
- [x] JSTL предназначена для выполнения SQL-запросов при рендеринге страницы
- [x] Fmt содержит средства форматирования и интернационализации
- [x] JSTL предназначена для форматирования дат в результирующей JSP-странице


#### Вопрос 2. Выберите корректные утверждения о трансляции JSP.

- [ ] Трансляция обязательно происходит после `jspInit()`
- [x] Трансляция предшествует компиляции сгенерированного Java-кода
- [ ] Трансляция выполняется браузером
- [x] Результатом трансляции является реализация сервлета


#### Вопрос 3. Выберите корректные утверждения об аннотациях JPA `@Id` и `@GeneratedValue`.

- [x] Автоматическая генерация идентификатора не обязательна для каждой сущности
- [ ] `@GeneratedValue` заменяет `@Id`
- [x] `@Id` обозначает идентификатор сущности
- [ ] `@Id` задаёт имя таблицы


#### Вопрос 4. Выберите корректные утверждения о параметрах типа и методах репозитория Spring Data JPA.

```java
public interface StudentRepository extends JpaRepository<Student, Long> {
}
```

- [x] `Long` является типом идентификатора сущности
- [x] `Student` является типом сущности
- [x] Репозиторий наследует метод `findAll()`
- [ ] `Long` обозначает максимальное количество записей в таблице


#### Вопрос 5. Выберите корректные утверждения о методах жизненного цикла Spring-бина, помеченных `@PostConstruct` и `@PreDestroy`.

- [x] `@PostConstruct` обозначает метод инициализации после внедрения зависимостей
- [x] `@PreDestroy` может обозначать метод освобождения ресурсов singleton-бина при штатном закрытии контекста
- [ ] `@PreDestroy` используется для выбора бина при внедрении зависимости
- [ ] `@PostConstruct` выполняется до конструктора


## Письменная часть

#### Задание 1. Spring Core. ApplicationContext

`ApplicationContext` -- центральный контейнер Spring, расширяющий возможности `BeanFactory`. Он создаёт и хранит Spring-бин, внедряет зависимости, управляет жизненным циклом объектов, применяет конфигурацию, публикует события и предоставляет доступ к ресурсам и сообщениям.

В Spring Core бином может быть обычный Java-объект. Контекст не требует Spring Web MVC: его можно создать вручную в консольном приложении.

Сервис:

```java
public class GreetingService {

    public String greet(String name) {
        return "Здравствуйте, " + name + "!";
    }
}
```

Конфигурация контекста:

```java
@Configuration
public class AppConfig {

    @Bean
    public GreetingService greetingService() {
        return new GreetingService();
    }
}
```

Создание и использование `ApplicationContext` вне Spring Web MVC:

```java
public class Main {

    public static void main(String[] args) {
        try (AnnotationConfigApplicationContext context =
                     new AnnotationConfigApplicationContext(AppConfig.class)) {
            GreetingService service = context.getBean(GreetingService.class);
            System.out.println(service.greet("Сергей"));
        }
    }
}
```

В этом примере `AnnotationConfigApplicationContext` читает класс `AppConfig`, создаёт бин `GreetingService`, регистрирует его в контейнере, а `getBean` возвращает управляемый объект. HTTP, контроллеры и Spring Web MVC здесь не используются.

Возможен и компонентный вариант:

```java
@Component
public class GreetingService {
}

@Configuration
@ComponentScan("ru.example")
public class AppConfig {
}
```

В этом случае Spring найдёт класс с `@Component` во время component scanning и зарегистрирует его как бин.

#### Задание 2. Маркетплейс Oson: список товаров с фильтрацией

Схема обработки запроса:

```mermaid
flowchart LR
    browser[Браузер] -->|HTTP-запрос с параметром query| controller[ProductController]
    controller -->|findByName query| dao[ProductDao]
    dao -->|JPQL через EntityManager| database[(PostgreSQL)]
    database -->|список Product| dao
    dao -->|модель products| controller
    controller -->|HTTP-ответ Thymeleaf| browser
```

Сущность товара:

```java
@Entity
@Table(name = "products")
public class Product {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false)
    private BigDecimal price;

    public Product() {}

    // геттеры и сеттеры
}
```

DAO выполняет запрос через `EntityManager`. Если строка поиска пустая, возвращаются все товары. Иначе выбираются товары, в названии которых встречается указанная строка:

```java
@Repository
@Transactional(readOnly = true)
public class ProductDao {

    @PersistenceContext
    private EntityManager em;

    public List<Product> findByName(String query) {
        String normalized = query == null ? "" : query.trim().toLowerCase(Locale.ROOT);

        if (normalized.isEmpty()) {
            return em.createQuery("select p from Product p order by p.name", Product.class)
                    .getResultList();
        }

        return em.createQuery(
                        "select p from Product p " +
                        "where lower(p.name) like :query " +
                        "order by p.name",
                        Product.class)
                .setParameter("query", "%" + normalized + "%")
                .getResultList();
    }
}
```

Контроллер:

```java
@Controller
@RequestMapping("/products")
public class ProductController {

    private final ProductDao productDao;

    public ProductController(ProductDao productDao) {
        this.productDao = productDao;
    }

    @GetMapping
    public String list(
            @RequestParam(name = "query", defaultValue = "") String query,
            Model model) {
        model.addAttribute("products", productDao.findByName(query));
        model.addAttribute("query", query);
        return "product/list";
    }
}
```

Шаблон `templates/product/list.html`:

```html
<!DOCTYPE html>
<html lang="ru" xmlns:th="http://www.thymeleaf.org">
<head>
    <meta charset="UTF-8">
    <title>Oson -- товары</title>
</head>
<body>
<h1>Каталог Oson</h1>

<form th:action="@{/products}" method="get">
    <label for="query">Поиск:</label>
    <input id="query" type="search" name="query" th:value="${query}">
    <button type="submit">Найти</button>
</form>

<p th:if="${#lists.isEmpty(products)}">Товары не найдены.</p>

<section th:unless="${#lists.isEmpty(products)}">
    <article th:each="product : ${products}">
        <h2 th:text="${product.name}">Название товара</h2>
        <p>
            Цена:
            <span th:text="${product.price}">0.00</span>
            руб.
        </p>
        <button type="button">Добавить в корзину</button>
    </article>
</section>
</body>
</html>
```

Что происходит при поиске:

1. браузер отправляет GET-запрос, например `/products?query=phone`
2. Spring MVC передаёт значение параметра `query` в контроллер
3. контроллер вызывает `productDao.findByName(query)`
4. DAO формирует JPQL-запрос и выполняет его через `EntityManager`
5. контроллер передаёт список в модель
6. Thymeleaf подставляет товары в HTML-шаблон

`EntityManager` работает с сущностью `Product`, а не с таблицей напрямую. JPQL использует имя сущности и её свойства (`Product`, `p.name`), после чего JPA-провайдер переводит запрос в SQL для конкретной СУБД.

Для Spring Boot настройки подключения к БД нужно создать файл со следующим содержимым:

```properties
spring.datasource.url=jdbc:postgresql://localhost:5432/marketplace
spring.datasource.username=marketplace_user
spring.datasource.password=secret
spring.jpa.hibernate.ddl-auto=update
spring.thymeleaf.cache=false
```

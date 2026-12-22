# РК №2 (вариант 3)

Тема: JSP, Spring Web MVC, JPA (EntityManager)

## Тестовая часть

#### Вопрос 1. Выберите корректные утверждения о предопределённых переменных JSP.

- [x] out предоставляет JspWriter для вывода содержимого
- [x] config предоставляет конфигурацию сервлета
- [ ] page содержит текущий HTTP-запрос
- [ ] application представляет индивидуальный HTTP-сеанс

#### Вопрос 2. Какой из представленных JSP-элементов можно использовать для объявления метода сгенерированного сервлета?

- [ ] `<% code %>`
- [ ] `<%@ directive %>`
- [ ] `<%= expression %>`
- [x] `<%! declaration %>`

#### Вопрос 3. Выберите некорректные утверждения о методах JPA EntityManager.

- [x] persist предназначен для удаления сущности
- [ ] createQuery создаёт объект запроса
- [x] remove принимает JPQL-запрос вместо сущности
- [ ] merge возвращает управляемый экземпляр сущности

#### Вопрос 4. Выберите корректные утверждения о DispatcherServlet в Spring Web MVC.

- [x] Он является центральным координатором обработки запросов
- [x] Он может быть зарегистрирован в web.xml
- [ ] Его основная обязанность -- формировать JPQL-запросы
- [ ] Он заменяет все прикладные контроллеры

#### Вопрос 5. Выберите корректные утверждения о представлениях и ViewResolver в Spring Web MVC.

- [x] ViewResolver разрешает логические имена представлений
- [x] В одном приложении может быть несколько ViewResolver
- [ ] Spring Web MVC требует реализовать каждое представление как отдельный контроллер
- [x] В качестве технологии представления можно использовать Thymeleaf или JSP

## Письменная часть

#### Задание 1. Spring Web MVC. Handler Mapping

`HandlerMapping` -- компонент Spring Web MVC, который по HTTP-запросу определяет подходящий обработчик (controller и его метод). Он сам не вызывает контроллер: `DispatcherServlet` получает обработчик от `HandlerMapping`, а затем передаёт его соответствующему `HandlerAdapter`.

В приложениях с аннотациями `@Controller`, `@RequestMapping`, `@GetMapping` обычно используется `RequestMappingHandlerMapping`. Он сопоставляет URL и HTTP-метод с методом контроллера. После выполнения контроллера `ViewResolver` разрешает имя представления, например `product/list`, в JSP-файл.

```mermaid
flowchart LR
    browser[Браузер] -->|HTTP-запрос| dispatcher[DispatcherServlet]
    dispatcher -->|поиск обработчика| mapping[HandlerMapping]
    mapping -->|controller и метод| dispatcher
    dispatcher --> adapter[HandlerAdapter]
    adapter --> controller[ProductController]
    controller -->|модель и имя представления| dispatcher
    dispatcher --> resolver[ViewResolver]
    resolver --> jsp[JSP]
    jsp -->|HTML| browser
```

#### Задание 2. Интернет-магазин ООО «Рога и копыта»: список товаров с фильтрацией на Spring Web MVC и JSP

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

DAO ищет товары по части названия. Если параметр поиска пустой, он возвращает весь список. JPQL обращается к сущности `Product` и её свойству `name`, а не непосредственно к таблице:

```java
@Repository
@Transactional(readOnly = true)
public class ProductDao {

    @PersistenceContext
    private EntityManager em;

    public List<Product> findByName(String query) {
        String normalized = query == null
                ? ""
                : query.trim().toLowerCase(Locale.ROOT);

        if (normalized.isEmpty()) {
            return em.createQuery(
                            "select p from Product p order by p.name",
                            Product.class)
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

`@PersistenceContext` внедряет управляемый Spring `EntityManager`. `@Transactional(readOnly = true)` задаёт транзакцию для чтения данных.

Контроллер принимает поисковый параметр, передаёт список товаров и исходную строку поиска в модель:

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

JSP-файл `WEB-INF/views/product/list.jsp`:

```jsp
<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<!DOCTYPE html>
<html lang="ru">
<head>
    <meta charset="UTF-8">
    <title>Каталог товаров</title>
</head>
<body>
<h1>Каталог товаров «Рога и копыта»</h1>

<form action="${pageContext.request.contextPath}/products" method="get">
    <label for="query">Поиск по названию:</label>
    <input id="query" type="search" name="query" value="${fn:escapeXml(query)}">
    <button type="submit">Найти</button>
</form>

<c:if test="${empty products}">
    <p>Товары не найдены.</p>
</c:if>

<c:forEach var="product" items="${products}">
    <article>
        <h2><c:out value="${product.name}"/></h2>
        <p>Цена: <c:out value="${product.price}"/> руб.</p>
    </article>
</c:forEach>
</body>
</html>
```

Для разрешения имени `product/list` в JSP настраивается `ViewResolver`, например с префиксом `/WEB-INF/views/` и суффиксом `.jsp`. JSP внутри `WEB-INF` нельзя открыть напрямую, она отображается через контроллер. В `application.properties` указываются параметры подключения к БД и JSP-представлений:

```properties
spring.datasource.url=jdbc:postgresql://localhost:5432/shop
spring.datasource.username=shop_user
spring.datasource.password=secret
spring.jpa.hibernate.ddl-auto=update
spring.mvc.view.prefix=/WEB-INF/views/
spring.mvc.view.suffix=.jsp
```

# РК №2

Тема: JSP, JSTL, Spring MVC, Thymeleaf, JPA (EntityManager)

## Тестовая часть

#### Вопрос 1. Какой из представленных JSP-элементов можно использовать для задания параметров трансляции страницы?

- [ ] `<% code %>`
- [ ] `<%= expression %>`
- [x] `<%@ directive %>`
- [ ] `<%! declaration %>`

Параметры трансляции задаются директивами, например `<%@ page ... %>`.

#### Вопрос 2. Какой из представленных тегов JSTL можно использовать для перебора элементов коллекции (c -- префикс core)?

- [ ] c:set
- [x] c:forEach
- [ ] c:if
- [ ] c:out

#### Вопрос 3. Выберите некорректные утверждения о компонентах ORM в серверном приложении.

- [ ] Для PostgreSQL может использоваться соответствующий JDBC-драйвер
- [ ] Сервер приложений может предоставлять ORM-провайдер
- [x] Подключение JPA API само по себе предоставляет полноценный ORM-провайдер
- [x] Hibernate является реляционной базой данных

JPA -- это только спецификация (API), провайдер (Hibernate, EclipseLink) подключается отдельно. Hibernate -- ORM-фреймворк, а не СУБД.

#### Вопрос 4. Какая аннотация Spring Core позволяет явно обозначить обычный класс как компонент, обнаруживаемый при сканировании, без указания специализированной роли?

- [x] @Component
- [ ] @Scope
- [ ] @Bean
- [ ] @Autowired

Специализированные роли -- это `@Service`, `@Repository`, `@Controller`, все они мета-аннотированы `@Component`.

#### Вопрос 5. Выберите корректные утверждения о методе поиска в Spring Data JPA (сущность Book имеет строковое свойство title, пользовательского переопределения запроса нет).

```java
public interface BookRepository extends JpaRepository<Book, Long> {
    Book findByTitle(String title);
}
```

- [ ] Для такой сигнатуры всегда требуется аннотация @Query
- [x] Spring Data JPA может сформировать запрос по имени метода
- [ ] Метод обязательно возвращает все книги, независимо от значения title
- [x] Поиск выполняется по свойству title

`@Query` не требуется: имя метода `findByTitle` разбирается парсером Spring Data и превращается в `select b from Book b where b.title = :title`.

## Письменная часть

#### Задание 1. JSP. JSTL

JSP (JavaServer Pages) -- технология представления из Jakarta EE: HTML-страницы со вставками Java-кода. Шаблонизатор -- Jasper: он транслирует `.jsp` в обычный Servlet, поэтому писать страницы через `println("<tag>...")` вручную не нужно.

Жизненный цикл JSP-страницы:

1. Трансляция JSP в Java-класс сервлета
2. Компиляция в байткод
3. `jspInit()` -- инициализация (один раз)
4. `_jspService()` -- выполнение на каждый запрос
5. `jspDestroy()` -- выгрузка

Последние три этапа соответствуют жизненному циклу обычного сервлета. Параметры трансляции задаются директивами на первом этапе.

JSP поддерживает элементы:

- директивы `<%@ page ... %>`, `<%@ taglib ... %>` -- инструкции контейнеру на этапе трансляции
- декларации `<%! ... %>` -- объявление полей и методов сервлета
- скриптлеты `<% ... %>` -- Java-код внутри `_jspService`
- выражения `<%= ... %>` -- вывод значения в поток ответа
- EL (Expression Language): `${book.title}` -- современный способ доступа к данным модели
- JSTL-теги и кастомные теги -- вместо скриптлетов

В MVC JSP играет роль View: контроллер кладёт данные в модель, страница только отображает их через EL и теги.

JSTL (JSP Standard Tag Library) -- стандартная библиотека тегов, которая позволяет не писать Java-код в разметке, а использовать декларативные теги. Библиотека подключается тегом `taglib`:

```jsp
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
```

Группы библиотек JSTL:

- `core` (`c:`) -- `c:out` (вывод с автоэкранированием HTML, защита от XSS), `c:forEach` (перебор коллекции), `c:if`, `c:choose`/`c:when`/`c:otherwise`, `c:set`, `c:url`
- `fmt` (`fmt:`) -- форматирование чисел и дат, локализация
- `fn` (`fn:`) -- строковые функции (`fn:length`, `fn:toUpperCase`)

Пример вывода списка товаров без скриптлетов:

```jsp
<table>
  <c:forEach var="product" items="${products}">
    <tr>
      <td><c:out value="${product.name}"/></td>
      <td><c:out value="${product.price}"/></td>
    </tr>
  </c:forEach>
</table>
```

#### Задание 2. Интернет-магазин ООО "Рога и копыта": форма создания новой карточки товара на Spring Web MVC (Thymeleaf), работа с БД через EntityManager

Схема обработки запроса:

```mermaid
flowchart LR
    browser[Браузер] -->|HTTP-запрос| controller[ProductController]
    controller -->|HTTP-ответ| browser
    controller -->|рендеринг модели| template[Thymeleaf]
    controller -->|save / findAll| dao[ProductDao]
    dao -->|EntityManager| database[(PostgreSQL)]
```

Сущность:

```java
@Entity
@Table(name = "products")
public class Product {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Название не должно быть пустым")
    @Column(nullable = false)
    private String name;

    @NotNull
    @DecimalMin(value = "0.0", message = "Цена должна быть неотрицательной")
    private BigDecimal price;

    @Size(max = 500)
    private String description;

    public Product() {}

    // геттеры и сеттеры я бы мог сделать через Java LSP в Zed
}
```

DAO (Data Access Object) -- объект доступа к данным. Он отделяет код работы с БД от контроллера: контроллер принимает HTTP-запросы, а DAO выполняет операции с сущностями. В этом примере DAO работает напрямую через `EntityManager`. `@PersistenceContext` внедряет управляемый контейнером `EntityManager`, `@Transactional` открывает транзакцию на метод:

```java
@Repository
@Transactional
public class ProductDao {

    @PersistenceContext
    private EntityManager em;

    public void save(Product product) {
        em.persist(product);
    }

    public Optional<Product> findById(Long id) {
        return Optional.ofNullable(em.find(Product.class, id));
    }

    public List<Product> findAll() {
        return em.createQuery("select p from Product p", Product.class)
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

    @GetMapping("/new")
    public String newProductForm(Model model) {
        model.addAttribute("product", new Product());
        return "product/new";
    }

    @PostMapping
    public String create(@Valid @ModelAttribute("product") Product product,
                         BindingResult result) {
        if (result.hasErrors()) {
            return "product/new";
        }
        productDao.save(product);
        return "redirect:/products";
    }

    @GetMapping
    public String list(Model model) {
        model.addAttribute("products", productDao.findAll());
        return "product/list";
    }
}
```

Шаблон `templates/product/new.html`:

```html
<!DOCTYPE html>
<html xmlns:th="http://www.thymeleaf.org">
<head>
    <meta charset="UTF-8">
    <title>Новая карточка товара</title>
</head>
<body>
<h1>Создание карточки товара</h1>
<form th:action="@{/products}" th:object="${product}" method="post">
    <label for="name">Название:</label>
    <input type="text" id="name" th:field="*{name}"/>
    <span th:if="${#fields.hasErrors('name')}" th:errors="*{name}">error</span>
    <br/>
    <label for="price">Цена:</label>
    <input type="number" step="0.01" id="price" th:field="*{price}"/>
    <span th:if="${#fields.hasErrors('price')}" th:errors="*{price}">error</span>
    <br/>
    <label for="description">Описание:</label>
    <textarea id="description" th:field="*{description}"></textarea>
    <br/>
    <button type="submit">Создать</button>
</form>
</body>
</html>
```

##### Подключение БД

Необходимо создать файл `application.properties` со следующим содержимым:

```properties
spring.datasource.url=jdbc:postgresql://localhost:12345/shop
spring.datasource.username=shop_user
spring.datasource.password=secret
spring.jpa.hibernate.ddl-auto=update
spring.thymeleaf.cache=false
```

> Значения `shop_user` и `secret` замените на имя пользователя и пароль существующей базы данных.

Из этих настроек Spring Boot сам создаёт `DataSource`, `EntityManagerFactory` и менеджер транзакций, поэтому `@PersistenceContext` работает без дополнительной конфигурации. В Spring без Boot эти компоненты нужно будет настроить вручную через `LocalContainerEntityManagerFactoryBean` и `JpaTransactionManager`.

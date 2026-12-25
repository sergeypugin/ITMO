# Рубеж №2 (вариант 1)

## Вопрос 1. Какие классы пакета java.io используются для чтения или записи последовательности символов?

- [ ] DataOutputStream
- [x] BufferedReader
- [x] CharArrayWriter
- [ ] ByteArrayOutputStream
- [ ] ObjectOutputStream
- [ ] ByteArrayInputStream
- [x] FileWriter
- [x] StringReader

## Вопрос 2. Какие значения элементов и в каком порядке будут находиться в коллекции после выполнения кода? Введите элементы в правильном порядке через запятую без пробелов (например 1,2,3)

```java
Queue queue = new ArrayDeque<>();
queue.add(2);
queue.add(3);
queue.add(5);
queue.add(1);
queue.remove();
queue.add(4);
```

```text
3,5,1,4
```

## Вопрос 3. Какой функциональный интерфейс соответствует указанному лямбда-выражению?

```java
(String s) -> s.length()
```

- [ ] BiFunction<T, U, R>
- [ ] BinaryOperator<T>
- [ ] Predicate<T>
- [x] ToIntFunction<T>
- [ ] Consumer<T>
- [ ] UnaryOperator<T>
- [ ] Supplier<T>

## Вопрос 4. Впишите недостающий элемент в код обработки события JavaFX

```java
Stage comp = new Stage("The Last Jedi");
comp.setOnCloseRequest(new EventHandler<WindowEvent>() {
  public void handle(WindowEvent event) {
    this.setBackground(Color.RED);
  }
});
```

```text
WindowEvent
```

## Вопрос 5. Какая одна строка должна быть в файле hello_ru.properties, чтобы в результате выполнения кода было напечатано 'привет world', при условии, что файл hello.properties содержит следующий текст

```text
hello=hello
world=world
bundle=bundle
```

Код:

```java
Locale locale = new Locale("ru");
ResourceBundle bundle =
  ResourceBundle.getBundle("hello", locale);
String hello = bundle.getString("hello");
String world = bundle.getString("world");
System.out.println(hello + " " + world);
```

Ответ указывать без пробелов:

```text
hello=привет
```

## Вопрос 6. Из какого состояния поток может перейти в состояние Blocked при попытке зайти в синхронизированный блок, который уже выполняется другим потоком?

- [ ] New
- [x] Runnable
- [ ] Sleeping
- [ ] Waiting
- [ ] Terminated

## Вопрос 7. Какой класс пакета java.nio.channels используется для отправки запроса соединения с сервером при использовании протокола TCP? Указать только имя класса без имени пакета

```text
SocketChannel
```

## Вопрос 8. Что напечатает фрагмент кода, если метод dup() удваивает третий символ? Первым считается символ с индексом 0

```java
Stream.of("mega",
"giga", "tera", "peta",
"exa", "zetta", "yotta")
  .filter(s -> s.length() < 5)
  .map(s -> s.dup())
  .limit(2)
  .sorted()
  .forEachOrdered(System.out::print);
```

```text
giggamegga
```

## Вопрос 9. Распределите паттерны по категориям

- Поведенческие (Behavioral): Итератор (Iterator), Цепочка обязанностей (Chain of responsibility)
- Порождающие (Creational): Строитель (Builder)
- Структурные (Structural): Адаптер (Adapter)

## Вопрос 10. Какой класс следует использовать, если при хранении элементов в множестве важен порядок их добавления?

- [ ] TreeSet
- [x] LinkedHashSet
- [ ] HashSet
- [ ] OrderedSet

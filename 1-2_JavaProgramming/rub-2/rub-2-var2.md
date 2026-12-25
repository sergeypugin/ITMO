# Рубеж №2 (вариант 2)

## Вопрос 1. Какие классы пакета java.io используются для чтения или записи последовательности байтов?

- [x] DataOutputStream
- [ ] BufferedReader
- [ ] CharArrayWriter
- [x] ByteArrayOutputStream
- [x] ObjectInputStream
- [x] ByteArrayInputStream
- [ ] FileWriter
- [ ] StringReader

## Вопрос 2. Какие значения элементов и в каком порядке будут находиться в коллекции после выполнения кода? Введите элементы в нужном порядке через запятую без пробелов (например 1,2,3)

```java
Map map = new TreeMap<>();
map.put(5,3); map.put(4,1); map.put(2,3);
map.put(3,4); map.put(4,5); map.put(1,2); map.remove(2);
```

```text
2,4,5,3
```

## Вопрос 3. Какой функциональный интерфейс соответствует лямбда-выражению?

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
Button myWidget = new Button("Revenge of the Sith");
myWidget.setOnAction(new EventHandler<ActionEvent>() {
  public void handle(ActionEvent event) {
    this.setForeground(Color.WHITE);
  }
});
```

```text
ActionEvent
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

## Вопрос 6. Из какого состояния поток может перейти в состояние Waiting при вызове метода Object.wait()?

- [ ] New
- [x] Runnable
- [ ] Sleeping
- [ ] Blocked
- [ ] Terminated

## Вопрос 7. Какой класс пакета java.net используется для отправки датаграммы серверу при использовании протокола UDP? Указать только имя класса без имени пакета

```text
DatagramSocket
```

## Вопрос 8. Что напечатает фрагмент кода, если метод swap() меняет местами первый и третий символы?

```java
Stream.of("rat", "ox", "tiger", "rabbit", "dragon", "snake")
  .filter(s -> s.length() > 4)
  .map(s -> s.swap())
  .limit(2)
  .sorted()
  .forEachOrdered(System.out::print);
```

```text
barbitgiter
```

## Вопрос 9. Распределите паттерны по категориям

- Поведенческие (Behavioral): Итератор (Iterator), Цепочка обязанностей (Chain of responsibility)
- Порождающие (Creational): Строитель (Builder)
- Структурные (Structural): Адаптер (Adapter)

## Вопрос 10. Какой класс следует использовать, если элементы словаря должны быть отсортированы по ключу?

- [ ] LinkedHashMap
- [ ] OrderedMap
- [ ] HashMap
- [x] TreeMap

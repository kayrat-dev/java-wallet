# Java Wallet - консольный банк-кошелёк

Учебный консольный проект на **чистой Java (без библиотек и фреймворков)**.
Это переписанная на Java версия моего проекта на Python (ООП + SQLite).

## Возможности

- Регистрация и вход по имени и паролю (пароль хранится как SHA-256 хеш)
- Пополнение и снятие средств
- Переводы между пользователями
- История операций с датой и временем
- Список всех пользователей
- Автосохранение данных в файл `bank_data.txt`

## Какие основы Java используются

| Тема | Где посмотреть |
|---|---|
| Классы, объекты, конструкторы | `BankAccount`, `Transaction`, `Bank` |
| Инкапсуляция (`private`, геттеры) | `BankAccount` |
| `enum` | `TransactionType` |
| Собственное исключение | `InsufficientFundsException` |
| `try / catch`, `throws`, несколько `catch` | `Main`, `BankAccount` |
| Коллекции: `ArrayList`, `LinkedHashMap`, `List`, `Map` | `Bank`, `BankAccount` |
| `Optional` вместо `null` | `Bank.login`, `Bank.find` |
| `switch` с `->` (Java 14+) | `Main` |
| Работа с файлами (`java.nio.file`) | `Bank.save`, `Bank.load` |
| Дата и время (`LocalDateTime`, `DateTimeFormatter`) | `Transaction` |
| Статические методы и утилитный класс | `PasswordUtil` |
| Перегрузка конструкторов | `Transaction` |
| `Scanner` и ввод с консоли | `Main` |
| Хеширование (`MessageDigest`) | `PasswordUtil` |
| Javadoc-комментарии | во всех классах |

## Структура проекта

```
src/
├── Main.java                       # меню и ввод/вывод
├── Bank.java                       # все пользователи, сохранение и загрузка
├── BankAccount.java                # счёт: баланс, операции, история
├── Transaction.java                # одна запись истории
├── TransactionType.java            # enum типов операций
├── InsufficientFundsException.java # своё исключение
└── PasswordUtil.java               # хеширование паролей
```

## Запуск

Нужен JDK 17 или новее.

```bash
javac -d out src/*.java
java -cp out Main
```

Если в консоли Windows русские буквы отображаются неправильно:

```bash
chcp 65001
java -Dfile.encoding=UTF-8 -Dstdout.encoding=UTF-8 -cp out Main
```

## Python и Java: что изменилось

- Вместо SQLite используется текстовый файл (JDBC потребовал бы внешнюю библиотеку).
- Вместо `if / else` с `print` для ошибок используются исключения.
- Логика отделена от меню: `Main` только общается с пользователем, а правила живут в `Bank` и `BankAccount`.
- Пароли не хранятся открытым текстом.

## Что можно улучшить дальше

- Подключить SQLite через JDBC
- Добавить тесты на JUnit
- Собрать проект через Maven или Gradle
- Сделать графический интерфейс (Swing/JavaFX)

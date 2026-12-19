import java.io.IOException;
import java.util.List;
import java.util.Optional;
import java.util.Scanner;

/**
 * Консольное приложение "Банк / Кошелёк".
 * Здесь только меню и ввод/вывод, а вся логика лежит в классах Bank и BankAccount.
 */
public class Main {
    private static final Scanner scanner = new Scanner(System.in);
    private static final Bank bank = new Bank("bank_data.txt");

    public static void main(String[] args) {
        try {
            bank.load();
        } catch (IOException | RuntimeException e) {
            System.out.println("Не удалось загрузить данные: " + e.getMessage());
        }

        boolean running = true;
        while (running) {
            System.out.println("\n *** Добро пожаловать в систему Банка ***");
            System.out.println("1. Войти в аккаунт");
            System.out.println("2. Регистрация нового пользователя");
            System.out.println("3. Выйти из системы");
            System.out.println("4. Показать список пользователей");

            String choice = readLine("Выберите команду: ");

            switch (choice) {
                case "1" -> login();
                case "2" -> register();
                case "3" -> {
                    System.out.println("Программа завершена.");
                    running = false;
                }
                case "4" -> showUsers();
                default -> System.out.println("Неизвестная команда!");
            }
        }
        scanner.close();
    }

    private static void login() {
        String name = readLine("Введите имя: ");
        String password = readLine("Введите пароль: ");

        if (!bank.exists(name)) {
            System.out.println("Пользователь не найден!");
            return;
        }
        Optional<BankAccount> account = bank.login(name, password);
        if (account.isPresent()) {
            userMenu(account.get());
        } else {
            System.out.println("Пароль не верный!");
        }
    }

    private static void register() {
        String name = readLine("Введите имя для регистрации: ");
        String password = readLine("Введите пароль: ");
        try {
            BankAccount account = bank.register(name, password);
            saveBank();
            System.out.println("Пользователь " + name + " успешно зарегистрирован!");
            userMenu(account);
        } catch (IllegalArgumentException e) {
            System.out.println(e.getMessage());
        }
    }

    private static void showUsers() {
        List<String> names = bank.getUserNames();
        System.out.println("\nСписок всех пользователей:");
        if (names.isEmpty()) {
            System.out.println("Пользователей нет!");
            return;
        }
        for (int i = 0; i < names.size(); i++) {
            System.out.println((i + 1) + ". " + names.get(i));
        }
    }

    private static void userMenu(BankAccount user) {
        boolean inMenu = true;
        while (inMenu) {
            System.out.println("\n*** Кошелек, " + user.getOwner() + " ***");
            System.out.println("1. Пополнение");
            System.out.println("2. Снятие");
            System.out.println("3. Показать баланс");
            System.out.println("4. Выйти из аккаунта (Сохранить)");
            System.out.println("5. История операций");
            System.out.println("6. Отправить деньги");

            String choice = readLine("Выберите команду: ");

            try {
                switch (choice) {
                    case "1" -> {
                        long amount = readAmount("Введите сумму пополнения: ");
                        user.deposit(amount);
                        System.out.println("Баланс обновлен: " + user.getBalance());
                    }
                    case "2" -> {
                        long amount = readAmount("Введите сумму снятия: ");
                        user.withdraw(amount);
                        System.out.println("Средства сняты. Текущий баланс: " + user.getBalance());
                    }
                    case "3" -> System.out.println("Текущий баланс: " + user.getBalance());
                    case "4" -> {
                        saveBank();
                        System.out.println("Данные сохранены. Выход в главное меню.");
                        inMenu = false;
                    }
                    case "5" -> showHistory(user);
                    case "6" -> transferMoney(user);
                    default -> System.out.println("Неизвестная команда!");
                }
                if (!choice.equals("4")) {
                    saveBank(); // автосохранение после каждой операции
                }
            } catch (NumberFormatException e) {
                System.out.println("Ошибка! Введите целое число.");
            } catch (InsufficientFundsException e) {
                System.out.println(e.getMessage());
            } catch (IllegalArgumentException e) {
                System.out.println(e.getMessage());
            }
        }
    }

    private static void transferMoney(BankAccount user) throws InsufficientFundsException {
        String recipientName = readLine("Имя получателя: ");
        Optional<BankAccount> recipient = bank.find(recipientName);
        if (recipient.isEmpty()) {
            System.out.println("Пользователь не найден!");
            return;
        }
        long amount = readAmount("Сумма перевода: ");
        user.transfer(amount, recipient.get());
        System.out.println("Перевод успешно выполнен!");
    }

    private static void showHistory(BankAccount user) {
        System.out.println("\n*** История операций ***");
        if (user.getHistory().isEmpty()) {
            System.out.println("История пуста.");
            return;
        }
        for (Transaction t : user.getHistory()) {
            System.out.println(t);
        }
    }

    private static void saveBank() {
        try {
            bank.save();
        } catch (IOException e) {
            System.out.println("Не удалось сохранить данные: " + e.getMessage());
        }
    }

    private static String readLine(String prompt) {
        System.out.print(prompt);
        return scanner.nextLine().trim();
    }

    /** Parse бросит NumberFormatException, если введено не число. Его ловит userMenu. */
    private static long readAmount(String prompt) {
        return Long.parseLong(readLine(prompt));
    }
}

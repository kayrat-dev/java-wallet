import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Банк: хранит всех пользователей и умеет сохранять/загружать их из файла.
 * Вместо SQLite используется обычный текстовый файл, чтобы не подключать библиотеки.
 */
public class Bank {
    private final Map<String, BankAccount> accounts = new LinkedHashMap<>();
    private final Path file;

    public Bank(String fileName) {
        this.file = Path.of(fileName);
    }

    public BankAccount register(String name, String password) {
        if (name.isEmpty() || password.isEmpty()) {
            throw new IllegalArgumentException("Имя и пароль не могут быть пустыми!");
        }
        if (name.contains("|")) {
            throw new IllegalArgumentException("Символ | в имени запрещён!");
        }
        if (accounts.containsKey(name)) {
            throw new IllegalArgumentException("Пользователь с таким именем уже существует!");
        }
        BankAccount account = new BankAccount(name, PasswordUtil.hash(password), 0);
        accounts.put(name, account);
        return account;
    }

    /** Optional - "коробка", которая может быть пустой. Так безопаснее, чем возвращать null. */
    public Optional<BankAccount> login(String name, String password) {
        BankAccount account = accounts.get(name);
        if (account != null && account.checkPassword(password)) {
            return Optional.of(account);
        }
        return Optional.empty();
    }

    public Optional<BankAccount> find(String name) {
        return Optional.ofNullable(accounts.get(name));
    }

    public boolean exists(String name) {
        return accounts.containsKey(name);
    }

    public List<String> getUserNames() {
        return new ArrayList<>(accounts.keySet());
    }

    /** Формат файла: USER|имя|хеш|баланс, затем TX|владелец|время|тип|сумма|второй участник */
    public void save() throws IOException {
        List<String> lines = new ArrayList<>();
        for (BankAccount account : accounts.values()) {
            lines.add("USER|" + account.getOwner() + "|" + account.getPasswordHash() + "|" + account.getBalance());
        }
        for (BankAccount account : accounts.values()) {
            for (Transaction t : account.getHistory()) {
                lines.add("TX|" + account.getOwner() + "|" + t.toFileString());
            }
        }
        Files.write(file, lines, StandardCharsets.UTF_8);
    }

    public void load() throws IOException {
        if (!Files.exists(file)) {
            return; // первый запуск, файла ещё нет
        }
        accounts.clear();
        List<String> lines = Files.readAllLines(file, StandardCharsets.UTF_8);

        for (String line : lines) {
            String[] p = line.split("\\|", 3);
            if (p[0].equals("USER")) {
                String[] data = line.split("\\|");
                accounts.put(data[1], new BankAccount(data[1], data[2], Long.parseLong(data[3])));
            }
        }
        for (String line : lines) {
            if (line.startsWith("TX|")) {
                String[] p = line.split("\\|", 3);
                BankAccount account = accounts.get(p[1]);
                if (account != null) {
                    account.addToHistory(Transaction.fromFileString(p[2]));
                }
            }
        }
    }
}

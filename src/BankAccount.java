import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Банковский счёт пользователя.
 * Инкапсуляция: поля private, доступ только через методы.
 */
public class BankAccount {
    private final String owner;
    private final String passwordHash;
    private long balance;
    private final List<Transaction> history = new ArrayList<>();

    public BankAccount(String owner, String passwordHash, long balance) {
        this.owner = owner;
        this.passwordHash = passwordHash;
        this.balance = balance;
    }

    public void deposit(long amount) {
        checkPositive(amount);
        balance += amount;
        history.add(new Transaction(TransactionType.DEPOSIT, amount));
    }

    public void withdraw(long amount) throws InsufficientFundsException {
        checkPositive(amount);
        if (balance < amount) {
            throw new InsufficientFundsException(balance);
        }
        balance -= amount;
        history.add(new Transaction(TransactionType.WITHDRAWAL, amount));
    }

    public void transfer(long amount, BankAccount recipient) throws InsufficientFundsException {
        checkPositive(amount);
        if (recipient == this) {
            throw new IllegalArgumentException("Нельзя переводить деньги самому себе!");
        }
        if (balance < amount) {
            throw new InsufficientFundsException(balance);
        }
        balance -= amount;
        recipient.balance += amount;
        history.add(new Transaction(TransactionType.TRANSFER_OUT, amount, recipient.owner));
        recipient.history.add(new Transaction(TransactionType.TRANSFER_IN, amount, owner));
    }

    public boolean checkPassword(String password) {
        return passwordHash.equals(PasswordUtil.hash(password));
    }

    /** Используется при загрузке из файла. */
    public void addToHistory(Transaction transaction) {
        history.add(transaction);
    }

    private void checkPositive(long amount) {
        if (amount <= 0) {
            throw new IllegalArgumentException("Сумма должна быть больше нуля!");
        }
    }

    public String getOwner() {
        return owner;
    }

    public long getBalance() {
        return balance;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    /** Возвращаем копию только для чтения, чтобы снаружи список не испортили. */
    public List<Transaction> getHistory() {
        return Collections.unmodifiableList(history);
    }
}

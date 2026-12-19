/**
 * Собственное исключение: выбрасывается, когда на балансе не хватает денег.
 * Наследуется от Exception, поэтому его нужно обрабатывать (try/catch)
 * или объявлять через throws.
 */
public class InsufficientFundsException extends Exception {
    private final long balance;

    public InsufficientFundsException(long balance) {
        super("Недостаточно средств. На балансе: " + balance);
        this.balance = balance;
    }

    public long getBalance() {
        return balance;
    }
}

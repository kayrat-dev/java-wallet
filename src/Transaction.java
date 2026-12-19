import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Одна запись в истории операций.
 * Поля final: после создания запись изменить нельзя.
 */
public class Transaction {
    private static final DateTimeFormatter FORMAT = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm");

    private final LocalDateTime time;
    private final TransactionType type;
    private final long amount;
    private final String counterparty; // второй участник перевода, иначе пустая строка

    public Transaction(LocalDateTime time, TransactionType type, long amount, String counterparty) {
        this.time = time;
        this.type = type;
        this.amount = amount;
        this.counterparty = counterparty;
    }

    public Transaction(TransactionType type, long amount) {
        this(LocalDateTime.now(), type, amount, "");
    }

    public Transaction(TransactionType type, long amount, String counterparty) {
        this(LocalDateTime.now(), type, amount, counterparty);
    }

    /** Строка для сохранения в файл: время|тип|сумма|второй участник */
    public String toFileString() {
        return time + "|" + type.name() + "|" + amount + "|" + counterparty;
    }

    /** Обратное действие: из строки файла собираем объект. */
    public static Transaction fromFileString(String line) {
        String[] parts = line.split("\\|", -1);
        return new Transaction(
                LocalDateTime.parse(parts[0]),
                TransactionType.valueOf(parts[1]),
                Long.parseLong(parts[2]),
                parts[3]
        );
    }

    @Override
    public String toString() {
        String sign = (type == TransactionType.DEPOSIT || type == TransactionType.TRANSFER_IN) ? "+" : "-";
        String who = counterparty.isEmpty() ? "" : " " + counterparty;
        return time.format(FORMAT) + " " + type.getLabel() + who + ": " + sign + " " + amount;
    }
}

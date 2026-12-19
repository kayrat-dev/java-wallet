/**
 * Тип операции. enum - набор фиксированных значений.
 * У каждого значения есть свой русский текст для истории.
 */
public enum TransactionType {
    DEPOSIT("Пополнение"),
    WITHDRAWAL("Снятие"),
    TRANSFER_OUT("Перевод пользователю"),
    TRANSFER_IN("Получен перевод от");

    private final String label;

    TransactionType(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}

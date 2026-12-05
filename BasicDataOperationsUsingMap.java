import java.util.Hashtable;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.TreeMap;
import java.util.stream.Collectors;

/**
 * Виконує базові операції з Map, де ключем є сорт виноградної лози,
 * а значенням - назва виноробного господарства.
 *
 * <p>Спочатку операції виконуються з TreeMap, яка автоматично впорядковує ключі.
 * Потім операції виконуються з Hashtable, ключі якої окремо сортуються для виведення.</p>
 */
public class BasicDataOperationsUsingMap {
    private static final GrapeVine KEY_TO_SEARCH_AND_DELETE = new GrapeVine("Кодрянка", 17.0);
    private static final GrapeVine KEY_TO_ADD = new GrapeVine("Рислінг", 19.4);

    private static final String VALUE_TO_SEARCH_AND_DELETE = "Шабо";
    private static final String VALUE_TO_ADD = "Колоніст";

    private final TreeMap<GrapeVine, String> treeMap;
    private Hashtable<GrapeVine, String> hashtable;

    /**
     * Ключ виноградної лози: сорт і вміст цукру.
     *
     * <p>Природний порядок: сорт за зростанням, а для однакових сортів
     * вміст цукру за спаданням.</p>
     *
     * @param variety сорт винограду
     * @param sugarContent вміст цукру
     */
    public record GrapeVine(String variety, Double sugarContent) implements Comparable<GrapeVine> {
        /**
         * Перевіряє обов'язкові компоненти ключа.
         */
        public GrapeVine {
            Objects.requireNonNull(variety, "variety не може бути null");
            Objects.requireNonNull(sugarContent, "sugarContent не може бути null");
        }

        /**
         * Порівнює виноградні лози спочатку за сортом за зростанням,
         * а потім за вмістом цукру за спаданням.
         *
         * @param other виноградна лоза для порівняння
         * @return результат порівняння за природним порядком
         */
        @Override
        public int compareTo(GrapeVine other) {
            int varietyComparison = this.variety.compareTo(other.variety);
            if (varietyComparison != 0) {
                return varietyComparison;
            }
            return other.sugarContent.compareTo(this.sugarContent);
        }

        /**
         * @return рядкове представлення сорту, вмісту цукру та хеш-коду
         */
        @Override
        public String toString() {
            return "GrapeVine{variety='" + variety + "', sugarContent=" + sugarContent
                + ", hashCode=" + hashCode() + "}";
        }
    }

    /**
     * Ініціалізує операції даними для двох реалізацій Map.
     *
     * @param treeMap TreeMap з ключами GrapeVine та назвами господарств
     * @param hashtable Hashtable з ключами GrapeVine та назвами господарств
     */
    BasicDataOperationsUsingMap(
        TreeMap<GrapeVine, String> treeMap,
        Hashtable<GrapeVine, String> hashtable
    ) {
        this.treeMap = treeMap;
        this.hashtable = hashtable;
    }

    /**
     * Виконує пошук, виведення, додавання та видалення записів спочатку у TreeMap,
     * а потім у Hashtable.
     */
    public void executeDataOperations() {
        System.out.println("========= Операції з TreeMap (виноградні лози та господарства) =========");
        System.out.println("Початковий розмір TreeMap: " + treeMap.size());

        findByKeyInTreeMap();
        findByValueInTreeMap();
        findMinMaxKeyInTreeMap();
        printTreeMap();
        addEntryToTreeMap();
        removeByKeyFromTreeMap();
        removeByValueFromTreeMap();
        System.out.println("Кінцевий розмір TreeMap: " + treeMap.size());

        System.out.println("\n\n========= Операції з Hashtable (виноградні лози та господарства) =========");
        System.out.println("Початковий розмір Hashtable: " + hashtable.size());

        findByKeyInHashtable();
        findByValueInHashtable();
        findMinMaxKeyInHashtable();
        printHashtable();
        sortHashtable();
        printHashtable();

        findByKeyInHashtable();
        findByValueInHashtable();
        findMinMaxKeyInHashtable();

        addEntryToHashtable();
        removeByKeyFromHashtable();
        removeByValueFromHashtable();
        System.out.println("Кінцевий розмір Hashtable: " + hashtable.size());
    }

    /**
     * Виводить пари ключ-значення TreeMap у природному порядку ключів за допомогою Stream API.
     */
    private void printTreeMap() {
        System.out.println("\n=== Сорти виноградних лоз і виноробні господарства в TreeMap ===");
        long timeStart = System.nanoTime();

        treeMap.entrySet().forEach(entry ->
            System.out.println("  " + entry.getKey() + " -> виноробне господарство: " + entry.getValue()));

        PerformanceTracker.displayOperationTime(timeStart, "виведення пар ключ-значення в TreeMap");
    }

    /**
     * Шукає запис у TreeMap за ключем GrapeVine.
     */
    void findByKeyInTreeMap() {
        long timeStart = System.nanoTime();
        boolean found = treeMap.containsKey(KEY_TO_SEARCH_AND_DELETE);
        PerformanceTracker.displayOperationTime(timeStart, "пошук за ключем в TreeMap");

        if (found) {
            System.out.println("Знайдено " + KEY_TO_SEARCH_AND_DELETE + ". Виноробне господарство: "
                + treeMap.get(KEY_TO_SEARCH_AND_DELETE));
        } else {
            System.out.println("Ключ " + KEY_TO_SEARCH_AND_DELETE + " відсутній у TreeMap.");
        }
    }

    /**
     * Шукає виноробне господарство у TreeMap перебором потоку пар.
     */
    void findByValueInTreeMap() {
        long timeStart = System.nanoTime();
        var foundEntry = treeMap.entrySet().stream()
            .filter(entry -> VALUE_TO_SEARCH_AND_DELETE.equals(entry.getValue()))
            .findFirst();

        PerformanceTracker.displayOperationTime(timeStart, "пошук за значенням в TreeMap");
        foundEntry.ifPresentOrElse(
            entry -> System.out.println("Виноробне господарство '" + VALUE_TO_SEARCH_AND_DELETE
                + "' знайдено. Сорт винограду: " + entry.getKey()),
            () -> System.out.println("Виноробне господарство '" + VALUE_TO_SEARCH_AND_DELETE
                + "' відсутнє в TreeMap."));
    }

    /**
     * Отримує мінімальний і максимальний ключі через перший і останній записи TreeMap.
     */
    void findMinMaxKeyInTreeMap() {
        if (treeMap.isEmpty()) {
            System.out.println("TreeMap порожня: найменшого й найбільшого ключа немає.");
            return;
        }

        long timeStart = System.nanoTime();
        GrapeVine minKey = treeMap.firstEntry().getKey();
        GrapeVine maxKey = treeMap.lastEntry().getKey();
        PerformanceTracker.displayOperationTime(timeStart, "визначення найменшого й найбільшого ключа в TreeMap");
        System.out.println("Найменший ключ: " + minKey + ", найбільший ключ: " + maxKey);
    }

    /**
     * Додає пару ключ-значення до TreeMap.
     */
    void addEntryToTreeMap() {
        long timeStart = System.nanoTime();
        treeMap.put(KEY_TO_ADD, VALUE_TO_ADD);
        PerformanceTracker.displayOperationTime(timeStart, "додавання запису до TreeMap");
        System.out.println("Додано сорт винограду " + KEY_TO_ADD
            + " для виноробного господарства '" + VALUE_TO_ADD + "'.");
    }

    /**
     * Видаляє запис із TreeMap за ключем GrapeVine.
     */
    void removeByKeyFromTreeMap() {
        long timeStart = System.nanoTime();
        String removedValue = treeMap.remove(KEY_TO_SEARCH_AND_DELETE);
        PerformanceTracker.displayOperationTime(timeStart, "видалення за ключем з TreeMap");

        if (removedValue != null) {
            System.out.println("Видалено ключ " + KEY_TO_SEARCH_AND_DELETE
                + ". Виноробне господарство було: " + removedValue);
        } else {
            System.out.println("Ключ " + KEY_TO_SEARCH_AND_DELETE + " не знайдено для видалення з TreeMap.");
        }
    }

    /**
     * Видаляє з TreeMap усі записи з відповідною назвою виноробного господарства за допомогою Stream API.
     */
    void removeByValueFromTreeMap() {
        long timeStart = System.nanoTime();
        List<GrapeVine> keysToRemove = treeMap.entrySet().stream()
            .filter(entry -> VALUE_TO_SEARCH_AND_DELETE.equals(entry.getValue()))
            .map(Map.Entry::getKey)
            .toList();
        keysToRemove.forEach(treeMap::remove);

        PerformanceTracker.displayOperationTime(timeStart, "видалення за значенням з TreeMap");
        System.out.println("Видалено " + keysToRemove.size()
            + " записів виноробного господарства '" + VALUE_TO_SEARCH_AND_DELETE + "' з TreeMap.");
    }

    /**
     * Виводить пари ключ-значення Hashtable за допомогою Stream API.
     */
    private void printHashtable() {
        System.out.println("\n=== Сорти виноградних лоз і виноробні господарства в Hashtable ===");
        long timeStart = System.nanoTime();

        hashtable.entrySet().forEach(entry ->
            System.out.println("  " + entry.getKey() + " -> виноробне господарство: " + entry.getValue()));

        PerformanceTracker.displayOperationTime(timeStart, "виведення пар ключ-значення в Hashtable");
    }

    /**
     * Сортує пари ключ-значення Hashtable за ключами за допомогою Stream API і Collectors.toMap().
     * Hashtable не гарантує порядок ітерації, тому порядок наступного виведення
     * може залишитися невпорядкованим.
     */
    private void sortHashtable() {
        long timeStart = System.nanoTime();
        hashtable = hashtable.entrySet().stream()
            .sorted(Map.Entry.comparingByKey())
            .collect(Collectors.toMap(
                Map.Entry::getKey,
                Map.Entry::getValue,
                (e1, e2) -> e1,
                Hashtable::new
            ));

        PerformanceTracker.displayOperationTime(timeStart, "сортування Hashtable за ключами");
    }

    /**
     * Шукає запис у Hashtable за ключем GrapeVine.
     */
    void findByKeyInHashtable() {
        long timeStart = System.nanoTime();
        boolean found = hashtable.containsKey(KEY_TO_SEARCH_AND_DELETE);
        PerformanceTracker.displayOperationTime(timeStart, "пошук за ключем в Hashtable");

        if (found) {
            System.out.println("Знайдено " + KEY_TO_SEARCH_AND_DELETE + ". Виноробне господарство: "
                + hashtable.get(KEY_TO_SEARCH_AND_DELETE));
        } else {
            System.out.println("Ключ " + KEY_TO_SEARCH_AND_DELETE + " відсутній у Hashtable.");
        }
    }

    /**
     * Шукає виноробне господарство у Hashtable перебором потоку пар.
     */
    void findByValueInHashtable() {
        long timeStart = System.nanoTime();
        var foundEntry = hashtable.entrySet().stream()
            .filter(entry -> VALUE_TO_SEARCH_AND_DELETE.equals(entry.getValue()))
            .findFirst();

        PerformanceTracker.displayOperationTime(timeStart, "пошук за значенням в Hashtable");
        foundEntry.ifPresentOrElse(
            entry -> System.out.println("Виноробне господарство '" + VALUE_TO_SEARCH_AND_DELETE
                + "' знайдено. Сорт винограду: " + entry.getKey()),
            () -> System.out.println("Виноробне господарство '" + VALUE_TO_SEARCH_AND_DELETE
                + "' відсутнє в Hashtable."));
    }

    /**
     * Визначає мінімальний і максимальний ключі Hashtable за допомогою Stream API.
     */
    void findMinMaxKeyInHashtable() {
        if (hashtable.isEmpty()) {
            System.out.println("Hashtable порожня: найменшого й найбільшого ключа немає.");
            return;
        }

        long timeStart = System.nanoTime();
        GrapeVine minKey = hashtable.keySet().stream().min(GrapeVine::compareTo).orElseThrow();
        GrapeVine maxKey = hashtable.keySet().stream().max(GrapeVine::compareTo).orElseThrow();
        PerformanceTracker.displayOperationTime(timeStart, "визначення найменшого й найбільшого ключа в Hashtable");
        System.out.println("Найменший ключ: " + minKey + ", найбільший ключ: " + maxKey);
    }

    /**
     * Додає пару ключ-значення до Hashtable.
     */
    void addEntryToHashtable() {
        long timeStart = System.nanoTime();
        hashtable.put(KEY_TO_ADD, VALUE_TO_ADD);
        PerformanceTracker.displayOperationTime(timeStart, "додавання запису до Hashtable");
        System.out.println("Додано сорт винограду " + KEY_TO_ADD
            + " для виноробного господарства '" + VALUE_TO_ADD + "'.");
    }

    /**
     * Видаляє запис із Hashtable за ключем GrapeVine.
     */
    void removeByKeyFromHashtable() {
        long timeStart = System.nanoTime();
        String removedValue = hashtable.remove(KEY_TO_SEARCH_AND_DELETE);
        PerformanceTracker.displayOperationTime(timeStart, "видалення за ключем з Hashtable");

        if (removedValue != null) {
            System.out.println("Видалено ключ " + KEY_TO_SEARCH_AND_DELETE
                + ". Виноробне господарство було: " + removedValue);
        } else {
            System.out.println("Ключ " + KEY_TO_SEARCH_AND_DELETE + " не знайдено для видалення з Hashtable.");
        }
    }

    /**
     * Видаляє з Hashtable усі записи з відповідною назвою виноробного господарства за допомогою Stream API.
     */
    void removeByValueFromHashtable() {
        long timeStart = System.nanoTime();
        List<GrapeVine> keysToRemove = hashtable.entrySet().stream()
            .filter(entry -> VALUE_TO_SEARCH_AND_DELETE.equals(entry.getValue()))
            .map(Map.Entry::getKey)
            .toList();
        keysToRemove.forEach(hashtable::remove);

        PerformanceTracker.displayOperationTime(timeStart, "видалення за значенням з Hashtable");
        System.out.println("Видалено " + keysToRemove.size()
            + " записів виноробного господарства '" + VALUE_TO_SEARCH_AND_DELETE + "' з Hashtable.");
    }

    /**
     * Створює дві змінні Map з однаковими початковими парами сортів винограду
     * та назв виноробних господарств і виконує операції.
     */
    public static void main(String[] args) {
        Map<GrapeVine, String> initialData = Map.of(
            new GrapeVine("Аркадія", 18.5), "Шабо",
            new GrapeVine("Кодрянка", 17.0), "Колоніст",
            new GrapeVine("Одеський чорний", 22.4), "Бейкуш",
            new GrapeVine("Аркадія", 16.2), "Курінь",
            new GrapeVine("Ізабелла", 19.8), "Шабо",
            new GrapeVine("Сухолиманський білий", 21.0), "Фрумушика",
            new GrapeVine("Кодрянка", 18.1), "Трубецькой",
            new GrapeVine("Мускат гамбурзький", 20.3), "Біле Сонце",
            new GrapeVine("Тельті-курук", 18.9), "Бессарабія",
            new GrapeVine("Одеський чорний", 23.6), "Закарпатське"
        );

        TreeMap<GrapeVine, String> treeMap = new TreeMap<>(initialData);
        Hashtable<GrapeVine, String> hashtable = new Hashtable<>();
        hashtable.putAll(initialData);

        BasicDataOperationsUsingMap operations = new BasicDataOperationsUsingMap(treeMap, hashtable);
        operations.executeDataOperations();
    }
}
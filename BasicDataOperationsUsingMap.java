import java.util.AbstractMap;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.Hashtable;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.TreeMap;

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

    /**
     * Порівнює записи Map.Entry за значеннями - назвами виноробних господарств.
     */
    private static final Comparator<Map.Entry<GrapeVine, String>> CUSTOM_COMPARATOR =
        Map.Entry.comparingByValue();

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
     * Виводить пари ключ-значення TreeMap у природному порядку ключів.
     */
    private void printTreeMap() {
        System.out.println("\n=== Сорти виноградних лоз і виноробні господарства в TreeMap ===");
        long timeStart = System.nanoTime();

        for (Map.Entry<GrapeVine, String> entry : treeMap.entrySet()) {
            System.out.println("  " + entry.getKey() + " -> виноробне господарство: " + entry.getValue());
        }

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
     * Шукає виноробне господарство у TreeMap бінарним пошуком за відсортованими значеннями.
     */
    void findByValueInTreeMap() {
        long timeStart = System.nanoTime();
        List<Map.Entry<GrapeVine, String>> entries = new ArrayList<>(treeMap.entrySet());
        Collections.sort(entries, CUSTOM_COMPARATOR);

        Map.Entry<GrapeVine, String> searchEntry =
            new AbstractMap.SimpleEntry<>(null, VALUE_TO_SEARCH_AND_DELETE);
        int position = Collections.binarySearch(entries, searchEntry, CUSTOM_COMPARATOR);

        PerformanceTracker.displayOperationTime(timeStart, "бінарний пошук за значенням в TreeMap");
        if (position >= 0) {
            Map.Entry<GrapeVine, String> foundEntry = entries.get(position);
            System.out.println("Виноробне господарство '" + VALUE_TO_SEARCH_AND_DELETE
                + "' знайдено. Сорт винограду: " + foundEntry.getKey());
        } else {
            System.out.println("Виноробне господарство '" + VALUE_TO_SEARCH_AND_DELETE
                + "' відсутнє в TreeMap.");
        }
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
     * Видаляє з TreeMap усі записи з відповідною назвою виноробного господарства.
     */
    void removeByValueFromTreeMap() {
        long timeStart = System.nanoTime();
        List<GrapeVine> keysToRemove = new ArrayList<>();
        for (Map.Entry<GrapeVine, String> entry : treeMap.entrySet()) {
            if (VALUE_TO_SEARCH_AND_DELETE.equals(entry.getValue())) {
                keysToRemove.add(entry.getKey());
            }
        }
        for (GrapeVine key : keysToRemove) {
            treeMap.remove(key);
        }

        PerformanceTracker.displayOperationTime(timeStart, "видалення за значенням з TreeMap");
        System.out.println("Видалено " + keysToRemove.size()
            + " записів виноробного господарства '" + VALUE_TO_SEARCH_AND_DELETE + "' з TreeMap.");
    }

    /**
     * Виводить пари ключ-значення Hashtable.
     */
    private void printHashtable() {
        System.out.println("\n=== Сорти виноградних лоз і виноробні господарства в Hashtable ===");
        long timeStart = System.nanoTime();

        for (Map.Entry<GrapeVine, String> entry : hashtable.entrySet()) {
            System.out.println("  " + entry.getKey() + " -> виноробне господарство: " + entry.getValue());
        }

        PerformanceTracker.displayOperationTime(timeStart, "виведення пар ключ-значення в Hashtable");
    }

    /**
     * Сортує ключі Hashtable через ArrayList і Collections.sort(), а потім
     * відновлює таблицю у відсортованій послідовності вставлення.
     * Hashtable не гарантує порядок ітерації, тому порядок наступного виведення
     * може залишитися невпорядкованим.
     */
    private void sortHashtable() {
        long timeStart = System.nanoTime();
        List<GrapeVine> sortedKeys = new ArrayList<>(hashtable.keySet());
        Collections.sort(sortedKeys);

        Hashtable<GrapeVine, String> sortedHashtable = new Hashtable<>();
        for (GrapeVine key : sortedKeys) {
            sortedHashtable.put(key, hashtable.get(key));
        }
        hashtable = sortedHashtable;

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
     * Шукає виноробне господарство у Hashtable бінарним пошуком
     * за відсортованим списком значень.
     */
    void findByValueInHashtable() {
        long timeStart = System.nanoTime();
        List<Map.Entry<GrapeVine, String>> entries = new ArrayList<>(hashtable.entrySet());
        Collections.sort(entries, CUSTOM_COMPARATOR);

        Map.Entry<GrapeVine, String> searchEntry =
            new AbstractMap.SimpleEntry<>(null, VALUE_TO_SEARCH_AND_DELETE);
        int position = Collections.binarySearch(entries, searchEntry, CUSTOM_COMPARATOR);

        PerformanceTracker.displayOperationTime(timeStart, "бінарний пошук за значенням в Hashtable");
        if (position >= 0) {
            Map.Entry<GrapeVine, String> foundEntry = entries.get(position);
            System.out.println("Виноробне господарство '" + VALUE_TO_SEARCH_AND_DELETE
                + "' знайдено. Сорт винограду: " + foundEntry.getKey());
        } else {
            System.out.println("Виноробне господарство '" + VALUE_TO_SEARCH_AND_DELETE
                + "' відсутнє в Hashtable.");
        }
    }

    /**
     * Визначає мінімальний і максимальний ключі Hashtable повним переглядом.
     */
    void findMinMaxKeyInHashtable() {
        if (hashtable.isEmpty()) {
            System.out.println("Hashtable порожня: найменшого й найбільшого ключа немає.");
            return;
        }

        long timeStart = System.nanoTime();
        GrapeVine minKey = Collections.min(hashtable.keySet());
        GrapeVine maxKey = Collections.max(hashtable.keySet());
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
     * Видаляє з Hashtable усі записи з відповідною назвою виноробного господарства.
     */
    void removeByValueFromHashtable() {
        long timeStart = System.nanoTime();
        List<GrapeVine> keysToRemove = new ArrayList<>();
        for (Map.Entry<GrapeVine, String> entry : hashtable.entrySet()) {
            if (VALUE_TO_SEARCH_AND_DELETE.equals(entry.getValue())) {
                keysToRemove.add(entry.getKey());
            }
        }
        for (GrapeVine key : keysToRemove) {
            hashtable.remove(key);
        }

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

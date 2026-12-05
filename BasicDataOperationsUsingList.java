import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Vector;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

/**
 * Клас BasicDataOperationsUsingList реалізує операції з колекціями типу Vector для даних Long.
 *
 * <p>Методи класу:</p>
 * <ul>
 *   <li>{@link #executeDataOperations(Long)} - Виконує комплекс операцій з даними.</li>
 *   <li>{@link #performArraySorting()} - Упорядковує масив елементів Long.</li>
 *   <li>{@link #findInArray()} - Здійснює пошук елемента в масиві Long.</li>
 *   <li>{@link #locateMinMaxInArray()} - Визначає найменше і найбільше значення в масиві.</li>
 *   <li>{@link #sortList()} - Сортує колекцію List з Long.</li>
 *   <li>{@link #findInList()} - Пошук конкретного значення в списку.</li>
 *   <li>{@link #locateMinMaxInList()} - Пошук мінімального і максимального значення в списку.</li>
 * </ul>
 */
public class BasicDataOperationsUsingList {
    private boolean listSorted = false;
    private boolean arraySorted = false;
    private Long valueToSearch;
    private Long[] valueArray;
    private List<Long> valueList;

    /**
     * Конструктор, який iнiцiалiзує об'єкт з готовими даними.
     *
     * @param valueToSearch Значення для пошуку
     * @param valueArray Масив Long
     */
    BasicDataOperationsUsingList(Long valueToSearch, Long[] valueArray) {
        this.valueToSearch = valueToSearch;
        this.valueArray = valueArray.clone();
        this.valueList = new Vector<>(Arrays.asList(valueArray));
    }

    /**
     * Виконує комплексні операції з структурами даних.
     *
     * Метод завантажує масив і список об'єктів Long,
     * здійснює сортування та пошукові операції.
     */
    public void executeDataOperations(Long threshold) {
        // спочатку працюємо з колекцією List
        System.out.println("List: до сортування");
        analyzeCondition(valueList, listSorted, threshold);
        findInList();
        locateMinMaxInList();

        sortList();
        System.out.println("List: після сортування");
        analyzeCondition(valueList, listSorted, threshold);

        findInList();
        locateMinMaxInList();

        // потім обробляємо масив чисел
        System.out.println("Масив: до сортування");
        analyzeCondition(valueArray, arraySorted, threshold);
        findInArray();
        locateMinMaxInArray();

        performArraySorting();
        System.out.println("Масив: після сортування");
        analyzeCondition(valueArray, arraySorted, threshold);

        findInArray();
        locateMinMaxInArray();

        // зберігаємо до окремого файлу відсортований вміст Vector
        DataFileHandler.writeArrayToFile(valueList.toArray(new Long[0]), BasicDataOperations.SORTED_FILE_PREFIX + ".list.data");
    }

    /**
     * Упорядковує масив об'єктів Long за зростанням.
     * Фіксує та виводить тривалість операції сортування в наносекундах.
     */
    void performArraySorting() {
        long timeStart = System.nanoTime();

        valueArray = Arrays.stream(valueArray)
                .sorted()
                .toArray(Long[]::new);
        arraySorted = true;

        PerformanceTracker.displayOperationTime(timeStart, "сортування масиву Long[]");
    }

    /**
     * Здійснює пошук конкретного значення в масиві Long.
     */
    void findInArray() {
        // назву операції будуємо до заміру, щоб склеювання рядка не потрапило у вимір
        String operationName = "пошук елемента '" + valueToSearch + "' в масивi Long[], " + (arraySorted ? "після сортування" : "до сортування");
        long timeStart = System.nanoTime();

        int position;
        if (arraySorted) {
            position = Arrays.binarySearch(valueArray, valueToSearch);
        } else {
            position = IntStream.range(0, valueArray.length)
                    .filter(index -> valueArray[index].compareTo(valueToSearch) == 0)
                    .findFirst()
                    .orElse(-1);
        }

        PerformanceTracker.displayOperationTime(timeStart, operationName);

        if (position >= 0) {
            System.out.println("Елемент '" + valueToSearch + "' знайдено в масивi за позицією: " + position);
        } else {
            System.out.println("Елемент '" + valueToSearch + "' відсутній в масиві.");
        }
    }

    /**
     * Визначає найменше та найбільше значення в масиві Long.
     */
    void locateMinMaxInArray() {
        if (valueArray == null || valueArray.length == 0) {
            System.out.println("Масив є пустим або не ініціалізованим.");
            return;
        }

        // назву операції будуємо до заміру, щоб склеювання рядка не потрапило у вимір
        String operationName = "визначення мiнiмального i максимального значення в масивi Long[], " + (arraySorted ? "після сортування" : "до сортування");
        long timeStart = System.nanoTime();

        Long minValue;
        Long maxValue;

        if (arraySorted) {
            // у відсортованому масиві граничні значення лежать на його кінцях
            minValue = valueArray[0];
            maxValue = valueArray[valueArray.length - 1];
        } else {
            minValue = Arrays.stream(valueArray)
                    .min(Long::compareTo)
                    .orElseThrow();
            maxValue = Arrays.stream(valueArray)
                    .max(Long::compareTo)
                    .orElseThrow();
        }

        PerformanceTracker.displayOperationTime(timeStart, operationName);

        System.out.println("Найменше значення в масивi: " + minValue);
        System.out.println("Найбільше значення в масивi: " + maxValue);
    }

    /**
     * Шукає конкретне значення в колекції Vector.
     */
    void findInList() {
        // назву операції будуємо до заміру, щоб склеювання рядка не потрапило у вимір
        String operationName = "пошук елемента '" + valueToSearch + "' в Vector<Long>, " + (listSorted ? "після сортування" : "до сортування");
        long timeStart = System.nanoTime();

        int position;
        if (listSorted) {
            position = Collections.binarySearch(valueList, valueToSearch);
        } else {
            long elementsBeforeMatch = valueList.stream()
                    .takeWhile(value -> value.compareTo(valueToSearch) != 0)
                    .count();
            position = elementsBeforeMatch < valueList.size() ? (int) elementsBeforeMatch : -1;
        }

        PerformanceTracker.displayOperationTime(timeStart, operationName);

        if (position >= 0) {
            System.out.println("Елемент '" + valueToSearch + "' знайдено в Vector за позицією: " + position);
        } else {
            System.out.println("Елемент '" + valueToSearch + "' відсутній в Vector.");
        }
    }

    /**
     * Визначає найменше і найбільше значення в колекції Vector.
     */
    void locateMinMaxInList() {
        if (valueList == null || valueList.isEmpty()) {
            System.out.println("Колекція Vector є пустою або не ініціалізованою.");
            return;
        }

        // назву операції будуємо до заміру, щоб склеювання рядка не потрапило у вимір
        String operationName = "визначення мiнiмального i максимального значення в Vector<Long>, " + (listSorted ? "після сортування" : "до сортування");
        long timeStart = System.nanoTime();

        Long minValue;
        Long maxValue;

        if (listSorted) {
            // у відсортованому списку граничні значення лежать на його кінцях
            minValue = valueList.get(0);
            maxValue = valueList.get(valueList.size() - 1);
        } else {
            minValue = valueList.stream()
                    .min(Long::compareTo)
                    .orElseThrow();
            maxValue = valueList.stream()
                    .max(Long::compareTo)
                    .orElseThrow();
        }

        PerformanceTracker.displayOperationTime(timeStart, operationName);

        System.out.println("Найменше значення в List: " + minValue);
        System.out.println("Найбільше значення в List: " + maxValue);
    }

    /**
     * Упорядковує колекцію List з об'єктами Long за зростанням.
     * Відстежує та виводить час виконання операції сортування.
     */
    void sortList() {
        long timeStart = System.nanoTime();

        valueList = valueList.stream()
                .sorted()
                .collect(Collectors.toCollection(Vector::new));
        listSorted = true;

        PerformanceTracker.displayOperationTime(timeStart, "сортування Vector<Long>");
    }

    // BEGIN CONDITION
    /** вибірка даних; sorted=true лише для даних, упорядкованих за зростанням. */
    public int analyzeCondition(Long[] values, boolean sorted, Long threshold) {
        if (threshold == null) throw new IllegalArgumentException("Поріг не задано");
        String conditionDescription = "значення > " + threshold;
        String phase = sorted ? "після сортування" : "до сортування";
        System.out.println("Масив: вибірка даних " + phase + ". Умова: " + conditionDescription);
        // назву операції будуємо до заміру, щоб склеювання рядка не потрапило у вимір
        String operationName = "вибірка даних: масив Long[], " + phase + ", умова: " + conditionDescription;
        long timeStart = System.nanoTime();
        Long[] matches;
        if (!sorted) {
            // Невпорядковані дані: filter() перевіряє кожне входження.
            matches = Arrays.stream(values)
                    .filter(value -> value > threshold)
                    .toArray(Long[]::new);
        } else {
            // Впорядковані за зростанням дані: dropWhile() відкидає початкові значення <= threshold.
            matches = Arrays.stream(values)
                    .dropWhile(value -> value.compareTo(threshold) <= 0)
                    .toArray(Long[]::new);
        }
        PerformanceTracker.displayOperationTime(timeStart, operationName);
        // Друк результатів не входить у виміряний час пошуку.
        Arrays.stream(matches).forEach(System.out::println);
        int count = matches.length;
        System.out.println("У масиві знайдено " + count + " входжень (повтори враховано). Умова: " + conditionDescription + ".");
        return count;
    }

    /** вибірка даних; sorted=true лише для даних, упорядкованих за зростанням. */
    public int analyzeCondition(List<Long> values, boolean sorted, Long threshold) {
        if (threshold == null) throw new IllegalArgumentException("Поріг не задано");
        String conditionDescription = "значення > " + threshold;
        String phase = sorted ? "після сортування" : "до сортування";
        System.out.println("List: вибірка даних " + phase + ". Умова: " + conditionDescription);
        // назву операції будуємо до заміру, щоб склеювання рядка не потрапило у вимір
        String operationName = "вибірка даних: Vector<Long>, " + phase + ", умова: " + conditionDescription;
        long timeStart = System.nanoTime();
        List<Long> matches;
        if (!sorted) {
            // Невпорядковані дані: filter() перевіряє кожне входження.
            matches = values.stream()
                    .filter(value -> value > threshold)
                    .toList();
        } else {
            // Впорядковані за зростанням дані: dropWhile() відкидає початкові значення <= threshold.
            matches = values.stream()
                    .dropWhile(value -> value.compareTo(threshold) <= 0)
                    .toList();
        }
        PerformanceTracker.displayOperationTime(timeStart, operationName);
        // Друк результатів не входить у виміряний час пошуку.
        matches.forEach(System.out::println);
        int count = matches.size();
        System.out.println("У List знайдено " + count + " входжень (повтори враховано). Умова: " + conditionDescription + ".");
        return count;
    }
    // END CONDITION
}
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.ListIterator;
import java.util.Vector;

public class BasicDataOperationsUsingList {
    private boolean listSorted = false;
    private boolean arraySorted = false;
    private Long valueToSearch;
    private Long[] valueArray;
    private List<Long> valueList;

    BasicDataOperationsUsingList(Long valueToSearch, Long[] valueArray) {
        this.valueToSearch = valueToSearch;
        this.valueArray = valueArray.clone();
        this.valueList = new Vector<>(Arrays.asList(valueArray));
    }

    public void executeDataOperations(Long threshold) {
        System.out.println("List: до сортування");
        analyzeCondition(valueList, listSorted, threshold);
        findInList();
        locateMinMaxInList();

        sortList();
        System.out.println("List: після сортування");
        analyzeCondition(valueList, listSorted, threshold);

        findInList();
        locateMinMaxInList();

        System.out.println("Масив: до сортування");
        analyzeCondition(valueArray, arraySorted, threshold);
        findInArray();
        locateMinMaxInArray();

        performArraySorting();
        System.out.println("Масив: після сортування");
        analyzeCondition(valueArray, arraySorted, threshold);

        findInArray();
        locateMinMaxInArray();

        DataFileHandler.writeArrayToFile(valueList.toArray(new Long[0]), BasicDataOperations.SORTED_FILE_PREFIX + ".list.data");
    }

    void performArraySorting() {
        long timeStart = System.nanoTime();
        Arrays.sort(valueArray);
        arraySorted = true;
        PerformanceTracker.displayOperationTime(timeStart, "сортування масиву Long[]");
    }

    void findInArray() {
        String operationName = "пошук елемента '" + valueToSearch + "' в масивi Long[], " + (arraySorted ? "після сортування" : "до сортування");
        long timeStart = System.nanoTime();

        int position = -1;
        if (arraySorted) {
            position = Arrays.binarySearch(valueArray, valueToSearch);
        } else {
            for (int i = 0; i < valueArray.length; i++) {
                if (valueArray[i].compareTo(valueToSearch) == 0) {
                    position = i;
                    break;
                }
            }
        }

        PerformanceTracker.displayOperationTime(timeStart, operationName);

        if (position >= 0) {
            System.out.println("Елемент '" + valueToSearch + "' знайдено в масивi за позицією: " + position);
        } else {
            System.out.println("Елемент '" + valueToSearch + "' відсутній в масиві.");
        }
    }

    void locateMinMaxInArray() {
        if (valueArray == null || valueArray.length == 0) {
            System.out.println("Масив є пустим або не ініціалізованим.");
            return;
        }

        String operationName = "визначення мiнiмального i максимального значення в масивi Long[], " + (arraySorted ? "після сортування" : "до сортування");
        long timeStart = System.nanoTime();

        Long minValue = valueArray[0];
        Long maxValue = valueArray[0];

        if (arraySorted) {
            maxValue = valueArray[valueArray.length - 1];
        } else {
            for (Long currentValue : valueArray) {
                if (currentValue.compareTo(minValue) < 0) {
                    minValue = currentValue;
                }
                if (currentValue.compareTo(maxValue) > 0) {
                    maxValue = currentValue;
                }
            }
        }

        PerformanceTracker.displayOperationTime(timeStart, operationName);

        System.out.println("Найменше значення в масивi: " + minValue);
        System.out.println("Найбільше значення в масивi: " + maxValue);
    }

    void findInList() {
        String operationName = "пошук елемента '" + valueToSearch + "' в Vector<Long>, " + (listSorted ? "після сортування" : "до сортування");
        long timeStart = System.nanoTime();

        int position = -1;
        if (listSorted) {
            position = Collections.binarySearch(valueList, valueToSearch);
        } else {
            int index = 0;
            for (Long value : valueList) {
                if (value.compareTo(valueToSearch) == 0) {
                    position = index;
                    break;
                }
                index++;
            }
        }

        PerformanceTracker.displayOperationTime(timeStart, operationName);

        if (position >= 0) {
            System.out.println("Елемент '" + valueToSearch + "' знайдено в Vector за позицією: " + position);
        } else {
            System.out.println("Елемент '" + valueToSearch + "' відсутній в Vector.");
        }
    }

    void locateMinMaxInList() {
        if (valueList == null || valueList.isEmpty()) {
            System.out.println("Колекція Vector є пустою або не ініціалізованою.");
            return;
        }

        String operationName = "визначення мiнiмального i максимального значення в Vector<Long>, " + (listSorted ? "після сортування" : "до сортування");
        long timeStart = System.nanoTime();

        Long minValue;
        Long maxValue;

        if (listSorted) {
            minValue = valueList.get(0);
            maxValue = valueList.get(valueList.size() - 1);
        } else {
            minValue = Collections.min(valueList);
            maxValue = Collections.max(valueList);
        }

        PerformanceTracker.displayOperationTime(timeStart, operationName);

        System.out.println("Найменше значення в List: " + minValue);
        System.out.println("Найбільше значення в List: " + maxValue);
    }

    void sortList() {
        long timeStart = System.nanoTime();
        Collections.sort(valueList);
        listSorted = true;
        PerformanceTracker.displayOperationTime(timeStart, "сортування Vector<Long>");
    }

    // BEGIN CONDITION
    public int analyzeCondition(Long[] values, boolean sorted, Long threshold) {
        if (threshold == null) throw new IllegalArgumentException("Поріг не задано");
        String conditionDescription = "значення > " + threshold;
        String phase = sorted ? "після сортування" : "до сортування";
        System.out.println("Масив: вибірка даних " + phase + ". Умова: " + conditionDescription);
        String operationName = "вибірка даних: масив Long[], " + phase + ", умова: " + conditionDescription;
        long timeStart = System.nanoTime();
        Long[] matches;
        int count = 0;
        int inspected = 0;
        boolean usedBinarySearch = false;
        if (!sorted) {
            Long[] temp = new Long[values.length];
            for (Long value : values) {
                inspected++;
                if (value > threshold) temp[count++] = value;
            }
            matches = Arrays.copyOf(temp, count);
        } else {
            int index = Arrays.binarySearch(values, threshold);
            if (index >= 0) {
                while (index < values.length && values[index].compareTo(threshold) == 0) index++;
                matches = Arrays.copyOfRange(values, index, values.length);
                count = matches.length;
                usedBinarySearch = true;
            } else {
                Long[] temp = new Long[values.length];
                for (int i = values.length - 1; i >= 0; i--) {
                    Long value = values[i];
                    inspected++;
                    if (value <= threshold) break;
                    temp[count++] = value;
                }
                matches = Arrays.copyOf(temp, count);
            }
        }
        PerformanceTracker.displayOperationTime(timeStart, operationName);
        if (usedBinarySearch) {
            System.out.println("Межі вибірки знайдено методом Arrays.binarySearch()");
        } else {
            System.out.println("Переглянуто елементів: " + inspected);
        }
        System.out.println("У масиві знайдено " + count + " входжень (повтори враховано). Умова: " + conditionDescription + ".");
        DataFileHandler.writeArrayToFile(matches,
                BasicDataOperations.SELECTION_FILE_PREFIX + ".array." + (sorted ? "after" : "before") + ".data");
        return count;
    }

    public int analyzeCondition(List<Long> values, boolean sorted, Long threshold) {
        if (threshold == null) throw new IllegalArgumentException("Поріг не задано");
        String conditionDescription = "значення > " + threshold;
        String phase = sorted ? "після сортування" : "до сортування";
        System.out.println("List: вибірка даних " + phase + ". Умова: " + conditionDescription);
        String operationName = "вибірка даних: Vector<Long>, " + phase + ", умова: " + conditionDescription;
        long timeStart = System.nanoTime();
        List<Long> matches = new ArrayList<>();
        int count = 0;
        int inspected = 0;
        boolean usedBinarySearch = false;
        if (!sorted) {
            for (Long value : values) {
                inspected++;
                if (value > threshold) matches.add(value);
            }
            count = matches.size();
        } else {
            int index = Collections.binarySearch(values, threshold);
            if (index >= 0) {
                while (index < values.size() && values.get(index).compareTo(threshold) == 0) index++;
                matches = new ArrayList<>(values.subList(index, values.size()));
                count = matches.size();
                usedBinarySearch = true;
            } else {
                ListIterator<Long> cursor = values.listIterator(values.size());
                while (cursor.hasPrevious()) {
                    Long value = cursor.previous();
                    inspected++;
                    if (value <= threshold) break;
                    matches.add(value);
                }
                count = matches.size();
            }
        }
        PerformanceTracker.displayOperationTime(timeStart, operationName);
        if (usedBinarySearch) {
            System.out.println("Межі вибірки знайдено методом Collections.binarySearch()");
        } else {
            System.out.println("Переглянуто елементів: " + inspected);
        }
        System.out.println("У List знайдено " + count + " входжень (повтори враховано). Умова: " + conditionDescription + ".");
        DataFileHandler.writeArrayToFile(matches.toArray(new Long[0]),
                BasicDataOperations.SELECTION_FILE_PREFIX + ".list." + (sorted ? "after" : "before") + ".data");
        return count;
    }
    // END CONDITION
}

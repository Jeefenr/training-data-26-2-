import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.Arrays;
import java.util.stream.Collectors;

/**
 * Клас DataFileHandler управляє роботою з файлами даних Long.
 */
public class DataFileHandler {
    /**
     * Завантажує масив об'єктів Long з файлу.
     *
     * @param filePath Шлях до файлу з даними.
     * @return Масив об'єктів Long.
     */
    public static Long[] loadArrayFromFile(String filePath) {
        try (BufferedReader fileReader = new BufferedReader(new FileReader(filePath))) {
            return fileReader.lines()
                    // Видаляємо можливі невидимі символи та BOM
                    .map(currentLine -> currentLine.trim().replaceAll("^\\uFEFF", ""))
                    // Пропускаємо порожні рядки
                    .filter(currentLine -> !currentLine.isEmpty())
                    // Перетворюємо рядок на значення Long
                    .map(Long::valueOf)
                    // Збираємо елементи потоку в масив
                    .toArray(Long[]::new);
        } catch (IOException ioException) {
            throw new java.io.UncheckedIOException("Не вдалося прочитати " + filePath, ioException);
        }
    }

    /**
     * Зберігає масив об'єктів Long у файл.
     *
     * @param valueArray Масив об'єктів Long.
     * @param filePath Шлях до файлу для збереження.
     */
    public static void writeArrayToFile(Long[] valueArray, String filePath) {
        try (BufferedWriter fileWriter = new BufferedWriter(new FileWriter(filePath))) {
            // Перетворюємо кожне значення на рядок і з'єднуємо рядки розділювачем
            String content = Arrays.stream(valueArray)
                    .map(String::valueOf)
                    .collect(Collectors.joining(System.lineSeparator()));
            fileWriter.write(content);
            // Для порожнього масиву файл лишається порожнім
            if (valueArray.length > 0) {
                fileWriter.newLine();
            }
        } catch (IOException ioException) {
            throw new java.io.UncheckedIOException("Не вдалося записати " + filePath, ioException);
        }
    }
}
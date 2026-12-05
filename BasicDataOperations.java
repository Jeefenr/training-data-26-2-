/** Координатор пошуку точного значення та значень, більших за поріг. */
public class BasicDataOperations {
    static final String PATH_TO_DATA_FILE = "list/long.data";
    static final String SORTED_FILE_PREFIX = "list/long.sorted";
    static final String SELECTION_FILE_PREFIX = "list/long.selection";

    public static void main(String[] args) {
        if (args.length != 2 && args.length != 3) {
            System.err.println("Використання: java BasicDataOperations <значення> <поріг> [файл-даних]");
            System.err.println("Приклад: java BasicDataOperations 1096000000000000000 1000000000000000000");
            System.exit(1);
            return;
        }
        Long searched;
        Long threshold;
        try {
            searched = Long.valueOf(args[0]);
            threshold = Long.valueOf(args[1]);
        } catch (RuntimeException exception) {
            System.err.println("Некоректні аргументи: " + exception.getMessage());
            System.exit(1);
            return;
        }

        String file = args.length == 3 ? args[2] : PATH_TO_DATA_FILE;
        try {
            Long[] values = DataFileHandler.loadArrayFromFile(file);
            System.out.println("Точне значення для пошуку: " + searched);
            System.out.println("Завантажено значень: " + values.length);
            System.out.println("LIST");
            new BasicDataOperationsUsingList(searched, values).executeDataOperations(threshold);
            System.out.println("SET");
            new BasicDataOperationsUsingSet(searched, values).executeDataAnalysis();
            System.out.println("QUEUE");
            new BasicDataOperationsUsingQueue(searched, values).runDataProcessing();
        } catch (Exception exception) {
            System.err.println("Помилка обробки даних: " + exception.getMessage());
            System.exit(1);
        }
    }
}
import java.io.*;
import java.util.*;

public class Main {

    // ВКЛЮЧИТЕ/ВЫКЛЮЧИТЕ нужные методы отладки
    private static final boolean DEBUG_MODE = true;      // вывод отладочной информации
    private static final boolean LOG_TO_FILE = true;     // запись лога в файл
    private static final boolean SHOW_PROGRESS = true;   // показывать прогресс

    private static PrintWriter logWriter;
    private static long startTime;
    private static int operations = 0;

    public static void main(String[] args) {
        startTime = System.currentTimeMillis();

        // Инициализация логгера
        if (LOG_TO_FILE) {
            try {
                logWriter = new PrintWriter(new FileWriter("debug.log", true));
                log("=== ЗАПУСК ПРОГРАММЫ ===");
            } catch (IOException e) {
                System.err.println("Не удалось создать лог-файл");
            }
        }

        String filePath = "C:\\Users\\Админ\\Desktop\\26.txt";

        try {
            // ===== 1. ЧТЕНИЕ ФАЙЛА =====
            log("Чтение файла: " + filePath);

            File file = new File(filePath);
            if (!file.exists()) {
                System.err.println("ОШИБКА: Файл не найден!");
                log("ОШИБКА: Файл не найден!");
                return;
            }

            BufferedReader reader = new BufferedReader(new FileReader(file));
            String firstLine = reader.readLine();

            if (firstLine == null || firstLine.trim().isEmpty()) {
                System.err.println("ОШИБКА: Файл пуст!");
                log("ОШИБКА: Файл пуст!");
                return;
            }

            String[] parts = firstLine.trim().split("\\s+");
            int S = Integer.parseInt(parts[0]);
            int N = Integer.parseInt(parts[1]);

            log("S=" + S + ", N=" + N);
            debug("Параметры: свободное место=" + S + ", файлов=" + N);

            // Читаем файлы
            int[] files = new int[N];
            int actualCount = 0;

            for (int i = 0; i < N; i++) {
                String line = reader.readLine();
                if (line == null) break;

                try {
                    files[actualCount] = Integer.parseInt(line.trim());
                    actualCount++;
                } catch (NumberFormatException e) {
                    log("ОШИБКА: Неверный формат в строке " + (i+2));
                }
            }
            reader.close();

            // Обрезаем массив до реального количества
            int[] a = Arrays.copyOf(files, actualCount);
            log("Прочитано файлов: " + a.length);

            // ===== 2. ВЫВОД СТАТИСТИКИ ДО СОРТИРОВКИ =====
            if (DEBUG_MODE) {
                System.out.println("\n=== ДО СОРТИРОВКИ ===");
                System.out.println("Всего файлов: " + a.length);
                System.out.println("Минимальный: " + findMin(a));
                System.out.println("Максимальный: " + findMax(a));
                System.out.println("Средний: " + (findSum(a) / a.length));

                // Показываем первые 10 файлов
                System.out.print("Первые 10 файлов: ");
                for (int i = 0; i < Math.min(10, a.length); i++) {
                    System.out.print(a[i] + " ");
                }
                System.out.println();
            }

            // ===== 3. СОРТИРОВКА =====
            log("Начинаем сортировку...");
            debug("Сортировка " + a.length + " элементов");

            int swaps = 0;
            int comparisons = 0;

            // Пузырьковая сортировка
            for (int i = 0; i < a.length - 1; i++) {
                for (int j = i + 1; j < a.length; j++) {
                    comparisons++;
                    if (a[i] > a[j]) {
                        int temp = a[i];
                        a[i] = a[j];
                        a[j] = temp;
                        swaps++;
                    }

                    // Показываем прогресс каждые 10000 операций
                    if (SHOW_PROGRESS && (comparisons % 10000 == 0)) {
                        System.out.print(".");
                        if (comparisons % 100000 == 0) {
                            System.out.println(" " + comparisons + " сравнений");
                        }
                    }
                }

                // Логируем прогресс каждые 100 итераций
                if (i % 100 == 0) {
                    log("Сортировка: итерация " + i + "/" + (a.length-1));
                }
            }

            System.out.println(); // Новая строка после точек

            log("Сортировка завершена. Сравнений: " + comparisons + ", Обменов: " + swaps);
            debug("Сравнений: " + comparisons + ", Обменов: " + swaps);

            // ===== 4. ВЫВОД СТАТИСТИКИ ПОСЛЕ СОРТИРОВКИ =====
            if (DEBUG_MODE) {
                System.out.println("\n=== ПОСЛЕ СОРТИРОВКИ ===");
                System.out.print("Первые 10 отсортированных: ");
                for (int i = 0; i < Math.min(10, a.length); i++) {
                    System.out.print(a[i] + " ");
                }
                System.out.println();
            }

            // ===== 5. ПОИСК МАКСИМАЛЬНОГО КОЛИЧЕСТВА =====
            log("Поиск максимального количества файлов...");

            int sum = 0;
            int count = 0;

            // Жадный алгоритм - берем самые маленькие
            for (int i = 0; i < a.length; i++) {
                if (sum + a[i] <= S) {
                    sum += a[i];
                    count++;
                    debug("Добавлен файл " + a[i] + " (сумма=" + sum + ", файлов=" + count + ")");
                } else {
                    log("Остановка на файле " + a[i] + " (не помещается)");
                    break;
                }
            }

            log("Найдено файлов: " + count + ", сумма: " + sum);
            debug("Максимальное количество файлов: " + count);

            // ===== 6. ЗАМЕНА ПОСЛЕДНЕГО ФАЙЛА =====
            if (count > 0) {
                int lastFileIndex = count - 1;
                int lastFile = a[lastFileIndex];
                int maxFile = lastFile;

                log("Последний выбранный файл: " + lastFile);
                debug("Пытаемся заменить файл " + lastFile + " на больший");

                // Ищем максимальный файл для замены
                for (int i = count; i < a.length; i++) {
                    if ((sum - lastFile) + a[i] <= S) {
                        if (a[i] > maxFile) {
                            maxFile = a[i];
                            debug("Найден больший файл: " + a[i]);
                        }
                    }
                }

                if (maxFile != lastFile) {
                    sum = sum - lastFile + maxFile;
                    log("Замена выполнена! Новый файл: " + maxFile + ", сумма: " + sum);
                } else {
                    log("Замена не выполнена");
                }

                // ===== 7. ВЫВОД РЕЗУЛЬТАТА =====
                System.out.println("\n========================================");
                System.out.println("РЕЗУЛЬТАТ:");
                System.out.println("  Количество файлов: " + count);
                System.out.println("  Максимальный размер: " + maxFile);
                System.out.println("  Итоговая сумма: " + sum);
                System.out.println("========================================");

                log("=== РЕЗУЛЬТАТ ===");
                log("Количество: " + count);
                log("Максимальный файл: " + maxFile);
                log("Сумма: " + sum);

            } else {
                System.out.println("Нет файлов для архивации");
                log("Нет файлов для архивации");
            }

            // ===== 8. ВРЕМЯ ВЫПОЛНЕНИЯ =====
            long endTime = System.currentTimeMillis();
            System.out.println("\nВремя выполнения: " + (endTime - startTime) + " мс");
            log("Время выполнения: " + (endTime - startTime) + " мс");

            // ===== 9. HEAP DUMP (информация о памяти) =====
            if (DEBUG_MODE) {
                Runtime runtime = Runtime.getRuntime();
                System.out.println("\n=== ИНФОРМАЦИЯ О ПАМЯТИ ===");
                System.out.println("Используется: " + (runtime.totalMemory() - runtime.freeMemory()) / 1024 + " KB");
                System.out.println("Всего выделено: " + runtime.totalMemory() / 1024 + " KB");
                System.out.println("Максимум: " + runtime.maxMemory() / 1024 + " KB");

                log("Память: используется=" + ((runtime.totalMemory() - runtime.freeMemory()) / 1024) + " KB");
            }

        } catch (FileNotFoundException e) {
            System.err.println("ОШИБКА: Файл не найден!");
            log("ОШИБКА: FileNotFoundException - " + e.getMessage());
        } catch (IOException e) {
            System.err.println("ОШИБКА: Проблема с чтением файла!");
            log("ОШИБКА: IOException - " + e.getMessage());
        } catch (NumberFormatException e) {
            System.err.println("ОШИБКА: Неверный формат числа в файле!");
            log("ОШИБКА: NumberFormatException - " + e.getMessage());
        } catch (Exception e) {
            System.err.println("НЕИЗВЕСТНАЯ ОШИБКА: " + e.getMessage());
            log("ОШИБКА: " + e.getClass().getName() + " - " + e.getMessage());
            e.printStackTrace();
        } finally {
            if (logWriter != null) {
                log("=== ЗАВЕРШЕНИЕ ПРОГРАММЫ ===");
                logWriter.close();
            }
        }
    }

    // ===== ВСПОМОГАТЕЛЬНЫЕ МЕТОДЫ =====

    // Логирование
    private static void log(String message) {
        String timestamp = new java.text.SimpleDateFormat("HH:mm:ss").format(new Date());
        String logMessage = "[" + timestamp + "] " + message;

        System.out.println("[LOG] " + logMessage);

        if (logWriter != null) {
            logWriter.println(logMessage);
            logWriter.flush();
        }
    }

    // Отладочный вывод
    private static void debug(String message) {
        if (DEBUG_MODE) {
            System.out.println("[DEBUG] " + message);
        }
    }

    // Поиск минимума
    private static int findMin(int[] arr) {
        int min = arr[0];
        for (int val : arr) {
            if (val < min) min = val;
        }
        return min;
    }

    // Поиск максимума
    private static int findMax(int[] arr) {
        int max = arr[0];
        for (int val : arr) {
            if (val > max) max = val;
        }
        return max;
    }

    // Сумма
    private static int findSum(int[] arr) {
        int sum = 0;
        for (int val : arr) {
            sum += val;
        }
        return sum;
    }
}
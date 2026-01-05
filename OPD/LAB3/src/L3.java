import java.util.Scanner;
import java.text.DecimalFormat;

public class L3 {

    // Формат для вывода чисел с 2 знаками после запятой
    private static final DecimalFormat df = new DecimalFormat("#,##0.00");

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);

        System.out.println("=== АНАЛИЗ ПРОЕКТА ПО МЕТОДИКЕ C/SCSC (EVM) ===\n");

        try {
            // Ввод данных
            double BAC = getPositiveInput(scanner, "Введите общий бюджет проекта (BAC) в у.е.: ");
            double T = getPositiveInput(scanner, "Введите плановый срок выполнения (месяцев): ");
            double t = getPositiveInput(scanner, "Введите текущий момент времени (месяцев): ");
            double percentComplete = getPercentInput(scanner, "Введите степень готовности проекта (%): ");
            double AC = getPositiveInput(scanner, "Введите фактические расходы на текущий момент (AC) в у.е.: ");

            // Проверка корректности времени
            if (t > T) {
                System.out.println("\n⚠️  Внимание: Текущее время превышает плановый срок проекта!");
            }

            // Расчет показателей
            EVMResult result = calculateEVM(BAC, T, t, percentComplete, AC);

            // Вывод результатов
            printResults(result);

        } catch (Exception e) {
            System.out.println("\n❌ Ошибка: " + e.getMessage());
        } finally {
            scanner.close();
        }
    }

    /**
     * Класс для хранения результатов расчетов
     */
    static class EVMResult {
        double PV;      // Плановый объем
        double EV;      // Освоенный объем
        double AC;      // Фактические затраты
        double SV;      // Отклонение по срокам
        double CV;      // Отклонение по стоимости
        double SPI;     // Индекс выполнения расписания
        double CPI;     // Индекс выполнения стоимости
        double EAC;     // Прогноз на завершение
        double VAC;     // Отклонение при завершении

        public EVMResult(double PV, double EV, double AC) {
            this.PV = PV;
            this.EV = EV;
            this.AC = AC;

            // Расчет отклонений
            this.SV = EV - PV;
            this.CV = EV - AC;

            // Расчет индексов (с проверкой деления на 0)
            this.SPI = (PV != 0) ? EV / PV : 0;
            this.CPI = (AC != 0) ? EV / AC : 0;

            // Расчет прогнозов
            this.EAC = (CPI != 0) ? this.EV / CPI : Double.POSITIVE_INFINITY;
            this.VAC = this.EV - this.EAC;
        }
    }

    /**
     * Основная функция расчета показателей EVM
     */
    public static EVMResult calculateEVM(double BAC, double T, double t,
                                         double percentComplete, double AC) {

        // 1. Расчет планового объема (PV)
        double PV = (t / T) * BAC;

        // 2. Расчет освоенного объема (EV)
        double EV = (percentComplete / 100) * BAC;

        return new EVMResult(PV, EV, AC);
    }

    /**
     * Вывод результатов в удобном формате
     */
    public static void printResults(EVMResult result) {
        System.out.println("\n" + "=".repeat(60));
        System.out.println("РЕЗУЛЬТАТЫ АНАЛИЗА C/SCSC");
        System.out.println("=".repeat(60));

        System.out.println("\n1. БАЗОВЫЕ ПОКАЗАТЕЛИ:");
        System.out.printf("   • PV (Плановый объем)          = %s у.е.\n", df.format(result.PV));
        System.out.printf("   • EV (Освоенный объем)         = %s у.е.\n", df.format(result.EV));
        System.out.printf("   • AC (Фактические затраты)     = %s у.е.\n", df.format(result.AC));

        System.out.println("\n2. ОТКЛОНЕНИЯ:");
        System.out.printf("   • SV (Отклонение по срокам)    = %s у.е.\n",
                formatWithSign(result.SV));
        System.out.printf("   • CV (Отклонение по бюджету)   = %s у.е.\n",
                formatWithSign(result.CV));

        System.out.println("\n3. ИНДЕКСЫ ЭФФЕКТИВНОСТИ:");
        System.out.printf("   • SPI (Индекс расписания)      = %s\n",
                formatIndex(result.SPI));
        System.out.printf("   • CPI (Индекс стоимости)       = %s\n",
                formatIndex(result.CPI));

        System.out.println("\n4. ПРОГНОЗЫ:");
        System.out.printf("   • EAC (Прогноз стоимости)      = %s у.е.\n",
                df.format(result.EAC));
        System.out.printf("   • VAC (Прогноз отклонения)     = %s у.е.\n",
                formatWithSign(result.VAC));

        System.out.println("\n5. ВЫВОДЫ:");
        printConclusions(result);
    }

    /**
     * Форматирование чисел со знаком
     */
    private static String formatWithSign(double value) {
        String sign = value >= 0 ? "+" : "";
        return sign + df.format(value);
    }

    /**
     * Форматирование индексов с цветовой индикацией
     */
    private static String formatIndex(double index) {
        String colorIndicator = "";
        if (index >= 1.0) {
            colorIndicator = "✅ ";  // Хорошо
        } else if (index >= 0.9) {
            colorIndicator = "⚠️  "; // Внимание
        } else {
            colorIndicator = "❌ ";  // Плохо
        }
        return colorIndicator + df.format(index);
    }

    /**
     * Формулировка выводов на основе результатов
     */
    private static void printConclusions(EVMResult result) {
        // Анализ сроков
        if (result.SPI > 1.0) {
            System.out.println("   • СРОКИ: Проект опережает график");
        } else if (result.SPI == 1.0) {
            System.out.println("   • СРОКИ: Проект выполняется по графику");
        } else if (result.SPI >= 0.9) {
            System.out.println("   • СРОКИ: Незначительное отставание от графика");
        } else if (result.SPI >= 0.8) {
            System.out.println("   • СРОКИ: Существенное отставание от графика");
        } else {
            System.out.println("   • СРОКИ: Критическое отставание от графика!");
        }

        // Анализ бюджета
        if (result.CPI > 1.0) {
            System.out.println("   • БЮДЖЕТ: Проект укладывается в бюджет с экономией");
        } else if (result.CPI == 1.0) {
            System.out.println("   • БЮДЖЕТ: Проект выполняется по бюджету");
        } else if (result.CPI >= 0.9) {
            System.out.println("   • БЮДЖЕТ: Незначительный перерасход бюджета");
        } else if (result.CPI >= 0.8) {
            System.out.println("   • БЮДЖЕТ: Существенный перерасход бюджета");
        } else {
            System.out.println("   • БЮДЖЕТ: Критический перерасход бюджета!");
        }

        // Общая оценка
        if (result.SPI >= 1.0 && result.CPI >= 1.0) {
            System.out.println("   • ОБЩАЯ ОЦЕНКА: Проект успешен 🎉");
        } else if (result.SPI >= 0.9 && result.CPI >= 0.9) {
            System.out.println("   • ОБЩАЯ ОЦЕНКА: Проект в допустимых пределах");
        } else if (result.SPI >= 0.8 && result.CPI >= 0.8) {
            System.out.println("   • ОБЩАЯ ОЦЕНКА: Проект требует корректировок");
        } else {
            System.out.println("   • ОБЩАЯ ОЦЕНКА: Проект в кризисном состоянии! Требуются срочные меры!");
        }
    }

    /**
     * Ввод положительного числа
     */
    private static double getPositiveInput(Scanner scanner, String message) {
        double value;
        while (true) {
            System.out.print(message);
            try {
                value = Double.parseDouble(scanner.nextLine());
                if (value >= 0) {
                    return value;
                } else {
                    System.out.println("⚠️  Значение должно быть неотрицательным. Попробуйте снова.");
                }
            } catch (NumberFormatException e) {
                System.out.println("⚠️  Ошибка ввода. Введите число.");
            }
        }
    }

    /**
     * Ввод процента (0-100)
     */
    private static double getPercentInput(Scanner scanner, String message) {
        double value;
        while (true) {
            value = getPositiveInput(scanner, message);
            if (value <= 100) {
                return value;
            } else {
                System.out.println("⚠️  Процент не может превышать 100%. Попробуйте снова.");
            }
        }
    }
}
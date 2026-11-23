import java.util.NoSuchElementException;
import java.util.Scanner;

public class Calculator {

    private static final String RESET_COMMAND = "c";
    private static final String STOP_COMMAND = "s";

    private final Scanner scanner = new Scanner(System.in);

    public static void main(String[] args) {
        Calculator calculator = new Calculator();
        try {
            calculator.run();
        } catch (NoSuchElementException exception) {
            System.out.println();
        }
        System.out.println("Калькулятор выключен.");
    }

    public void run() {
        printHelp();
        double result = readNumber("Введите первое число: ");

        while (true) {
            System.out.print("Введите операцию или команду: ");
            String input = scanner.next();

            if (input.equalsIgnoreCase(STOP_COMMAND)) {
                return;
            }
            if (input.equalsIgnoreCase(RESET_COMMAND)) {
                System.out.println("Результат обнулён, начинаем заново.");
                result = readNumber("Введите первое число: ");
                continue;
            }
            if (!isSupportedOperation(input)) {
                System.out.println("Неподдерживаемая операция: " + input);
                continue;
            }

            char operation = input.charAt(0);
            double secondOperand = readNumber("Введите второе число: ");

            if (operation == '/' && secondOperand == 0) {
                System.out.println("Ошибка: деление на ноль. Текущий результат: " + result);
                continue;
            }

            result = calculate(result, operation, secondOperand);
            System.out.println("Результат: " + result);
        }
    }

    private void printHelp() {
        System.out.println("Калькулятор");
        System.out.println("Операции: + - * /");
        System.out.println("Команды вместо операции: C — сброс, S — выключение");
    }

    private double readNumber(String prompt) {
        while (true) {
            System.out.print(prompt);
            String input = scanner.next();
            try {
                double number = Double.parseDouble(input.replace(',', '.'));
                if (Double.isFinite(number)) {
                    return number;
                }
            } catch (NumberFormatException ignored) {
            }
            System.out.println("Ошибка: \"" + input + "\" не является числом.");
        }
    }

    private boolean isSupportedOperation(String input) {
        return input.length() == 1 && "+-*/".indexOf(input.charAt(0)) >= 0;
    }

    private double calculate(double firstOperand, char operation, double secondOperand) {
        switch (operation) {
            case '+':
                return firstOperand + secondOperand;
            case '-':
                return firstOperand - secondOperand;
            case '*':
                return firstOperand * secondOperand;
            case '/':
                return firstOperand / secondOperand;
            default:
                throw new IllegalArgumentException("Неподдерживаемая операция: " + operation);
        }
    }
}

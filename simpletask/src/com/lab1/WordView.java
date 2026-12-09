package com.lab1;

public class WordView {

    public void printText(String text) {
        System.out.println("\n=== Поточний рядок ===");
        System.out.println("\"" + text + "\"");
    }

    public void printWords(String[] words, String headerMessage) {
        System.out.println("\n=== " + headerMessage + " ===");
        if (words == null || words.length == 0) {
            System.out.println("Слів за вказаним критерієм не знайдено.");
            return;
        }
        System.out.println("Масив String (" + words.length + " ел.): " + toArrayString(words));
    }

    public void printAnalysis(String[] words, WordService service) {
        System.out.println("\n=== Аналіз кожного слова ===");
        if (words.length == 0) {
            System.out.println("Рядок не містить слів.");
            return;
        }
        System.out.println("-----------------------------------------------------------");
        System.out.printf("| %-3s | %-20s | %-26s |%n", "№", "Слово", "Результат");
        System.out.println("-----------------------------------------------------------");
        for (int i = 0; i < words.length; i++) {
            String repeated = service.findRepeatedChars(words[i]);
            String result = repeated.isEmpty()
                    ? "усі символи різні"
                    : "повтор: " + repeated;
            System.out.printf("| %-3d | %-20s | %-26s |%n", i + 1, words[i], result);
        }
        System.out.println("-----------------------------------------------------------");
    }

    public void printMenu() {
        System.out.println("\n--- МЕНЮ ---");
        System.out.println("1. Показати поточний рядок і масив слів");
        System.out.println("2. Ввести новий рядок");
        System.out.println("3. Знайти слова, які складаються тільки з різних символів");
        System.out.println("4. Показати аналіз кожного слова");
        System.out.println("0. Вихід");
        System.out.print("Оберіть дію: ");
    }

    public void printMessage(String message) {
        System.out.println(message);
    }

    private String toArrayString(String[] words) {
        StringBuilder sb = new StringBuilder("[");
        for (int i = 0; i < words.length; i++) {
            if (i > 0) sb.append(", ");
            sb.append(words[i]);
        }
        return sb.append("]").toString();
    }
}

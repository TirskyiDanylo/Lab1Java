package com.lab1;

import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        String text = "Java програма world  letter\tкіт  apple   sky  Україна  код";

        WordService service = new WordService();
        WordView view = new WordView();
        Scanner scanner = new Scanner(System.in);

        view.printText(text);
        view.printWords(service.splitWords(text), "Початковий масив слів");

        boolean running = true;
        while (running) {
            view.printMenu();
            String choice = scanner.nextLine();
            switch (choice) {
                case "1":
                    view.printText(text);
                    view.printWords(service.splitWords(text), "Масив слів");
                    break;
                case "2":
                    System.out.print("Введіть рядок зі словами: ");
                    String input = scanner.nextLine();
                    if (input.trim().isEmpty()) {
                        view.printMessage("Помилка: рядок не може бути порожнім!");
                    } else {
                        text = input;
                        view.printMessage("Рядок успішно змінено.");
                    }
                    break;
                case "3":
                    String[] result = service.findWordsWithUniqueChars(text);
                    view.printWords(result, "Слова, які складаються тільки з різних символів");
                    break;
                case "4":
                    view.printAnalysis(service.splitWords(text), service);
                    break;
                case "0":
                    running = false;
                    view.printMessage("Роботу програми завершено.");
                    break;
                default:
                    view.printMessage("Невірний вибір. Спробуйте ще раз.");
            }
        }
        scanner.close();
    }
}

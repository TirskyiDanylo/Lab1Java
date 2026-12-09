# Мова програмування Java - Лабораторна робота №1

Виконав: Тірський Д.С., група ІО-45, варіант 5.

**Мета роботи** - здобути досвід роботи з Java Development Kit та обраним інтегрованим середовищем розробки при практичному вирішенні обраного завдання, ознайомитись з процесом виконання Java програм.

## Simple Task (варіант 5)
Знайти слова, які складаються тільки з різних символів. На вхід поступає рядок зі словами, на виході - масив String.

```
cd simpletask
javac -encoding UTF-8 -d out src/com/lab1/*.java
java -cp out com.lab1.Main
```

## Hard Task
Власний class loader, який «на льоту» підвантажує зміни, зроблені в `TestModule.java`.

```
cd hardtask
javac -encoding UTF-8 -d bin src/*.java
java -cp bin HotReloadApp module
```
Програму можна запускати і з кореня репозиторію (`java -cp hardtask/bin HotReloadApp`) — каталог `hardtask/module` буде знайдено автоматично.

Після запуску змініть рядок у `module/TestModule.java` і збережіть файл — програма сама перекомпілює клас і виведе нове повідомлення.

## Структура
```
simpletask/src/com/lab1/  WordService.java, WordView.java, Main.java
hardtask/src/             ReloadingClassLoader.java, HotReloadApp.java
hardtask/module/          TestModule.java
```

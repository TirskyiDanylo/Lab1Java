import javax.tools.JavaCompiler;
import javax.tools.ToolProvider;
import java.nio.file.*;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

/**
 * Hard Task: програма "висить" у пам'яті, стежить за файлом TestModule.java.
 * При зміні файлу: перекомпілює його, завантажує новий байт-код через
 * новий екземпляр ReloadingClassLoader, створює об'єкт і виводить System.out.println(t).
 *
 * Запуск: java HotReloadApp [каталог_з_TestModule.java]   (за замовчуванням ./module)
 */
public class HotReloadApp {

    private static final String CLASS_NAME = "TestModule";
    private static final DateTimeFormatter TIME = DateTimeFormatter.ofPattern("HH:mm:ss");

    public static void main(String[] args) throws Exception {
        Path sourceDir = Paths.get(args.length > 0 ? args[0] : "module");
        // запуск з кореня репозиторію (типово для IDE) — шукаємо hardtask/module
        if (args.length == 0 && !Files.isDirectory(sourceDir)) {
            sourceDir = Paths.get("hardtask", "module");
        }
        Path sourceFile = sourceDir.resolve(CLASS_NAME + ".java");
        if (!Files.isRegularFile(sourceFile)) {
            System.err.println("Файл не знайдено: " + sourceFile.toAbsolutePath());
            System.err.println("Вкажіть каталог з TestModule.java: java HotReloadApp <каталог>");
            return;
        }
        Path classesDir = sourceDir.resolve("out");
        Files.createDirectories(classesDir);

        JavaCompiler compiler = ToolProvider.getSystemJavaCompiler();
        if (compiler == null) {
            System.err.println("Компілятор недоступний: запускайте програму через JDK, а не JRE.");
            return;
        }

        System.out.println("Стежу за файлом: " + sourceFile);
        System.out.println("Змініть TestModule.java і збережіть — нова версія завантажиться автоматично.");
        System.out.println("Для виходу натисніть Ctrl+C.\n");

        // перше завантаження
        reload(compiler, sourceFile, classesDir);

        // WatchService — механізм ОС для відстеження змін у каталозі
        try (WatchService watcher = FileSystems.getDefault().newWatchService()) {
            sourceDir.register(watcher,
                    StandardWatchEventKinds.ENTRY_MODIFY,
                    StandardWatchEventKinds.ENTRY_CREATE);

            long lastModified = Files.getLastModifiedTime(sourceFile).toMillis();

            while (true) {                               // програма "висить" у пам'яті
                WatchKey key = watcher.take();           // чекаємо на подію
                boolean ourFileChanged = false;
                for (WatchEvent<?> event : key.pollEvents()) {
                    Path changed = (Path) event.context();
                    if (changed != null && changed.toString().equals(CLASS_NAME + ".java")) {
                        ourFileChanged = true;
                    }
                }
                key.reset();

                if (ourFileChanged) {
                    Thread.sleep(200);                   // даємо редактору дописати файл
                    long modified = Files.getLastModifiedTime(sourceFile).toMillis();
                    if (modified != lastModified) {      // відсікаємо повторні події
                        lastModified = modified;
                        reload(compiler, sourceFile, classesDir);
                    }
                }
            }
        }
    }

    /** Компілює TestModule.java, завантажує клас новим завантажувачем і друкує об'єкт. */
    private static void reload(JavaCompiler compiler, Path sourceFile, Path classesDir) {
        String time = LocalTime.now().format(TIME);
        System.out.println("[" + time + "] Компіляція " + sourceFile.getFileName() + " ...");

        int result = compiler.run(null, null, null,
                "-d", classesDir.toString(), sourceFile.toString());
        if (result != 0) {
            System.out.println("[" + time + "] Помилка компіляції — залишається попередня версія.\n");
            return;
        }

        try {
            // новий завантажувач на кожне перезавантаження => нова версія класу
            ReloadingClassLoader loader = new ReloadingClassLoader(
                    classesDir, CLASS_NAME, HotReloadApp.class.getClassLoader());
            Class<?> clazz = loader.loadClass(CLASS_NAME);
            Object t = clazz.getDeclaredConstructor().newInstance();

            System.out.println("[" + time + "] Клас завантажено (loader@"
                    + Integer.toHexString(System.identityHashCode(loader)) + ")");
            System.out.println(t);                       // викликає t.toString()
            System.out.println();
        } catch (Exception e) {
            System.out.println("[" + time + "] Помилка завантаження: " + e + "\n");
        }
    }
}

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Власний завантажувач класів.
 * Клас TestModule він завантажує САМ (з файлу .class у вказаному каталозі),
 * не делегуючи батьківському завантажувачу. Усі інші класи (String, Object, ...)
 * завантажуються стандартно через батьківський завантажувач.
 *
 * Кожен новий екземпляр ReloadingClassLoader — це новий "простір імен" у JVM,
 * тому той самий клас TestModule можна завантажити повторно (нову версію).
 */
public class ReloadingClassLoader extends ClassLoader {

    private final Path classesDir;   // каталог зі скомпільованими .class
    private final String targetName; // ім'я класу, який перезавантажуємо

    public ReloadingClassLoader(Path classesDir, String targetName, ClassLoader parent) {
        super(parent);
        this.classesDir = classesDir;
        this.targetName = targetName;
    }

    @Override
    protected Class<?> loadClass(String name, boolean resolve) throws ClassNotFoundException {
        synchronized (getClassLoadingLock(name)) {
            if (!name.equals(targetName)) {
                // чужі класи — стандартна модель делегування
                return super.loadClass(name, resolve);
            }
            Class<?> c = findLoadedClass(name);
            if (c == null) {
                c = findClass(name);
            }
            if (resolve) {
                resolveClass(c);
            }
            return c;
        }
    }

    @Override
    protected Class<?> findClass(String name) throws ClassNotFoundException {
        Path classFile = classesDir.resolve(name.replace('.', '/') + ".class");
        try {
            byte[] bytes = Files.readAllBytes(classFile);       // читаємо байт-код
            return defineClass(name, bytes, 0, bytes.length);   // перетворюємо байти на клас
        } catch (IOException e) {
            throw new ClassNotFoundException("Не вдалося прочитати " + classFile, e);
        }
    }
}

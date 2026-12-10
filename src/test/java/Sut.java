import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.net.URL;
import java.net.URLClassLoader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Paths;
import java.util.Arrays;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.fail;

/**
 * Grader helper. Loads the student's classes by name through a fresh class loader,
 * so that (1) a missing class or method fails only the checks that need it, and
 * (2) every test starts with the static counter reset.
 */
final class Sut {

    @FunctionalInterface
    interface Action { void run() throws Throwable; }

    /** Required package of every class in this problem. */
    static final Map<String, String> PACKAGE_OF = Spec.PACKAGE_OF;

    /** Fully qualified name for a simple class name of this problem (others unchanged). */
    static String fqn(String name) {
        String pkg = PACKAGE_OF.get(name);
        return pkg == null ? name : pkg + "." + name;
    }

    private final ClassLoader loader;

    Sut() {
        try {
            URL classes = Paths.get("target", "classes").toUri().toURL();
            loader = new URLClassLoader(new URL[]{classes}, ClassLoader.getPlatformClassLoader());
        } catch (Exception e) {
            throw new IllegalStateException(e);
        }
    }

    // ---------- classes ----------

    Class<?> cls(String name) {
        String full = fqn(name);
        try {
            return Class.forName(full, true, loader);
        } catch (ClassNotFoundException | NoClassDefFoundError e) {
            String simple = full.substring(full.lastIndexOf('.') + 1);
            String found = findCompiled(simple);
            if (found != null) {
                fail("Class '" + simple + "' is in package '" + found + "' but must be in package '"
                        + full.substring(0, Math.max(0, full.lastIndexOf('.'))) + "'. Fix its package statement and folder.");
            }
            fail("Class '" + full + "' was not found. Create " + simple + ".java in src/main/java/"
                    + full.replace('.', '/').replace("/" + simple, "") + "/ with the statement: package "
                    + full.substring(0, Math.max(0, full.lastIndexOf('.'))) + ";");
            return null;
        }
    }

    /** Looks for a compiled class with this simple name anywhere in target/classes. */
    private static String findCompiled(String simple) {
        java.nio.file.Path root = Paths.get("target", "classes");
        if (!java.nio.file.Files.isDirectory(root)) return null;
        try (Stream<java.nio.file.Path> files = java.nio.file.Files.walk(root)) {
            return files.filter(f -> f.getFileName().toString().equals(simple + ".class"))
                    .map(f -> {
                        java.nio.file.Path parent = root.relativize(f).getParent();
                        return parent == null ? "(default package)" : parent.toString().replace(java.io.File.separatorChar, '.');
                    })
                    .findFirst().orElse(null);
        } catch (java.io.IOException e) {
            return null;
        }
    }

    // ---------- constructors ----------

    Constructor<?> ctor(String className, Class<?>... types) {
        Class<?> c = cls(className);
        try {
            Constructor<?> k = c.getConstructor(types);
            return k;
        } catch (NoSuchMethodException e) {
            fail("Class '" + className + "' needs a public constructor " + className + "(" + names(types) + ").");
            return null;
        }
    }

    Object make(String className, Class<?>[] types, Object... args) throws Throwable {
        Constructor<?> k = ctor(className, types);
        try {
            return k.newInstance(args);
        } catch (InvocationTargetException e) {
            throw e.getCause();
        }
    }

    /** Creates sub-class number i of the problem with the given constructor arguments. */
    Object sub(int i, Object[] args) throws Throwable {
        return make(Spec.SUBS[i], Spec.SUB_CTOR[i], args);
    }

    Object sub(Object[] row) throws Throwable {
        return sub((Integer) row[0], (Object[]) row[1]);
    }

    // ---------- methods ----------

    Method method(Class<?> c, String name, Class<?>... types) {
        try {
            return c.getMethod(name, types);
        } catch (NoSuchMethodException e) {
            fail("Class '" + c.getName() + "' needs a public method " + name + "(" + names(types) + ").");
            return null;
        }
    }

    Object call(Object target, String name, Class<?>[] types, Object... args) throws Throwable {
        Method m = method(target.getClass(), name, types);
        try {
            return m.invoke(target, args);
        } catch (InvocationTargetException e) {
            throw e.getCause();
        }
    }

    Object call(Object target, String name) throws Throwable {
        return call(target, name, new Class<?>[0]);
    }

    double callDouble(Object target, String name, Class<?>[] types, Object... args) throws Throwable {
        Object r = call(target, name, types, args);
        if (!(r instanceof Double)) {
            fail("Method " + name + " must return double.");
        }
        return (Double) r;
    }

    /** Invoke through a method declared on a base type (dynamic dispatch). */
    Object callVia(Class<?> baseType, Object target, String name, Class<?>[] types, Object... args) throws Throwable {
        Method m = method(baseType, name, types);
        try {
            return m.invoke(target, args);
        } catch (InvocationTargetException e) {
            throw e.getCause();
        }
    }

    // ---------- fields ----------

    Field field(Class<?> c, String name, Class<?> type) {
        try {
            Field f = c.getDeclaredField(name);
            assertEquals(type, f.getType(), "Field '" + name + "' in " + c.getName() + " must be of type " + type.getSimpleName() + ".");
            return f;
        } catch (NoSuchFieldException e) {
            fail("Class '" + c.getName() + "' needs a field named '" + name + "' of type " + type.getSimpleName() + ".");
            return null;
        }
    }

    Object constant(String className, String fieldName) {
        Class<?> c = cls(className);
        try {
            Field f = c.getField(fieldName);
            int m = f.getModifiers();
            if (!(Modifier.isPublic(m) && Modifier.isStatic(m) && Modifier.isFinal(m))) {
                fail(fieldName + " must be a public static final constant.");
            }
            return f.get(null);
        } catch (NoSuchFieldException e) {
            fail("'" + className + "' needs the constant " + fieldName + ".");
            return null;
        } catch (IllegalAccessException e) {
            throw new IllegalStateException(e);
        }
    }

    // ---------- exceptions ----------

    /** Runs the action and checks that it throws exactly the named exception with the given message. */
    Throwable expectThrows(String exceptionName, String expectedMessage, Action action) {
        exceptionName = fqn(exceptionName);
        try {
            action.run();
        } catch (AssertionError setupProblem) {
            throw setupProblem;            // e.g. class or constructor missing: report that directly
        } catch (Throwable t) {
            String actual = t.getClass().getName();
            if (!actual.equals(exceptionName)) {
                fail("Expected " + exceptionName + " but got " + actual
                        + (t.getMessage() == null ? "" : " (\"" + t.getMessage() + "\")") + ".");
            }
            if (expectedMessage != null) {
                assertEquals(expectedMessage, t.getMessage(), exceptionName + " has the wrong message.");
            }
            return t;
        }
        fail("Expected " + exceptionName
                + (expectedMessage == null ? "" : " with message \"" + expectedMessage + "\"")
                + " but nothing was thrown.");
        return null;
    }

    void expectNoException(String what, Action action) {
        try {
            action.run();
        } catch (AssertionError setupProblem) {
            throw setupProblem;
        } catch (Throwable t) {
            fail(what + " should not throw, but threw " + t.getClass().getName()
                    + (t.getMessage() == null ? "" : " (\"" + t.getMessage() + "\")") + ".");
        }
    }

    // ---------- console ----------

    String captureOut(Action action) throws Throwable {
        PrintStream original = System.out;
        ByteArrayOutputStream buffer = new ByteArrayOutputStream();
        System.setOut(new PrintStream(buffer, true, StandardCharsets.UTF_8));
        try {
            action.run();
        } finally {
            System.setOut(original);
        }
        return buffer.toString(StandardCharsets.UTF_8);
    }

    static String normalise(String s) {
        return Arrays.stream(s.replace("\r", "").split("\n"))
                .map(String::stripTrailing)
                .collect(Collectors.joining("\n"))
                .strip();
    }

    private static String names(Class<?>[] types) {
        return Arrays.stream(types).map(Class::getSimpleName).collect(Collectors.joining(", "));
    }
}

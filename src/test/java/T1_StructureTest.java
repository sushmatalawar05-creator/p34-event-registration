import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.Arrays;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("1. Structure (22 marks)")
class T1_StructureTest {

    private final Sut sut = new Sut();

    @Test
    @DisplayName("Every class is in its required package")
    void packages() {
        StringBuilder problems = new StringBuilder();
        for (String name : Sut.PACKAGE_OF.keySet()) {
            try {
                sut.cls(name);
            } catch (AssertionError e) {
                problems.append("\n - ").append(e.getMessage());
            }
        }
        assertTrue(problems.length() == 0, "Package problems:" + problems);
    }

    @Test
    @DisplayName("The contract is an interface")
    void interfaceIsInterface() {
        assertTrue(sut.cls(Spec.IFACE).isInterface(), Spec.IFACE + " must be declared as an interface.");
    }

    @Test
    @DisplayName("The interface declares the calculation method with throws")
    void interfaceDeclaresCalc() {
        Method m = sut.method(sut.cls(Spec.IFACE), Spec.CALC);
        assertEquals(double.class, m.getReturnType(), Spec.CALC + "() must return double.");
        assertTrue(Arrays.asList(m.getExceptionTypes()).contains(sut.cls(Spec.EXC)),
                Spec.CALC + "() in " + Spec.IFACE + " must declare 'throws " + Spec.EXC + "'.");
    }

    @Test
    @DisplayName("The custom exception is checked and has a (String) constructor")
    void exceptionIsChecked() {
        Class<?> e = sut.cls(Spec.EXC);
        assertEquals(Exception.class, e.getSuperclass(),
                Spec.EXC + " must extend Exception directly (checked exception), not RuntimeException.");
        sut.ctor(Spec.EXC, String.class);
    }

    @Test
    @DisplayName("The base class is abstract and implements the interface")
    void baseIsAbstract() {
        Class<?> c = sut.cls(Spec.BASE);
        assertTrue(Modifier.isAbstract(c.getModifiers()), Spec.BASE + " must be an abstract class.");
        assertFalse(c.isInterface(), Spec.BASE + " must be a class, not an interface.");
        assertTrue(Arrays.asList(c.getInterfaces()).contains(sut.cls(Spec.IFACE)),
                Spec.BASE + " must implement " + Spec.IFACE + ".");
    }

    @Test
    @DisplayName("Base class fields are private; counter is private static")
    void baseFields() {
        Class<?> c = sut.cls(Spec.BASE);
        Field id = sut.field(c, Spec.ID_FIELD, int.class);
        assertTrue(Modifier.isPrivate(id.getModifiers()), "Field '" + Spec.ID_FIELD + "' must be private.");
        assertFalse(Modifier.isStatic(id.getModifiers()), "Field '" + Spec.ID_FIELD + "' must not be static.");
        for (Object[] f : Spec.BASE_FIELDS) {
            Field field = sut.field(c, (String) f[0], (Class<?>) f[1]);
            assertTrue(Modifier.isPrivate(field.getModifiers()), "Field '" + f[0] + "' must be private.");
            assertFalse(Modifier.isStatic(field.getModifiers()), "Field '" + f[0] + "' must not be static.");
        }
        Field counter = sut.field(c, "counter", int.class);
        assertTrue(Modifier.isPrivate(counter.getModifiers()), "Field 'counter' must be private.");
        assertTrue(Modifier.isStatic(counter.getModifiers()), "Field 'counter' must be static.");
    }

    @Test
    @DisplayName("The base class declares the abstract methods")
    void abstractMethods() {
        Class<?> c = sut.cls(Spec.BASE);
        for (Object[] a : Spec.ABSTRACT) {
            Method m = sut.method(c, (String) a[0], (Class<?>[]) a[2]);
            assertTrue(Modifier.isAbstract(m.getModifiers()), a[0] + " must be abstract in " + Spec.BASE + ".");
            assertEquals(a[1], m.getReturnType(), a[0] + " must return " + ((Class<?>) a[1]).getSimpleName() + ".");
        }
        Method t = sut.method(c, Spec.TYPE_METHOD);
        assertTrue(Modifier.isAbstract(t.getModifiers()), Spec.TYPE_METHOD + " must be abstract in " + Spec.BASE + ".");
        assertEquals(String.class, t.getReturnType(), Spec.TYPE_METHOD + " must return String.");
    }

    @Test
    @DisplayName("The base class has the overloaded calculation method")
    void overloadExists() {
        Class<?> c = sut.cls(Spec.BASE);
        Method m = sut.method(c, Spec.CALC, Spec.OVERLOAD_PARAM);
        assertEquals(double.class, m.getReturnType(), Spec.CALC + "(" + Spec.OVERLOAD_PARAM.getSimpleName() + ") must return double.");
        assertEquals(c, m.getDeclaringClass(), Spec.CALC + "(" + Spec.OVERLOAD_PARAM.getSimpleName() + ") must be written in " + Spec.BASE + ".");
    }

    @Test
    @DisplayName("Each sub-class extends the base class and is not abstract")
    void subclassesExtend() {
        Class<?> base = sut.cls(Spec.BASE);
        for (String name : Spec.SUBS) {
            Class<?> c = sut.cls(name);
            assertEquals(base, c.getSuperclass(), name + " must extend " + Spec.BASE + ".");
            assertFalse(Modifier.isAbstract(c.getModifiers()), name + " must not be abstract.");
        }
    }

    @Test
    @DisplayName("Each sub-class overrides all the abstract methods")
    void subclassesOverride() {
        for (String name : Spec.SUBS) {
            Class<?> c = sut.cls(name);
            for (Object[] a : Spec.ABSTRACT) {
                try {
                    c.getDeclaredMethod((String) a[0], (Class<?>[]) a[2]);
                } catch (NoSuchMethodException ex) {
                    fail(name + " must override " + a[0] + "().");
                }
            }
            try {
                c.getDeclaredMethod(Spec.TYPE_METHOD);
            } catch (NoSuchMethodException ex) {
                fail(name + " must override " + Spec.TYPE_METHOD + "().");
            }
        }
    }

    @Test
    @DisplayName("Extra sub-class fields are private")
    void extraFields() {
        for (int i = 0; i < Spec.SUBS.length; i++) {
            if (Spec.EXTRA_FIELD[i] == null) continue;
            Field f = sut.field(sut.cls(Spec.SUBS[i]), Spec.EXTRA_FIELD[i], int.class);
            assertTrue(Modifier.isPrivate(f.getModifiers()), "Field '" + Spec.EXTRA_FIELD[i] + "' must be private.");
        }
    }

    @Test
    @DisplayName("Tester has public static void main(String[])")
    void testerMain() {
        Method m = sut.method(sut.cls("Tester"), "main", String[].class);
        assertTrue(Modifier.isStatic(m.getModifiers()), "main must be static.");
    }
}

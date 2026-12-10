import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Array;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("7. Polymorphism (10 marks)")
class T7_PolymorphismTest {

    private static final double DELTA = 0.01;
    private final Sut sut = new Sut();

    private Object[] mixedArray() throws Throwable {
        Class<?> base = sut.cls(Spec.BASE);
        Object array = Array.newInstance(base, Spec.POLY.length);
        for (int i = 0; i < Spec.POLY.length; i++) Array.set(array, i, sut.sub(Spec.POLY[i]));
        Object[] out = new Object[Spec.POLY.length];
        for (int i = 0; i < out.length; i++) out[i] = Array.get(array, i);
        return out;
    }

    @Test
    @DisplayName("Objects of every sub-class can be stored in a base-class array")
    void storeInBaseArray() {
        assertDoesNotThrow(this::mixedArray, "All sub-classes must be assignable to " + Spec.BASE + " (they must extend it).");
    }

    @Test
    @DisplayName("The type method called through a base reference runs the sub-class version")
    void dispatchType() throws Throwable {
        Class<?> base = sut.cls(Spec.BASE);
        Object[] arr = mixedArray();
        for (int i = 0; i < arr.length; i++) {
            assertEquals(Spec.POLY[i][2], sut.callVia(base, arr[i], Spec.TYPE_METHOD, new Class<?>[0]));
        }
    }

    @Test
    @DisplayName("The same input gives a different charge for each sub-class (overriding)")
    void dispatchCharge() throws Throwable {
        Class<?> base = sut.cls(Spec.BASE);
        Object[] arr = mixedArray();
        for (int i = 0; i < arr.length; i++) {
            Object v = sut.callVia(base, arr[i], (String) Spec.POLY[i][3], (Class<?>[]) Spec.POLY[i][4], (Object[]) Spec.POLY[i][5]);
            assertEquals((Double) Spec.POLY[i][6], (Double) v, DELTA,
                    arr[i].getClass().getName() + "." + Spec.POLY[i][3] + "() gave the wrong value through a " + Spec.BASE + " reference.");
        }
    }

    @Test
    @DisplayName("The calculation through the interface uses each sub-class's charges")
    void interfaceDispatch() throws Throwable {
        Class<?> iface = sut.cls(Spec.IFACE);
        Object[] arr = mixedArray();
        for (int i = 0; i < arr.length; i++) {
            Object v = sut.callVia(iface, arr[i], Spec.CALC, new Class<?>[0]);
            assertEquals((Double) Spec.POLY[i][7], (Double) v, DELTA,
                    arr[i].getClass().getName() + "." + Spec.CALC + "() is wrong when called through " + Spec.IFACE + ".");
        }
    }

    @Test
    @DisplayName("The calculation is written once in the base class, not copied into the sub-classes")
    void calculationInBase() {
        for (String name : Spec.SUBS) {
            Class<?> c = sut.cls(name);
            assertThrows(NoSuchMethodException.class, () -> c.getDeclaredMethod(Spec.CALC),
                    name + " should NOT re-write " + Spec.CALC + "(); it must inherit it from " + Spec.BASE
                            + " and only override the abstract methods.");
        }
    }
}

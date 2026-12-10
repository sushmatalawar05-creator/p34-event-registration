import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.Arrays;
import java.util.stream.IntStream;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("3. Constructors & Getters (10 marks)")
class T3_ConstructorGetterTest {

    private final Sut sut = new Sut();

    static IntStream getters() {
        return IntStream.range(0, Spec.GETTERS.length);
    }

    static IntStream subs() {
        return IntStream.range(0, Spec.SUBS.length);
    }

    @ParameterizedTest(name = "getter check {0}")
    @MethodSource("getters")
    @DisplayName("The constructor stores each value and the getter returns it")
    void getter(int i) throws Throwable {
        Object[] row = Spec.GETTERS[i];
        Object obj = sut.sub(row);
        String getter = (String) row[2];
        assertEquals(row[3], sut.call(obj, getter),
                getter + "() returned the wrong value for " + Spec.SUBS[(Integer) row[0]]
                        + Arrays.toString((Object[]) row[1]) + ".");
    }

    @ParameterizedTest(name = "sub-class {0}")
    @MethodSource("subs")
    @DisplayName("Each sub-class returns its own type name")
    void typeName(int i) throws Throwable {
        Object obj = sut.sub(i, Spec.SAMPLE[i]);
        assertEquals(Spec.SUB_TYPES[i], sut.call(obj, Spec.TYPE_METHOD),
                Spec.SUBS[i] + "." + Spec.TYPE_METHOD + "() must return \"" + Spec.SUB_TYPES[i] + "\".");
    }
}

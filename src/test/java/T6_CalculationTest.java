import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.Arrays;
import java.util.stream.IntStream;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("6. Calculation (22 marks)")
class T6_CalculationTest {

    private static final double DELTA = 0.01;
    private final Sut sut = new Sut();

    static IntStream parts() { return IntStream.range(0, Spec.ABSTRACT_CASES.length); }
    static IntStream totals() { return IntStream.range(0, Spec.TOTALS.length); }
    static IntStream overloads() { return IntStream.range(0, Spec.OVERLOADS.length); }

    @ParameterizedTest(name = "case {0}")
    @MethodSource("parts")
    @DisplayName("Each overridden charge method gives the correct value")
    void chargeParts(int i) throws Throwable {
        Object[] row = Spec.ABSTRACT_CASES[i];
        Object obj = sut.sub(row);
        String method = (String) row[2];
        Object[] callArgs = (Object[]) row[4];
        double actual = sut.callDouble(obj, method, (Class<?>[]) row[3], callArgs);
        assertEquals((Double) row[5], actual, DELTA,
                Spec.SUBS[(Integer) row[0]] + "." + method + Arrays.toString(callArgs).replace('[', '(').replace(']', ')')
                        + " is wrong.");
    }

    @ParameterizedTest(name = "case {0}")
    @MethodSource("totals")
    @DisplayName("The total is correct for every type and value range")
    void total(int i) throws Throwable {
        Object[] row = Spec.TOTALS[i];
        Object obj = sut.sub(row);
        assertEquals((Double) row[2], sut.callDouble(obj, Spec.CALC, new Class<?>[0]), DELTA,
                Spec.CALC + "() is wrong for " + Spec.SUBS[(Integer) row[0]] + Arrays.toString((Object[]) row[1]) + ".");
    }

    @ParameterizedTest(name = "case {0}")
    @MethodSource("overloads")
    @DisplayName("The overloaded calculation method gives the correct value")
    void overload(int i) throws Throwable {
        Object[] row = Spec.OVERLOADS[i];
        Object obj = sut.sub(row);
        assertEquals((Double) row[3], sut.callDouble(obj, Spec.CALC, new Class<?>[]{Spec.OVERLOAD_PARAM}, row[2]), DELTA,
                Spec.CALC + "(" + row[2] + ") is wrong for " + Spec.SUBS[(Integer) row[0]] + Arrays.toString((Object[]) row[1]) + ".");
    }
}

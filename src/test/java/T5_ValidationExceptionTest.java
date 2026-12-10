import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

import java.lang.reflect.Method;
import java.util.Arrays;
import java.util.stream.IntStream;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("5. Validation & Exceptions (22 marks)")
class T5_ValidationExceptionTest {

    private final Sut sut = new Sut();

    static IntStream valid() { return IntStream.range(0, Spec.VALID.length); }
    static IntStream invalid() { return IntStream.range(0, Spec.INVALID.length); }
    static IntStream extraBad() { return IntStream.range(0, Spec.EXTRA_BAD.length); }
    static IntStream extraGood() { return IntStream.range(0, Spec.EXTRA_GOOD.length); }

    private static String describe(Object[] row) {
        return Spec.SUBS[(Integer) row[0]] + Arrays.toString((Object[]) row[1]);
    }

    private static Object[] withExtra(int value) {
        Object[] args = Spec.SAMPLE[Spec.EXTRA_SUB].clone();
        args[args.length - 1] = value;
        return args;
    }

    @Test
    @DisplayName("The validation method declares 'throws' for the custom exception")
    void declaresChecked() {
        Method m = sut.method(sut.cls(Spec.BASE), Spec.VALIDATE);
        assertEquals(void.class, m.getReturnType(), Spec.VALIDATE + "() must return void.");
        assertTrue(Arrays.asList(m.getExceptionTypes()).contains(sut.cls(Spec.EXC)),
                Spec.VALIDATE + "() must declare 'throws " + Spec.EXC + "'.");
    }

    @ParameterizedTest(name = "valid case {0}")
    @MethodSource("valid")
    @DisplayName("Valid values (including boundaries) do not throw")
    void validValues(int i) throws Throwable {
        Object obj = sut.sub(Spec.VALID[i]);
        sut.expectNoException(Spec.VALIDATE + "() for " + describe(Spec.VALID[i]), () -> sut.call(obj, Spec.VALIDATE));
    }

    @ParameterizedTest(name = "invalid case {0}")
    @MethodSource("invalid")
    @DisplayName("Each invalid value throws the custom exception with the exact message")
    void invalidValues(int i) throws Throwable {
        Object obj = sut.sub(Spec.INVALID[i]);
        sut.expectThrows(Spec.EXC, (String) Spec.INVALID[i][2], () -> sut.call(obj, Spec.VALIDATE));
    }

    @ParameterizedTest(name = "invalid case {0}")
    @MethodSource("invalid")
    @DisplayName("The calculation method validates first and throws for invalid values")
    void calculationValidates(int i) throws Throwable {
        Object obj = sut.sub(Spec.INVALID[i]);
        sut.expectThrows(Spec.EXC, (String) Spec.INVALID[i][2], () -> sut.call(obj, Spec.CALC));
    }

    @Test
    @DisplayName("The overloaded calculation method also throws for invalid values")
    void overloadValidates() throws Throwable {
        Object obj = sut.sub(Spec.INVALID[0]);
        sut.expectThrows(Spec.EXC, (String) Spec.INVALID[0][2],
                () -> sut.call(obj, Spec.CALC, new Class<?>[]{Spec.OVERLOAD_PARAM}, Spec.OVERLOAD_SAMPLE_ARG));
    }

    @ParameterizedTest(name = "bad value {0}")
    @MethodSource("extraBad")
    @DisplayName("An out-of-range constructor value throws IllegalArgumentException")
    void extraInvalid(int i) {
        Throwable t = sut.expectThrows("java.lang.IllegalArgumentException", Spec.EXTRA_MESSAGE,
                () -> sut.sub(Spec.EXTRA_SUB, withExtra(Spec.EXTRA_BAD[i])));
        assertInstanceOf(RuntimeException.class, t);
    }

    @ParameterizedTest(name = "good value {0}")
    @MethodSource("extraGood")
    @DisplayName("In-range constructor values (including boundaries) are accepted")
    void extraValid(int i) {
        sut.expectNoException(Spec.SUBS[Spec.EXTRA_SUB] + " with " + Spec.EXTRA_FIELD[Spec.EXTRA_SUB] + " = " + Spec.EXTRA_GOOD[i],
                () -> sut.sub(Spec.EXTRA_SUB, withExtra(Spec.EXTRA_GOOD[i])));
    }
}

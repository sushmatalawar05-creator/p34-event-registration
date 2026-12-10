import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.stream.IntStream;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("2. Constants (6 marks)")
class T2_ConstantsTest {

    private final Sut sut = new Sut();

    static IntStream constants() {
        return IntStream.range(0, Spec.CONSTANTS.length);
    }

    @ParameterizedTest(name = "constant {0}")
    @MethodSource("constants")
    @DisplayName("Each interface constant has the required type and value")
    void constant(int i) {
        String name = (String) Spec.CONSTANTS[i][0];
        Class<?> type = (Class<?>) Spec.CONSTANTS[i][1];
        Object v = sut.constant(Spec.IFACE, name);
        if (type == int.class) {
            assertInstanceOf(Integer.class, v, name + " must be an int.");
            assertEquals(Spec.CONSTANTS[i][2], v, name + " has the wrong value.");
        } else {
            assertInstanceOf(Double.class, v, name + " must be a double.");
            assertEquals((Double) Spec.CONSTANTS[i][2], (Double) v, 1e-9,
                    name + " has the wrong value (percentages are written as fractions, e.g. 12% = 0.12).");
        }
    }
}

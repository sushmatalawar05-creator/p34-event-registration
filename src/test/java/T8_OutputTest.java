import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("8. Output (10 marks)")
class T8_OutputTest {

    private final Sut sut = new Sut();

    @Test
    @DisplayName("The display method prints the details in the required format")
    void displayFormat() throws Throwable {
        Object obj = sut.sub((Integer) Spec.DISPLAY[0], (Object[]) Spec.DISPLAY[1]);
        String out = sut.captureOut(() -> sut.call(obj, Spec.DISPLAY_METHOD));
        assertEquals(Spec.DISPLAY[2], Sut.normalise(out), Spec.DISPLAY_METHOD + "() output does not match the required format.");
    }

    @Test
    @DisplayName("The display method prints the amount with exactly 2 decimal places")
    void twoDecimals() throws Throwable {
        Object obj = sut.sub((Integer) Spec.DISPLAY2[0], (Object[]) Spec.DISPLAY2[1]);
        String out = Sut.normalise(sut.captureOut(() -> sut.call(obj, Spec.DISPLAY_METHOD)));
        assertTrue(out.endsWith((String) Spec.DISPLAY2[2]),
                "Last line must be '" + Spec.DISPLAY2[2] + "' (2 decimal places). Got:\n" + out);
    }

    @Test
    @DisplayName("The display method throws and prints nothing for invalid values")
    void displayInvalid() throws Throwable {
        Object obj = sut.sub((Integer) Spec.DISPLAY_INVALID[0], (Object[]) Spec.DISPLAY_INVALID[1]);
        String out = sut.captureOut(() -> sut.expectThrows(Spec.EXC, (String) Spec.DISPLAY_INVALID[2],
                () -> sut.call(obj, Spec.DISPLAY_METHOD)));
        assertEquals("", Sut.normalise(out),
                Spec.DISPLAY_METHOD + "() must calculate (and fail) BEFORE printing anything. It printed:\n" + out);
    }

    @Test
    @DisplayName("Tester.main() prints exactly the expected output")
    void testerOutput() throws Throwable {
        Class<?> tester = sut.cls("Tester");
        String out = sut.captureOut(() -> {
            try {
                sut.method(tester, "main", String[].class).invoke(null, (Object) new String[0]);
            } catch (java.lang.reflect.InvocationTargetException e) {
                throw e.getCause();
            }
        });
        assertEquals(Spec.TESTER_OUTPUT, Sut.normalise(out), "Tester output does not match the expected console output.");
    }
}

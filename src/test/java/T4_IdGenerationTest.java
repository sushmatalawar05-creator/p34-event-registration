import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("4. ID Generation (6 marks)")
class T4_IdGenerationTest {

    private final Sut sut = new Sut();   // fresh class loader: the counter starts from its initial value
    private static final String GETTER = "get" + Character.toUpperCase(Spec.ID_FIELD.charAt(0)) + Spec.ID_FIELD.substring(1);

    @Test
    @DisplayName("The first object gets the starting id")
    void startsAtFirstId() throws Throwable {
        Object first = sut.sub(0, Spec.SAMPLE[0]);
        assertEquals(Spec.ID_START, sut.call(first, GETTER), "The first object created must get id " + Spec.ID_START + ".");
    }

    @Test
    @DisplayName("IDs increase by 1 for each new object")
    void increments() throws Throwable {
        for (int k = 0; k < 3; k++) {
            Object o = sut.sub(0, Spec.SAMPLE[0]);
            assertEquals(Spec.ID_START + k, sut.call(o, GETTER), "Object number " + (k + 1) + " has the wrong id.");
        }
    }

    @Test
    @DisplayName("The counter is shared by all sub-classes")
    void sharedAcrossSubclasses() throws Throwable {
        for (int i = 0; i < Spec.SUBS.length; i++) {
            Object o = sut.sub(i, Spec.SAMPLE[i]);
            assertEquals(Spec.ID_START + i, sut.call(o, GETTER),
                    "The counter must be in " + Spec.BASE + ", so the next object of ANY type gets the next id.");
        }
    }
}

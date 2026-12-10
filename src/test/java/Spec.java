import java.util.LinkedHashMap;
import java.util.Map;

/** Problem data used by the official tests (generated - do not edit). */
final class Spec {

    static final Map<String, String> PACKAGE_OF = new LinkedHashMap<>();
    static {
        PACKAGE_OF.put("EventCharges", "com.technova.contract");
        PACKAGE_OF.put("Participant", "com.technova.model");
        PACKAGE_OF.put("StudentParticipant", "com.technova.model");
        PACKAGE_OF.put("ProfessionalParticipant", "com.technova.model");
        PACKAGE_OF.put("InvalidParticipantException", "com.technova.exception");
        PACKAGE_OF.put("Tester", "com.technova.app");
    }
    static final String[] PACKAGES = {"com.technova.contract", "com.technova.model", "com.technova.exception", "com.technova.app"};
    static final String[] CONCEPTS = {"Interface", "Abstract class", "Inheritance", "Method overriding", "Method overloading", "Runtime polymorphism", "Custom checked exception"};
    static final String IFACE = "EventCharges", EXC = "InvalidParticipantException", BASE = "Participant";
    static final String CALC = "calculateFee", VALIDATE = "validateRegistration", TYPE_METHOD = "getParticipantType", DISPLAY_METHOD = "displayRegistration";
    static final Class<?> OVERLOAD_PARAM = boolean.class;
    static final Object OVERLOAD_SAMPLE_ARG = true;
    static final String ID_FIELD = "registrationId";
    static final int ID_START = 34001;
    static final Object[][] CONSTANTS = {{"GST", double.class, 0.18}, {"KIT_FEE", double.class, 200.0}, {"EVENT_DAYS", int.class, 3}, {"MAX_WORKSHOPS", int.class, 4}, {"EARLY_DISCOUNT", double.class, 0.15}};
    static final Object[][] BASE_FIELDS = {{"participantName", String.class}, {"days", int.class}, {"workshops", int.class}};
    static final Object[][] ABSTRACT = {{"calculatePassFee", double.class, new Class<?>[]{int.class}}, {"getWorkshopFee", double.class, new Class<?>[]{}}};
    static final String[] SUBS = {"StudentParticipant", "ProfessionalParticipant"};
    static final String[] SUB_TYPES = {"Student", "Professional"};
    static final Class<?>[][] SUB_CTOR = {{String.class, int.class, int.class}, {String.class, int.class, int.class, int.class}};
    static final String[] EXTRA_FIELD = {null, "companyDelegates"};
    static final int EXTRA_SUB = 1;
    static final String EXTRA_MESSAGE = "Company delegates must be between 1 and 10";
    static final int[] EXTRA_BAD = {0, 11, -1};
    static final int[] EXTRA_GOOD = {1, 5, 10};
    static final Object[][] SAMPLE = {{"Harsha Vardhan", 2, 1}, {"Nalini Rao", 3, 2, 4}};
    static final Object[][] GETTERS = {
        {0, new Object[]{"Harsha Vardhan", 2, 1}, "getParticipantName", "Harsha Vardhan"},
        {0, new Object[]{"Harsha Vardhan", 2, 1}, "getDays", 2},
        {0, new Object[]{"Harsha Vardhan", 2, 1}, "getWorkshops", 1},
        {1, new Object[]{"Nalini Rao", 3, 2, 4}, "getParticipantName", "Nalini Rao"},
        {1, new Object[]{"Nalini Rao", 3, 2, 4}, "getDays", 3},
        {1, new Object[]{"Nalini Rao", 3, 2, 4}, "getWorkshops", 2},
        {1, new Object[]{"Nalini Rao", 3, 2, 4}, "getCompanyDelegates", 4}};
    static final Object[][] VALID = {
        {0, new Object[]{"Harsha Vardhan", 2, 1}},
        {1, new Object[]{"Nalini Rao", 3, 2, 4}},
        {0, new Object[]{"A", 1, 0}},
        {0, new Object[]{"A", 3, 4}},
        {1, new Object[]{"B", 1, 0, 1}},
        {1, new Object[]{"B", 3, 4, 10}}};
    static final Object[][] INVALID = {
        {0, new Object[]{"A", 0, 0}, "Days must be between 1 and 3"},
        {1, new Object[]{"B", 4, 1, 2}, "Days must be between 1 and 3"},
        {0, new Object[]{"A", 2, -1}, "Workshops cannot be negative"},
        {1, new Object[]{"B", 2, 5, 1}, "Workshops cannot exceed 4"},
        {0, new Object[]{"A", 0, -1}, "Days must be between 1 and 3"}};
    static final Object[][] ABSTRACT_CASES = {
        {0, new Object[]{"Harsha Vardhan", 2, 1}, "calculatePassFee", new Class<?>[]{int.class}, new Object[]{1}, 400.0},
        {0, new Object[]{"Harsha Vardhan", 2, 1}, "calculatePassFee", new Class<?>[]{int.class}, new Object[]{2}, 800.0},
        {0, new Object[]{"Harsha Vardhan", 2, 1}, "calculatePassFee", new Class<?>[]{int.class}, new Object[]{3}, 1200.0},
        {0, new Object[]{"Harsha Vardhan", 2, 1}, "getWorkshopFee", new Class<?>[]{}, new Object[]{}, 250.0},
        {1, new Object[]{"Nalini Rao", 3, 2, 4}, "calculatePassFee", new Class<?>[]{int.class}, new Object[]{1}, 6000.0},
        {1, new Object[]{"Nalini Rao", 3, 2, 4}, "calculatePassFee", new Class<?>[]{int.class}, new Object[]{2}, 10000.0},
        {1, new Object[]{"Nalini Rao", 3, 2, 4}, "calculatePassFee", new Class<?>[]{int.class}, new Object[]{3}, 14000.0},
        {1, new Object[]{"Nalini Rao", 3, 2, 4}, "getWorkshopFee", new Class<?>[]{}, new Object[]{}, 600.0}};
    static final Object[][] TOTALS = {
        {0, new Object[]{"A", 2, 1}, 1475.0},
        {0, new Object[]{"A", 1, 0}, 708.0},
        {1, new Object[]{"B", 3, 2, 4}, 18172.0},
        {1, new Object[]{"B", 1, 0, 1}, 2006.0},
        {1, new Object[]{"B", 2, 4, 10}, 32568.0}};
    static final Object[][] OVERLOADS = {
        {0, new Object[]{"A", 2, 1}, true, 1253.75},
        {0, new Object[]{"A", 2, 1}, false, 1475.0},
        {1, new Object[]{"B", 3, 2, 4}, true, 15446.2}};
    static final Object[][] POLY = {
        {0, new Object[]{"A", 1, 0}, "Student", "calculatePassFee", new Class<?>[]{int.class}, new Object[]{2}, 800.0, 708.0},
        {1, new Object[]{"B", 1, 0, 2}, "Professional", "calculatePassFee", new Class<?>[]{int.class}, new Object[]{2}, 5000.0, 3776.0}};
    static final Object[] DISPLAY = {0, new Object[]{"Harsha Vardhan", 2, 1}, "Registration Id: 34001\nParticipant Name: Harsha Vardhan\nParticipant Type: Student\nDays: 2\nWorkshops: 1\nTotal Fee: 1475.00"};
    static final Object[] DISPLAY2 = {1, new Object[]{"Nalini Rao", 3, 2, 4}, "Total Fee: 18172.00"};
    static final Object[] DISPLAY_INVALID = {0, new Object[]{"Kevin Dsouza", 4, 0}, "Days must be between 1 and 3"};
    static final String TESTER_OUTPUT = "Registration Id: 34001\nParticipant Name: Harsha Vardhan\nParticipant Type: Student\nDays: 2\nWorkshops: 1\nTotal Fee: 1475.00\n----------\nRegistration Id: 34002\nParticipant Name: Nalini Rao\nParticipant Type: Professional\nDays: 3\nWorkshops: 2\nTotal Fee: 18172.00\n----------\nError: Days must be between 1 and 3\n----------\nRegistration Id: 34004\nParticipant Name: Fathima Begum\nParticipant Type: Student\nDays: 1\nWorkshops: 3\nTotal Fee: 1593.00\n----------\nEarly Registration Fee (Registration 34001): 1253.75";
}

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import javax.tools.Diagnostic;
import javax.tools.DocumentationTool;
import javax.tools.JavaFileObject;
import javax.tools.StandardJavaFileManager;
import javax.tools.ToolProvider;
import java.io.File;
import java.io.IOException;
import java.io.StringWriter;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("9. Documentation (12 marks)")
class T9_DocumentationTest {

    static final Path SRC = Paths.get("src", "main", "java");
    static final Path OVERVIEW = Paths.get("overview.html");

    /** Concepts that must each appear in at least one @concept tag. */
    static final String[] REQUIRED_CONCEPTS = Spec.CONCEPTS;

    /** Report sections that must be filled in overview.html. */
    static final String[] SECTIONS = {
            "Team Details", "Problem Understanding", "Design and Class Structure", "OOP Concepts Applied",
            "Exception Handling", "Testing and Results", "Challenges and Learnings", "Individual Contributions"};

    static final int MIN_WORDS = 25;

    static List<Path> sources = new ArrayList<>();
    static boolean javadocOk;
    static String javadocErrors = "";
    static List<String> warnings = new ArrayList<>();

    @BeforeAll
    static void runJavadoc() throws IOException {
        if (Files.isDirectory(SRC)) {
            try (Stream<Path> s = Files.walk(SRC)) {
                sources = s.filter(p -> p.toString().endsWith(".java")).sorted().collect(Collectors.toList());
            }
        }
        if (sources.isEmpty()) return;

        DocumentationTool tool = ToolProvider.getSystemDocumentationTool();
        // Test runners switch Java assertions on (-ea). The JDK's own Javadoc has an internal
        // assertion that fails on Windows (CRLF) line endings, so turn it off for the JDK tools only.
        ClassLoader jdkTools = tool.getClass().getClassLoader();
        if (jdkTools != null) {
            for (String pkg : new String[]{"jdk.javadoc", "jdk.javadoc.internal", "com.sun.tools.javac", "com.sun.tools.doclint"}) {
                jdkTools.setPackageAssertionStatus(pkg, false);
            }
        }
        StandardJavaFileManager fm = tool.getStandardFileManager(null, null, StandardCharsets.UTF_8);
        Path out = Files.createTempDirectory("javadoc-check");
        List<String> options = new ArrayList<>(List.of(
                "-d", out.toString(), "-quiet", "-encoding", "UTF-8",
                "-Xdoclint:all,-missing,-accessibility", "-Xdoclint:missing",
                "-tag", "concept:a:OOP Concepts:",
                "-tag", "contributor:a:Written by:"));
        if (Files.exists(OVERVIEW)) {
            options.add("-overview");
            options.add(OVERVIEW.toString());
        }
        List<Diagnostic<?>> diags = new ArrayList<>();
        Iterable<? extends JavaFileObject> units =
                fm.getJavaFileObjectsFromFiles(sources.stream().map(Path::toFile).collect(Collectors.toList()));
        StringWriter log = new StringWriter();
        javadocOk = tool.getTask(log, fm, diags::add, null, options, units).call();

        StringBuilder errors = new StringBuilder();
        for (Diagnostic<?> d : diags) {
            String where = d.getSource() == null ? "" : new File(String.valueOf(((JavaFileObject) d.getSource()).getName())).getName()
                    + " line " + d.getLineNumber() + ": ";
            String msg = d.getMessage(Locale.ENGLISH);
            if (d.getKind() == Diagnostic.Kind.ERROR) {
                errors.append("\n - ").append(where).append(msg);
            } else if (d.getKind() == Diagnostic.Kind.WARNING && !msg.contains("default constructor")) {
                warnings.add(where + msg);
            }
        }
        javadocErrors = errors.toString();
    }

    private static String read(Path p) {
        try {
            return Files.readString(p, StandardCharsets.UTF_8);
        } catch (IOException e) {
            return "";
        }
    }

    private static void requireSources() {
        assertFalse(sources.isEmpty(), "No Java source files found in src/main/java.");
    }

    private static void noWarnings(String filter, String what) {
        requireSources();
        List<String> found = warnings.stream().filter(w -> w.contains(filter)).collect(Collectors.toList());
        assertTrue(found.isEmpty(), what + " (" + found.size() + " missing):\n - " + String.join("\n - ", found));
    }

    @Test
    @DisplayName("The Javadoc report builds without errors")
    void javadocBuilds() {
        requireSources();
        assertTrue(javadocOk && javadocErrors.isEmpty(),
                "Javadoc could not build your report. Fix these errors:" + javadocErrors);
    }

    @Test
    @DisplayName("Every class and interface has a Javadoc comment with @author and @version")
    void classComments() {
        requireSources();
        Pattern type = Pattern.compile("(/\\*\\*(?:(?!\\*/).)*?\\*/)?\\s*(?:@\\w+\\s*)*public\\s+(?:abstract\\s+|final\\s+)*(?:class|interface|enum)\\s+(\\w+)",
                Pattern.DOTALL);
        List<String> problems = new ArrayList<>();
        for (Path p : sources) {
            if (p.getFileName().toString().equals("package-info.java")) continue;
            Matcher m = type.matcher(read(p));
            if (!m.find()) continue;
            String comment = m.group(1);
            String name = m.group(2);
            if (comment == null) {
                problems.add(name + ": no Javadoc comment above the class");
                continue;
            }
            if (!comment.matches("(?s).*@author\\s+\\S+.*")) problems.add(name + ": no @author tag");
            if (!comment.matches("(?s).*@version\\s+\\S+.*")) problems.add(name + ": no @version tag");
        }
        assertTrue(problems.isEmpty(), "Class documentation problems:\n - " + String.join("\n - ", problems));
    }

    @Test
    @DisplayName("Every public constructor, method and constant has a comment")
    void memberComments() {
        noWarnings("no comment", "Public members without a Javadoc comment");
    }

    @Test
    @DisplayName("Every parameter is described with @param")
    void paramTags() {
        noWarnings("no @param", "Missing @param tags");
    }

    @Test
    @DisplayName("Every non-void method describes its result with @return")
    void returnTags() {
        noWarnings("no @return", "Missing @return tags");
    }

    @Test
    @DisplayName("Every declared exception is explained with @throws")
    void throwsTags() {
        noWarnings("no @throws", "Missing @throws tags");
    }

    @Test
    @DisplayName("Each package has a documented package-info.java")
    void packageInfo() {
        List<String> problems = new ArrayList<>();
        for (String pkg : Spec.PACKAGES) {
            Path info = SRC.resolve(pkg.replace('.', '/')).resolve("package-info.java");
            if (!Files.exists(info)) {
                problems.add(pkg + ": package-info.java is missing");
                continue;
            }
            Matcher m = Pattern.compile("(?s)/\\*\\*(.*?)\\*/\\s*package\\s+" + Pattern.quote(pkg) + "\\s*;").matcher(read(info));
            if (!m.find() || m.group(1).replaceAll("[\\s*]", "").length() < 20) {
                problems.add(pkg + ": package-info.java needs a Javadoc comment (at least one sentence) above the package statement");
            }
        }
        assertTrue(problems.isEmpty(), "Package documentation problems:\n - " + String.join("\n - ", problems));
    }

    @Test
    @DisplayName("@concept tags cover all seven required OOP concepts")
    void conceptTags() {
        requireSources();
        Pattern tag = Pattern.compile("@concept\\s+([^:\\n]+):");
        List<String> used = new ArrayList<>();
        for (Path p : sources) {
            Matcher m = tag.matcher(read(p));
            while (m.find()) used.add(m.group(1).trim().toLowerCase(Locale.ROOT));
        }
        List<String> missing = new ArrayList<>();
        for (String c : REQUIRED_CONCEPTS) {
            if (!used.contains(c.toLowerCase(Locale.ROOT))) missing.add(c);
        }
        assertTrue(missing.isEmpty(), "Add an '@concept <Name>: <where and why>' tag for each of: "
                + String.join(", ", missing) + ". Use the concept names exactly as written.");
    }

    @Test
    @DisplayName("Every section of overview.html is filled in")
    void overviewSections() {
        assertTrue(Files.exists(OVERVIEW), "overview.html is missing from the project folder.");
        String html = read(OVERVIEW).replaceAll("(?s)<!--.*?-->", "");
        Map<String, String> sectionText = new LinkedHashMap<>();
        Matcher m = Pattern.compile("(?is)<h2[^>]*>(.*?)</h2>(.*?)(?=<h2|</body>|$)").matcher(html);
        while (m.find()) {
            sectionText.put(m.group(1).replaceAll("<[^>]+>", "").trim(), m.group(2));
        }
        List<String> problems = new ArrayList<>();
        for (String section : SECTIONS) {
            String body = sectionText.get(section);
            if (body == null) {
                problems.add("'" + section + "': heading missing (keep the <h2> headings exactly as given)");
                continue;
            }
            if (body.contains("[Write here")) {
                problems.add("'" + section + "': still contains [Write here ...] placeholder text");
                continue;
            }
            String text = body.replaceAll("<[^>]+>", " ").replaceAll("&\\w+;", " ").trim();
            int words = text.isEmpty() ? 0 : text.split("\\s+").length;
            if (words < MIN_WORDS) {
                problems.add("'" + section + "': only " + words + " words (at least " + MIN_WORDS + " needed)");
            }
        }
        assertTrue(problems.isEmpty(), "overview.html problems:\n - " + String.join("\n - ", problems));
    }
}

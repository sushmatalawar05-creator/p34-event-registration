import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;

import javax.xml.parsers.DocumentBuilderFactory;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Turns the test reports in target/surefire-reports into marks, using grading.json.
 *
 * Usage:  java tools/Score.java              print the score card
 *         java tools/Score.java --json       machine-readable result (used by the grading bot)
 *         java tools/Score.java --main-class print the main class of this problem
 */
public class Score {

    record Failure(String test, String message) {}
    record Group(String test, String name, double marks, int passed, int total, boolean ran,
                 List<Failure> failures) {
        double earned() {
            if (!ran || total == 0) return 0;
            return Math.round(marks * passed / total * 10.0) / 10.0;
        }
    }

    public static void main(String[] args) throws Exception {
        String cfg = Files.readString(Paths.get("grading.json"), StandardCharsets.UTF_8);
        if (args.length > 0 && args[0].equals("--main-class")) {
            System.out.println(field(cfg, "mainClass"));
            return;
        }
        Path reports = Paths.get(args.length > 1 ? args[1] : "target/surefire-reports");
        List<Group> groups = new ArrayList<>();
        Matcher m = Pattern.compile("\\{\\s*\"test\"\\s*:\\s*\"(\\w+)\"\\s*,\\s*\"name\"\\s*:\\s*\"([^\"]*)\"\\s*,\\s*\"marks\"\\s*:\\s*([\\d.]+)\\s*}")
                .matcher(cfg);
        while (m.find()) groups.add(read(reports, m.group(1), m.group(2), Double.parseDouble(m.group(3))));

        double total = 0, max = 0;
        for (Group g : groups) { total += g.earned(); max += g.marks(); }
        total = Math.round(total * 10.0) / 10.0;

        if (args.length > 0 && args[0].equals("--json")) {
            printJson(groups, total, max);
        } else {
            printCard(field(cfg, "problem") + " " + field(cfg, "title"), groups, total, max);
        }
    }

    static String field(String json, String key) {
        Matcher m = Pattern.compile("\"" + key + "\"\\s*:\\s*\"([^\"]*)\"").matcher(json);
        return m.find() ? m.group(1) : "";
    }

    static Group read(Path dir, String test, String name, double marks) {
        Path xml = dir.resolve("TEST-" + test + ".xml");
        List<Failure> failures = new ArrayList<>();
        if (!Files.exists(xml)) return new Group(test, name, marks, 0, 0, false, failures);
        try {
            Document doc = DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(xml.toFile());
            NodeList cases = doc.getElementsByTagName("testcase");
            int total = cases.getLength(), passed = 0;
            for (int i = 0; i < total; i++) {
                Element c = (Element) cases.item(i);
                Element bad = first(c, "failure");
                if (bad == null) bad = first(c, "error");
                if (bad == null && first(c, "skipped") == null) {
                    passed++;
                } else {
                    String msg = bad == null ? "skipped" : bad.getAttribute("message");
                    if (msg == null || msg.isBlank()) msg = bad == null ? "" : bad.getAttribute("type");
                    failures.add(new Failure(c.getAttribute("name"), msg));
                }
            }
            return new Group(test, name, marks, passed, total, true, failures);
        } catch (Exception e) {
            return new Group(test, name, marks, 0, 0, false, failures);
        }
    }

    static Element first(Element parent, String tag) {
        NodeList n = parent.getElementsByTagName(tag);
        return n.getLength() == 0 ? null : (Element) n.item(0);
    }

    static String fmt(double d) {
        return d == Math.floor(d) ? String.valueOf((long) d) : String.valueOf(d);
    }

    static void printCard(String title, List<Group> groups, double total, double max) {
        String line = "-".repeat(64);
        System.out.println();
        System.out.println(line);
        System.out.println(" SCORE CARD  " + title);
        System.out.println(line);
        System.out.printf(" %-26s %10s %14s%n", "Check", "Passed", "Marks");
        System.out.println(line);
        for (Group g : groups) {
            String passed = g.ran() ? g.passed() + "/" + g.total() : "not run";
            System.out.printf(" %-26s %10s %14s%n", g.name(), passed, fmt(g.earned()) + " / " + fmt(g.marks()));
        }
        System.out.println(line);
        System.out.printf(" %-26s %10s %14s%n", "TOTAL", "", fmt(total) + " / " + fmt(max));
        System.out.println(line);
        boolean anyFailed = false;
        for (Group g : groups) {
            if (!g.ran()) {
                if (!anyFailed) System.out.println("\n What to fix:");
                anyFailed = true;
                System.out.println("\n [" + g.name() + "] did not run - usually a compilation error. Read the [ERROR] lines above.");
                continue;
            }
            if (g.failures().isEmpty()) continue;
            if (!anyFailed) System.out.println("\n What to fix:");
            anyFailed = true;
            System.out.println("\n [" + g.name() + "]");
            for (Failure f : g.failures()) {
                System.out.println("   x " + f.test());
                for (String l : f.message().split("\\R")) System.out.println("       " + l);
            }
        }
        if (!anyFailed) System.out.println("\n All checks passed.");
        System.out.println();
    }

    static String esc(String s) {
        StringBuilder b = new StringBuilder();
        for (char c : s.toCharArray()) {
            switch (c) {
                case '"' -> b.append("\\\"");
                case '\\' -> b.append("\\\\");
                case '\n' -> b.append("\\n");
                case '\r' -> { }
                case '\t' -> b.append("\\t");
                default -> { if (c < 0x20) b.append(String.format("\\u%04x", (int) c)); else b.append(c); }
            }
        }
        return b.toString();
    }

    static void printJson(List<Group> groups, double total, double max) {
        StringBuilder b = new StringBuilder("{\"total\":").append(total).append(",\"max\":").append(max).append(",\"groups\":[");
        for (int i = 0; i < groups.size(); i++) {
            Group g = groups.get(i);
            if (i > 0) b.append(',');
            b.append("{\"test\":\"").append(g.test()).append("\",\"name\":\"").append(esc(g.name()))
             .append("\",\"marks\":").append(g.marks()).append(",\"earned\":").append(g.earned())
             .append(",\"passed\":").append(g.passed()).append(",\"total\":").append(g.total())
             .append(",\"ran\":").append(g.ran()).append(",\"failures\":[");
            for (int j = 0; j < g.failures().size(); j++) {
                Failure f = g.failures().get(j);
                if (j > 0) b.append(',');
                b.append("{\"test\":\"").append(esc(f.test())).append("\",\"message\":\"").append(esc(f.message())).append("\"}");
            }
            b.append("]}");
        }
        System.out.println(b.append("]}"));
    }
}

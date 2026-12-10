import javax.tools.DocumentationTool;
import javax.tools.StandardJavaFileManager;
import javax.tools.ToolProvider;
import java.io.File;
import java.io.IOException;
import java.io.StringWriter;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * Builds the project report from the Javadoc comments.
 *
 *   report/html/index.html        browsable report (Javadoc website)
 *   report/Project-Report.pdf     printable report (needs Google Chrome or Microsoft Edge)
 *
 * Usage:  java tools/ReportBuilder.java [output-folder]
 */
public class ReportBuilder {

    public static void main(String[] args) throws Exception {
        Path out = Paths.get(args.length > 0 ? args[0] : "report").toAbsolutePath();
        Path html = out.resolve("html");
        String cfg = Files.readString(Paths.get("grading.json"), StandardCharsets.UTF_8);
        String title = field(cfg, "problem") + " " + field(cfg, "title") + " - Project Report";
        List<String> packages = list(cfg, "packages");

        deleteTree(out);
        Files.createDirectories(html);

        // 1. Javadoc website
        List<File> sources;
        try (Stream<Path> s = Files.walk(Paths.get("src", "main", "java"))) {
            sources = s.filter(p -> p.toString().endsWith(".java")).map(Path::toFile).collect(Collectors.toList());
        }
        if (sources.isEmpty()) {
            System.out.println("No Java files found in src/main/java.");
            System.exit(1);
        }
        DocumentationTool tool = ToolProvider.getSystemDocumentationTool();
        StandardJavaFileManager fm = tool.getStandardFileManager(null, null, StandardCharsets.UTF_8);
        List<String> options = new ArrayList<>(List.of(
                "-d", html.toString(), "-quiet", "-encoding", "UTF-8", "-docencoding", "UTF-8",
                "-Xdoclint:none", "-author", "-version",
                "-tag", "concept:a:OOP Concepts:", "-tag", "contributor:a:Written by:",
                "-doctitle", title, "-windowtitle", title));
        if (Files.exists(Paths.get("overview.html"))) {
            options.add("-overview");
            options.add("overview.html");
        }
        StringWriter log = new StringWriter();
        boolean ok = tool.getTask(log, fm, null, null, options, fm.getJavaFileObjectsFromFiles(sources)).call();
        if (!ok) {
            System.out.println(log);
            System.out.println("Javadoc failed. Fix the errors above and run make-report again.");
            System.exit(1);
        }
        System.out.println("HTML report : " + html.resolve("index.html"));

        // 2. Single printable page, in a fixed order: overview, then each package and its classes
        StringBuilder body = new StringBuilder();
        body.append("<section class='cover'><h1>").append(esc(title)).append("</h1><p>Generated on ")
            .append(LocalDate.now()).append("</p></section>");
        Path overview = Files.exists(html.resolve("overview-summary.html")) && packages.size() > 1
                ? html.resolve("index.html") : html.resolve("overview-summary.html");
        if (Files.exists(overview)) body.append("<section class='chapter'>").append(main(overview)).append("</section>");
        for (String pkg : packages) {
            Path dir = html.resolve(pkg.replace('.', '/'));
            if (!Files.isDirectory(dir)) continue;
            body.append("<section class='chapter'>").append(main(dir.resolve("package-summary.html"))).append("</section>");
            List<Path> pages;
            try (Stream<Path> s = Files.list(dir)) {
                pages = s.filter(p -> p.toString().endsWith(".html") && !p.getFileName().toString().startsWith("package-"))
                        .sorted().collect(Collectors.toList());
            }
            for (Path p : pages) body.append("<section class='chapter'>").append(main(p)).append("</section>");
        }
        Path print = out.resolve("print.html");
        Files.writeString(print, "<!DOCTYPE html><html><head><meta charset='utf-8'><title>" + esc(title)
                + "</title><style>" + CSS + "</style></head><body>" + body + "</body></html>", StandardCharsets.UTF_8);

        // 3. PDF through a headless browser
        Path pdf = out.resolve("Project-Report.pdf");
        String browser = findBrowser();
        if (browser == null) {
            System.out.println("PDF skipped : Google Chrome or Microsoft Edge not found. Install one, or set CHROME_PATH.");
            System.out.println("              You can also open " + print + " and print it to PDF.");
            return;
        }
        List<String> cmd = new ArrayList<>(List.of(browser, "--headless=new", "--disable-gpu", "--no-pdf-header-footer",
                "--print-to-pdf=" + pdf, print.toUri().toString()));
        if (!System.getProperty("os.name").toLowerCase().contains("win")) cmd.add(1, "--no-sandbox");
        Path profile = Files.createTempDirectory("report-browser");
        cmd.add(1, "--user-data-dir=" + profile);
        Process proc = new ProcessBuilder(cmd).redirectErrorStream(true).redirectOutput(ProcessBuilder.Redirect.DISCARD).start();
        if (!proc.waitFor(120, TimeUnit.SECONDS)) proc.destroyForcibly();
        deleteTree(profile);
        if (Files.exists(pdf) && Files.size(pdf) > 0) {
            System.out.println("PDF report  : " + pdf);
        } else {
            System.out.println("PDF could not be created. Open " + print + " in a browser and print it to PDF.");
        }
    }

    /** Inner HTML of the <main> element, with links and buttons removed for printing. */
    static String main(Path page) throws IOException {
        if (!Files.exists(page)) return "";
        String s = Files.readString(page, StandardCharsets.UTF_8);
        Matcher m = Pattern.compile("(?s)<main[^>]*>(.*)</main>").matcher(s);
        String inner = m.find() ? m.group(1) : "";
        inner = inner.replaceAll("(?s)<button.*?</button>", "")
                     .replaceAll("(?s)<img[^>]*>", "")
                     .replaceAll("<a\\s[^>]*href=\"[^\"]*\"[^>]*>", "<a>")
                     .replaceAll("(?s)<div class=\"sub-title\">.*?</div>", "");
        return inner;
    }

    static String findBrowser() {
        String env = System.getenv("CHROME_PATH");
        if (env != null && new File(env).canExecute()) return env;
        List<String> candidates = new ArrayList<>();
        String os = System.getProperty("os.name").toLowerCase();
        if (os.contains("win")) {
            for (String base : new String[]{System.getenv("ProgramFiles"), System.getenv("ProgramFiles(x86)"), System.getenv("LOCALAPPDATA")}) {
                if (base == null) continue;
                candidates.add(base + "\\Google\\Chrome\\Application\\chrome.exe");
                candidates.add(base + "\\Microsoft\\Edge\\Application\\msedge.exe");
            }
        } else if (os.contains("mac")) {
            candidates.add("/Applications/Google Chrome.app/Contents/MacOS/Google Chrome");
            candidates.add("/Applications/Microsoft Edge.app/Contents/MacOS/Microsoft Edge");
        } else {
            for (String name : new String[]{"google-chrome", "google-chrome-stable", "chromium", "chromium-browser", "microsoft-edge"}) {
                for (String dir : System.getenv().getOrDefault("PATH", "").split(File.pathSeparator)) {
                    candidates.add(dir + "/" + name);
                }
            }
        }
        for (String c : candidates) if (new File(c).canExecute()) return c;
        return null;
    }

    static String field(String json, String key) {
        Matcher m = Pattern.compile("\"" + key + "\"\\s*:\\s*\"([^\"]*)\"").matcher(json);
        return m.find() ? m.group(1) : "";
    }

    static List<String> list(String json, String key) {
        List<String> r = new ArrayList<>();
        Matcher m = Pattern.compile("\"" + key + "\"\\s*:\\s*\\[(.*?)]", Pattern.DOTALL).matcher(json);
        if (m.find()) {
            Matcher v = Pattern.compile("\"([^\"]+)\"").matcher(m.group(1));
            while (v.find()) r.add(v.group(1));
        }
        return r;
    }

    static String esc(String s) {
        return s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }

    static void deleteTree(Path p) throws IOException {
        if (!Files.exists(p)) return;
        try (Stream<Path> s = Files.walk(p)) {
            for (Path x : s.sorted((a, b) -> b.getNameCount() - a.getNameCount()).collect(Collectors.toList())) Files.delete(x);
        }
    }

    static final String CSS = """
        @page { size: A4; margin: 18mm 16mm; }
        body { font-family: 'Segoe UI', Arial, sans-serif; font-size: 10.5pt; color: #1d1d1f; line-height: 1.45; }
        .cover { height: 230mm; display: flex; flex-direction: column; justify-content: center; text-align: center; }
        .cover h1 { font-size: 26pt; margin: 0 0 8mm; }
        .chapter { page-break-before: always; }
        h1 { font-size: 17pt; border-bottom: 2px solid #2b5797; padding-bottom: 2mm; }
        h2 { font-size: 13.5pt; color: #2b5797; margin-top: 7mm; }
        h3 { font-size: 11.5pt; margin-top: 5mm; }
        h1, h2, h3, h4 { break-after: avoid; }
        tr, .member-signature, dl.notes { break-inside: avoid; }
        h4 { font-size: 10.5pt; margin: 4mm 0 1mm; font-family: Consolas, monospace; }
        a { color: inherit; text-decoration: none; }
        code, pre, .member-signature { font-family: Consolas, 'Courier New', monospace; font-size: 9.5pt; }
        pre, .member-signature { background: #f4f6f9; padding: 2mm 3mm; border-radius: 2px; white-space: pre-wrap; }
        table { border-collapse: collapse; width: 100%; margin: 3mm 0; }
        th, td { border: 1px solid #c5cbd3; padding: 1.5mm 2mm; text-align: left; vertical-align: top; }
        th { background: #e8edf4; }
        .summary-table, .caption, .table-tabs { display: none; }
        .summary-table.two-column-summary, .summary-table.three-column-summary { display: grid; }
        .summary-table { grid-template-columns: minmax(30%, max-content) auto; border: 1px solid #c5cbd3; margin: 2mm 0 4mm; }
        .summary-table.three-column-summary { grid-template-columns: minmax(15%, max-content) minmax(25%, max-content) auto; }
        .summary-table > div { padding: 1.2mm 2mm; border-bottom: 1px solid #e1e5ea; }
        .table-header { background: #e8edf4; font-weight: 600; }
        dl.notes dt { font-weight: 600; margin-top: 2mm; }
        dl.notes dd { margin-left: 5mm; }
        .inheritance, .header .sub-title { font-size: 9.5pt; color: #555; }
        ul.block-list, ul.member-list, ul.details-list, ul.summary-list { list-style: none; padding-left: 0; }
        section.detail { border-top: 1px solid #e1e5ea; padding-top: 2mm; }
        """;
}

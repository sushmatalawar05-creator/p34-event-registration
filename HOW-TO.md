# How to work on your project

## 1. Get access
1. Accept the **GitHub invitation** e-mail for your team repository (e.g. `T07-P12`). Every member must accept it.
2. Clone the repository:
   ```
   git clone https://github.com/<organisation>/<your-repo>.git
   ```

## 2. Install (once)

> **Maven is required.** The project is a Maven project: `run-tests` uses Maven to compile your code and run the
> checks. Downloading or cloning the project does **not** install Maven. Without it you will see
> `'mvn' is not recognized as an internal or external command` (Windows) or `mvn: command not found` (Linux / macOS).

| Software | Needed for | Download |
|---|---|---|
| **Java JDK 17 or newer** | compiling and running | adoptium.net (Temurin) |
| **Apache Maven 3.6.3 or newer** | `run-tests` (compiles your code and runs the checks) | maven.apache.org/download.cgi (on Ubuntu: `sudo apt install maven`) |
| **Git** | getting the project and pushing your work | git-scm.com |
| **Google Chrome or Microsoft Edge** | the PDF report only | already on most computers |

### Installing Maven

**Windows**
1. Download the **Binary zip archive** (`apache-maven-3.x.x-bin.zip`) from maven.apache.org/download.cgi.
2. Unzip it to a folder without spaces, e.g. `C:\tools\apache-maven-3.9.11`.
3. Add its `bin` folder to `PATH`: Start → type *environment variables* → **Edit the system environment variables**
   → **Environment Variables** → select **Path** → **Edit** → **New** → `C:\tools\apache-maven-3.9.11\bin` → OK three times.
4. **Close and reopen** Command Prompt so it sees the new `PATH`.

**Linux (Ubuntu / Debian):** `sudo apt install maven` (the version it installs is fine)

**macOS (Homebrew):** `brew install maven`

> Maven inside IntelliJ IDEA, Eclipse or VS Code is **not** enough: the `run-tests` and `make-report` scripts need the
> `mvn` command to work in a normal terminal.

### Check that everything is installed
Open a **new** terminal and run:
```
java -version
mvn -v
git --version
```
`java -version` must show 17 or higher, and `mvn -v` must print a Maven version and the same Java version.
If `mvn -v` says `JAVA_HOME is not defined correctly`, set the `JAVA_HOME` environment variable to your JDK folder
(e.g. `C:\Program Files\Eclipse Adoptium\jdk-21.0.5.11-hotspot`) and open a new terminal.

The **first** `run-tests` needs internet access so Maven can download JUnit (a few minutes). After that it works offline.

## 3. Read the problem
Open `README.md`. It has the tables, the packages, the class diagram, every rule, the expected output and the marks.

## 4. Write your code
- Put your classes in `src/main/java/`, in the package folders shown in the README.
- Do **not** change anything in `src/test/`. The autograder uses its own official copy.
- Write the Javadoc comments and fill in `overview.html` as you go. They are your report and carry 12 marks.

## 5. Check your work on your computer
| Task | Windows | Linux / macOS |
|---|---|---|
| Run all checks and see your score | `run-tests.bat` | `./run-tests.sh` |
| Run your program | `run-tests.bat run` | `./run-tests.sh run` |
| Build your report (HTML + PDF) | `make-report.bat` | `./make-report.sh` |

## 6. Push
```
git add -A
git commit -m "What you changed"
git push
```
Commit small steps often. Each member should commit their own work, because the commit history shows who did what.

## 7. See your score
Within a few minutes of every push:
- a **✓ or ✗** appears next to your latest commit on GitHub. Hover over it to see the score.
- the **Autograder Report** issue in your repository shows every check that failed and why.

Only your **last push before the deadline** counts. Pushes after the deadline are graded for feedback but do not change your marks.

## Rules
- Write the code yourselves. Copying from another team, or code you cannot explain, will be treated as malpractice.
- If you think the autograder is wrong, tell your faculty and quote the check name and message from the Autograder Report.

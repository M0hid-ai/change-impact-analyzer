# Change Impact Analyzer

A Java tool that answers one question: **"If I change this, what else could break?"**

Open a Java project, pick a class or a method, and the tool lists every type that may be affected, how risky each one is, and the chain of dependencies that explains why.

![The window with the affected types](docs/images/window-table.png)

Software Engineering project, Group 6, Topic 6B: *Design and Development of a Software Change Impact Analysis Tool Using Java*.
Muhammad Huzaifa, Mohid Fida, Muhammad Faizan Ameer Chohan, Syed Muhammad Taha Basit.

## Run it

You need a **JDK, version 17 or newer** (a plain Java runtime has no compiler, and the tool needs one).

1. Download `change-impact-analyzer.jar` from the [latest release](https://github.com/M0hid-ai/change-impact-analyzer/releases/latest).
2. Open a terminal in the folder with the file and run `java -jar change-impact-analyzer.jar`. Double-clicking the file also works if your computer opens `.jar` files with Java.
3. Choose **Open project...** and select a folder with Java source, for example `samples/library`.

The same analysis works on the command line:

```
java -jar change-impact-analyzer.jar list samples/library
java -jar change-impact-analyzer.jar analyze samples/library --change "DailyFinePolicy#maximum()"
```

## See a demo

![Guided demo with three small projects](docs/images/demo.gif)

To play it in the real window, run `./scripts/demo.ps1` in PowerShell. To try it yourself, open one of these projects:

| Project | Change to try | What you see |
|---|---|---|
| `samples/shop` | `Price`, `percent(int)` | The method chain warns about 3 types, the baseline about 10 |
| `samples/bank` | `TieredInterest`, `yearlyInterest(long)` | The method chain finds users behind an interface that the baseline misses |
| `samples/clinic` | `Reminder`, `textFor(Appointment)` | A small change with only one affected type |

These three are made-up examples for the demo. They were not part of the experiment below.

## Three ways to trace a change

| Strategy | Option | What it follows |
|---|---|---|
| Direct dependents (baseline) | `--strategy direct` | One step between classes |
| Class chain | `--strategy class` | Every step between classes |
| Method chain (default) | `--strategy method` | Every step between methods and fields |

One step away is high risk, two steps medium, three or more low.

## Results

We changed every method of two projects automatically and recorded what really broke. F1 combines precision (warnings that were right) and recall (real impact that was found).

| Change | Project | Direct | Class chain | Method chain |
|---|---|---|---|---|
| Renamed method | Sample library | 0.47 | 0.36 | **0.64** |
| Renamed method | This tool | **0.36** | 0.18 | 0.33 |
| Changed behaviour | Sample library | 0.69 | 0.69 | **0.81** |
| Changed behaviour | This tool | 0.47 | 0.58 | **0.61** |

Both projects are small and were written by us, so the numbers may not hold for other code. The tool also misses effects that travel through stored data, reflection or configuration files. Details are in the paper, and the raw data is in `results`.

## Documents

- [Research paper](docs/Research-Paper.docx)
- [Project report](docs/Project-Report.docx): requirements, UML, architecture, testing, management
- [Presentation](docs/Presentation.pptx), with speaker notes
- [Viva notes](docs/Viva-Notes.md)

## Repository

| Folder | Content |
|---|---|
| `src/main/java` | The tool |
| `src/test/java` | Its tests, and the experiment in `impact/evaluation` |
| `samples/library` | Sample project with its own tests, used in the experiment |
| `samples/shop`, `bank`, `clinic` | Small projects for the demo |
| `docs` | Documents, diagrams and their PlantUML source |
| `results` | Measurements from the experiment |
| `scripts` | Build, test and experiment scripts for PowerShell |

```powershell
./scripts/build.ps1        # compile and create dist/change-impact-analyzer.jar
./scripts/test.ps1         # run all tests and measure coverage
./scripts/experiment.ps1   # repeat the experiment
./scripts/demo.ps1         # play the guided demo
```

## Third-party software

The tool itself uses only the JDK. Testing uses [JUnit 5](https://junit.org) and [JaCoCo](https://www.jacoco.org), both under the Eclipse Public License 2.0 and included in `lib`. Diagrams are drawn with [PlantUML](https://plantuml.com).

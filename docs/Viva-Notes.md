# Viva notes

Everyone should be able to explain the whole project. Start with the first two sections, then learn your own part well.

## The project in one minute

When a developer changes a class or a method, other code can break. Our tool reads a Java project, finds which code depends on which, and follows those links backwards from the change. It lists every type that may be affected, with a risk level and a reason.

We compared three ways of following the links. To see which is best, we changed every method of two projects automatically and checked what really broke. For changed behaviour, the method chain gave the best balance. For renamed methods, every real break was one step away.

## Demo

1. Start the tool and open `samples/library`.
2. Choose `library.DailyFinePolicy`, then `maximum()`, then **Method chain**, and press **Analyze impact**.
3. Four types appear. Select `OverdueReport` and read the chain at the bottom.
4. Open the **Impact map** tab.
5. Switch to **Direct dependents** and analyze again. Only one type is left, so three effects are missed.

Check `java -version` on the demo computer beforehand. It must be a JDK, 17 or newer. If the demo fails, show `docs/images/demo.gif`.

You can also run `./scripts/demo.ps1` in PowerShell. It plays a guided demo of about one minute with captions, using three small projects: `samples/shop`, `samples/bank` and `samples/clinic`. They were made for the demo and were not part of the experiment.

## Words to know

| Word | Meaning |
|---|---|
| Dependency | A uses B, so A depends on B |
| Impact | What may have to change, or may break, when B changes |
| Type graph | Links between classes, interfaces, enums and records |
| Member graph | Links between methods, fields and constructors |
| Breadth-first search | Visit everything one step away, then two steps, and so on |
| Precision | Of the types we warned about, the share really affected |
| Recall | Of the types really affected, the share we warned about |
| F1 | One number that is high only when precision and recall are both high |
| Baseline | The simple method that others are compared with |
| Mutation | A deliberate small change made to code to see what happens |

## Muhammad Huzaifa: management, requirements, introduction

Read report sections 2 and 7 and paper section I.

- **Why an incremental process?** The experiment needed working software, and early results had to be able to change the design. Each increment left something usable.
- **What is the difference between functional and non-functional requirements?** Functional: what the tool does, such as exporting a report. Non-functional: how well, such as reading a project in under five seconds.
- **How did you validate the requirements?** Each has a yes-or-no criterion, and each functional one is traced to a passing test. The instructor has not reviewed them yet.
- **How does COCOMO work here?** Effort = 2.4 × KLOC^1.05. With 1.687 KLOC this gives 4.2 person-months. It describes conventional development, not the time we spent.
- **What was your biggest risk?** The deadline. The response was to build the engine first and keep every step usable.

## Mohid Fida: literature, UML, architecture

Read report sections 3 and 4 and paper section II. Read the abstracts of all ten references, and as much as possible of Musco et al. [8].

- **What is the research gap?** Musco et al. compared several method-level graphs. They expected class-level graphs to be poor but did not measure it. In the papers we reviewed we found no comparison of both levels on the same Java changes for renames and for behaviour.
- **Can you be sure nobody has done it?** No. We reviewed ten papers, and the paper says so.
- **Why a layered architecture?** The window and the command line share one engine, and each layer can be tested alone.
- **What is the difference between a system sequence diagram and a sequence diagram?** The first shows the user and the system as one box. The second shows the objects inside.
- **Why no entity relationship diagram?** There is no database.

## Muhammad Faizan Ameer Chohan: implementation, methodology

Read report section 5, paper sections III and IV, and the code of `ImpactTraversal`, `MethodChainStrategy`, `ProjectParser` and `DependencyCollector`.

- **How does the tool read code?** It uses the compiler inside the JDK. The compiler tells us exactly which method or class each name refers to.
- **Why not search the text for names?** Two classes can have methods with the same name. A text search would mix them up.
- **Which design pattern do you use?** Strategy. `ImpactStrategy` is an interface with three implementations, so the window does not need to know which one runs.
- **What happens with interfaces?** A call to an interface method is also linked to every method that implements it, because any of them may run.
- **What if classes depend on each other in a circle?** Each node is visited only once, so the search always ends.
- **How fast is the search?** Its time grows with the number of nodes plus links. In our tests it took about 0.01 ms or less, after 83 to 158 ms of reading the code.

## Syed Muhammad Taha Basit: testing, experiment, results

Read report sections 6 and 8, paper section V and the files in `results`.

- **How do you know what really broke?** For a rename, we compile and see which files have errors. For behaviour, we replace the method body with a default result and see which tests fail.
- **What are the main numbers?** For behaviour, F1 of the method chain is 0.81 on the library and 0.61 on the tool. The baseline has 0.69 and 0.47.
- **Is the method chain always best?** No. For renames on our own tool, the baseline was slightly better: 0.36 against 0.33. The class chain has the best recall for behaviour.
- **Why does the tool miss some effects?** Some travel through stored data, with no call between the classes. Some tests also fail only because their preparation uses the changed method.
- **Why were 23 changes left out?** No test noticed them, so we cannot know their real impact.
- **What does 92.9% coverage mean?** The tests ran 806 of the tool's 868 code lines. It does not prove that there are no bugs.
- **Can the results be generalised?** Not yet. There are two small projects, both our own, and the changes are artificial.

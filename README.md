# A2-ShiYuxuan

PROG2004 Object Oriented Programming, Assessment 2

Shi Yuxuan

A scripted, single-day theme park simulation. `AssignmentTwo.main` runs eight independent demonstrations and prints the outcome of each operation. The project uses the Java standard library and has no external dependencies.

[Private GitHub repository](https://github.com/ShiYuxuan88/A2-ShiYuxuan)

## Build and run

Use JDK 21 from the project root. In PowerShell:

```powershell
[Console]::OutputEncoding = [Text.UTF8Encoding]::new($false)
javac -encoding UTF-8 -d out (Get-ChildItem src/*.java).FullName
java -cp out AssignmentTwo
```

In a POSIX shell use `javac -encoding UTF-8 -d out src/*.java` and the same `java` command. In an IDE, open the folder, mark `src` as the source root, and run `AssignmentTwo`.

## What to look for

| Part | Demonstration | Expected evidence |
| --- | --- | --- |
| 1 | Person validation and natural visitor ordering | Visitor 101 (age 12) precedes 102 and 103 (age 27). A negative age is rejected. |
| 2 | Attractions, operator assignment and inspection | Ride and toilet report closed during inspection, then reopen with a recorded outcome. |
| 3 | FIFO waiting line | Visitor 303 arrives first and is served first. Duplicate queue entry and empty removal are reported. |
| 4 | Visit history | The history records four seats. In the name/pass view, Alex Chen with the Annual pass appears before Alex Chen with the Day pass. |
| 5 | Cycles | Sky Wheel refuses without an operator, while closed, and with an empty line. Harbour Lights counts an empty performance as its second cycle. |
| 6 | Park-wide reporting | R60 and S60 each serve two seats. Across the park, four seats represent two unique visitors. |
| 7 | Save and restore | Both clean and damaged-file restores report `full state match = true`. The damaged copy has two invalid records. Missing and unreadable paths are reported and the cleanly restored ride can run again. |
| 8 | Concurrent operation | Two worker names appear. The ride serves five seats, the show serves four, and the shared total agrees with the history sum of nine. Eight individual visitors account for those seats. |

## Design decisions

- **Encapsulation and inheritance.** `Person` validates immutable fields. `Attraction` holds the operator, queue, history and capacity, and returns copies for reporting and backup. Both `Ride` and `Show` inherit that implementation.
- **Abstraction and polymorphism.** `Attraction.runCycle` calls each subtype's `cycleRefusalReason`. Separately, `Staff.performInspection` accepts an `Inspectable`. A ride and a toilet share that contract while a show has no inspection operations. The demonstration reopens each item when inspection finishes and records any follow-up outcome.
- **Collection choice.** `ArrayDeque` provides FIFO `offer` and `poll`. A duplicate ID already waiting is rejected by a linear membership check. `ArrayList` preserves visit order and repeated visits, and sorted copies support natural age order and the name/pass comparator. `LinkedHashMap` provides direct ID lookup and stable registration order. `HashSet` removes duplicates using visitor ID equality and hashing.
- **File design.** A versioned UTF-8 TSV file stores attraction, operator, inspection state, cycles, waiting visitors and served visitors. The writer takes per-attraction snapshots while the simulation is paused. It writes a temporary file first and atomically replaces the destination on a filesystem that supports atomic moves. The reader validates each row, skips malformed rows with a line number, and accepts the remaining records. Each demonstration writes to a new directory under `park-data/`.
- **Concurrency.** One task per attraction runs in a fixed-size pool. The attraction's synchronized cycle keeps its own queue, history and cycle count together. Each worker adds the number served to a shared synchronized tally. The main thread waits for each future, then checks the total against the histories. An interrupted run stops its workers before a new run can start. The order of worker output varies between runs.

## Development record

OpenAI Codex assisted with reading the brief, designing and implementing the Java project, verifying the demonstrations, and drafting bilingual rehearsal material. The GitHub commits record the incremental work in that assisted session. Student work and WakaTime evidence should be reported as actually recorded.

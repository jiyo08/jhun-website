# ScholarMatch

**Scholarship Applicant Management and Preliminary Screening System Using Data Structures and Algorithms**

Offline, single-user Java Swing desktop prototype based on the approved project scope and the DSA Semestral Project Full Instructions.

## Requirements
- OpenJDK / JDK 21 or later
- Windows, macOS, or Linux desktop environment
- No database, network connection, or third-party Java library is required

## Build and run

### Windows
1. Extract the project ZIP.
2. Open the extracted `ScholarMatch` folder in Command Prompt.
3. Run `build.bat`.
4. Run `run.bat`.

### macOS / Linux
1. Extract the project ZIP and open a terminal in the `ScholarMatch` folder.
2. Run `chmod +x build.sh run.sh` if needed.
3. Run `./build.sh`.
4. Run `./run.sh`.

The application entry point is `scholarmatch.app.Main`. Build output is placed in `out/`. A prebuilt executable JAR is also included; run it with `java -jar ScholarMatch.jar` if JDK 21+ is installed.

## Main GUI functions
- **Dashboard & Applicants:** register, validate, list, delete, and undo applicant records; view active-record, queue, undo, and hash-load indicators.
- **Search & Screening:** find an applicant by trimmed, case-sensitive Applicant ID and run the two sample screening checks.
- **Queue & DSA:** enqueue IDs, process the oldest ID, view queue contents, display ascending academic-rating order from the recursive BST, and display the binary max-heap priority snapshot.
- **Demo records:** load five fictional records into an empty session for demonstration.

## Implemented data structures
1. Custom dynamic array — active applicant registry.
2. Linear-probing hash table — Applicant ID lookup, tombstones, and rehashing.
3. Expandable circular FIFO queue — applicant ID processing.
4. Array-backed LIFO stack — deleted-record recovery.
5. Recursive, unbalanced BST — ascending academic-rating traversal; equal ratings go right.
6. Custom binary max-heap — illustrative order: number of sample rules met, higher academic rating, lower household income, then Applicant ID.

No linked list is included, in accordance with the researcher's approved scope. Built-in Java collections are used only for supporting output/snapshots and not to replace the required custom structures.

## Sample screening rules
- Academic rating >= 85 on a 0–100 scale.
- Annual household income <= PHP 250,000.

Both are fixed classroom placeholders. They are not official CHED, UniFAST, UNO-R, or scholarship-provider requirements. Screening output is not an eligibility or award decision. The heap order is also illustrative only.

## Data handling and limitations
- Applicant records exist only in memory and are cleared when the application closes.
- The application is offline and single-user.
- It has no authentication, database persistence, document verification, online submission, institutional integration, official eligibility decision, scholarship allocation, or award distribution.
- The session activity log is not a permanent audit log.
- Queue entries store IDs; if a queued applicant is deleted, processing reports that the ID is no longer active.
- The BST is not self-balancing and can become skewed.
- The GUI has been launch-checked, but full manual GUI acceptance testing on the target computer is still required.

## Testing
Build and run the dependency-free smoke tests:

```bash
./test.sh
```

The test harness covers 14 selected checks, including numeric validation, registration and lookup, duplicate IDs, hash collision/tombstone/rehashing, queue FIFO/wraparound/growth/empty behavior, deletion and undo, undo-conflict retention, BST duplicate ratings, heap priority, and the screening disclaimer.

## Empirical benchmark
Run:

```bash
java -cp out scholarmatch.util.BenchmarkRunner benchmark-results.csv
```

The benchmark performs five trials at sizes 100, 1,000, and 5,000 for hash lookup, dynamic-array append, circular-queue enqueue/dequeue, BST insertion/traversal, and heap insertion/removal. It writes actual elapsed nanoseconds to CSV. Results vary by machine and must be reported with the computer, operating system, JDK, and trial method. Do not present theoretical Big-O as measured runtime.

## Package structure

```text
src/main/java/scholarmatch/
  app/Main.java
  model/Applicant.java
  service/ScholarMatchService.java
  structures/
    DynamicArray.java
    ApplicantHashTable.java
    CircularQueue.java
    UndoStack.java
    GpaBinarySearchTree.java
    PriorityQueue.java
  ui/ScholarMatchFrame.java
  util/BenchmarkRunner.java
src/test/java/scholarmatch/ScholarMatchSmokeTest.java
```

## Important academic note
The DSA course instructions require students to understand and defend their source code, document their own contributions, complete GUI acceptance testing, and retain actual testing/benchmark evidence. Review the source, run it from a clean extracted copy, verify the interface on the submission computer, and update the paper to match the final version before submission.

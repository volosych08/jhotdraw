# Unit tests for the liners (org.jhotdraw.draw.liner)

JUnit 4 tests that secure the refactoring of `ElbowLiner`, `CurvedLiner` and `SlantedLiner`
into the new superclass `AbstractLiner`.

- `LinerGoldenMasterTest` – 96 characterization tests. They compare the path of every liner in
  16 situations with `resources/liner-golden-master.txt`, which was recorded from the code
  *before* the refactoring (with `GoldenMasterGenerator`).
- `LinerBehaviourTest` – 8 tests that describe what the liners must do.
- `AbstractLinerTest` – 9 tests for the code that was extracted into `AbstractLiner`.

Run them with JUnit 4.13, with the compiled modules `org.jhotdraw7.draw`,
`org.jhotdraw7.application`, `org.jhotdraw7.nanoxml` and `net.n3.nanoxml` on the classpath
and `src/test/resources` as a resource folder. Result: 113 tests, 0 failures.

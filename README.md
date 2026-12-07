# PROG2004 Object Oriented Programming — Assessment 2

## Theme park attraction and visitor management backbone (Java)

A class-level model of a theme park's day of operation: staff who operate attractions,
visitors who queue for them, attractions that run in cycles, a park that holds them all,
a backup file that survives a restart, and attractions that run at the same time.

There is no user interface. `AssignmentTwo.main` is a scripted simulation of one day: it
walks through the eight parts of the brief in order and prints every state change, because
the console is the only window into a running system.

## How to run

Compile and run with the JDK (Java 8 or later), from the project root:

```
javac -encoding UTF-8 -d out src/*.java
java -cp out AssignmentTwo
```

With Maven, if it is installed:

```
mvn -q compile
java -cp target/classes AssignmentTwo
```

The program creates `park-data.txt` (a real backup) and `park-data-damaged.txt` (a file
written on purpose with three broken lines) in the working directory. Both are ignored by
Git. `console-output.txt` in this folder is a saved run of the finished program.

## Classes

- `Person` — abstract base holding the identifier and name, validated once in the
  constructor. No setters, so an object can never be moved into an invalid state.
- `Visitor` — a person plus age. `Comparable` by age, `equals`/`hashCode` by identifier.
- `Staff` — a person plus role; owns `performInspection(Inspectable, String)`.
- `Inspectable` — the interface shared by everything staff can inspect.
- `InspectionState` — the inspection state machine, held as a component by `Ride` and
  `Toilet` so the logic exists once.
- `Attraction` — abstract: identity, waiting line, visit history, operator, cycle counter
  and the final `runCycle()` template method.
- `Ride` — an attraction that needs a waiting visitor and can be closed for inspection.
- `Show` — an attraction that performs to an empty house and cannot be inspected.
- `Toilet` — a facility that can be inspected but is not an attraction.
- `Park` — the map of attractions plus the park-wide ledger.
- `ParkLedger` — the shared, synchronised tally of seats and distinct visitors.
- `ParkRepository` — saves the park to a text file and loads it back, tolerating damage.
- `CycleTask` — one attraction's share of a concurrent run, as a `Callable`.
- `AssignmentTwo` — the eight demonstrations.

## Design decisions

**Abstract `Attraction`.** A generic attraction is meaningless, so the class is abstract and
`new Attraction(...)` does not compile. That is stricter than throwing an exception in the
constructor.

**Template method for a cycle.** `runCycle()` is `final` and holds the whole shared routine
(operator? closed? allowed? take visitors, archive, count, log). Subclasses supply only the
rule — `canRun()` — and the wording used when the rule says no. Ride and Show therefore
share one machine but behave differently.

**Interface plus composition for inspection.** `Ride` already extends `Attraction`, and Java
allows one superclass, so inspection cannot arrive through a second parent. `Toilet` is not
an attraction at all. The only thing that fits both is an interface whose contract holds
nothing attraction-specific, with the state machine in `InspectionState`.

**Identity, not attributes.** Two `Visitor` objects are the same person when their
identifiers match. That is what lets the park count a visitor once across several
attractions while the history still records every visit.

**Ordering that disagrees with equality.** Natural ordering is by age, so two visitors of the
same age compare as 0 while `equals` returns false. The contract allows it; the Javadoc says
so, because a `TreeSet` of visitors would silently drop people who share an age.

**Single ordered backup file.** One stream means the park is one atomic thing to save, and a
missing file costs the whole park rather than half of it — the failure the brief asks to be
handled gracefully.

## Collections and why

- Waiting line — `ArrayDeque` as a `Queue`. First in, first out, no size limit, O(1) at both
  ends. An `ArrayList` would shift every element on removal; a `PriorityQueue` would serve by
  priority rather than arrival.
- Visit history — `ArrayList`. Append-only, the same visitor may legitimately appear several
  times, and iteration is the common operation.
- Attraction registry — `HashMap` keyed by identifier. One lookup instead of a scan, and the
  key enforces uniqueness by itself.
- Distinct visitors — `HashSet` in the ledger. Uniqueness comes from `equals`/`hashCode`, so
  counting people is O(1) per service instead of a nested loop.
- Two orderings — `Comparable` for age and an explicit `Comparator` (name, then age) for the
  second view. Both sort a copy, so the recorded service order is never destroyed.

## Error handling

Every file operation uses try-with-resources, so streams close on success and on failure. A
missing file produces an empty park with an explanation; a line that cannot be parsed is
reported with its line number and skipped while the rest of the file still loads; an
`IOException` while reading returns an empty park instead of a stack trace.

## Concurrency

Each attraction is run by exactly one task, so its queue and history need no locking. The one
piece of state that every attraction writes to is the `ParkLedger`, and its `recordService`
method is `synchronized`, so the seat counter and the distinct visitor set always change
together. Tasks are submitted to a fixed thread pool and joined with `Future.get()`, which is
also where the final total is checked against the sum of the individual histories.

## Part coverage

1. People modelled, printed, ordered by age, identity compared, invalid input rejected.
2. Ride, show, toilet; operator assigned and removed; ride and toilet inspected through one
   method; ride refuses to run while closed.
3. FIFO line: join, serve next, display in arrival order, clear refusal when empty.
4. History: record, membership by identity, count, service order, age order, name-then-age order.
5. Cycles: refusals for no operator, empty line and closed attraction; successful cycles that
   move visitors from line to history; per-attraction seats per cycle and cycle count.
6. Park: registration with duplicate rejection, lookup by identifier, seats per attraction,
   distinct visitors across the park.
7. Backup and restore, compared field by field, plus missing file and damaged file.
8. Three attractions running in a thread pool, joined, with the shared total cross-checked.
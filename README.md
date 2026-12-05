# Low-Level Design Practice

Java exercises for low-level design and concurrency.

## Build and test

Install JDK 21 and Maven, then run from the repository root.

```sh
mvn test
```

## Exercises

- `prep.concurrency` contains a bounded blocking queue with a producer and consumer stress test.
- `prep.parkinglot` contains the starting point for a parking lot design exercise.

Exercise code lives in `src/main/java`. Tests follow the same package layout in `src/test/java`.

# PalindromeCheckerApp

An interactive console application in Java that checks whether text is a palindrome
(it reads the same forwards and backwards). It was built over 13 use cases, and each one adds a
different way of solving the same problem, so the project doubles as a tour of Java data structures.

## Features (use cases)

| UC | Feature | Where |
|----|---------|-------|
| 1 | Application entry and welcome message | `PalindromeCheckerApp`, `PalindromeMenu` |
| 2-3 | Basic check by reversing the string | `PalindromeStrategies.ReverseString` |
| 4 | Two-pointer technique | `PalindromeStrategies.TwoPointer` |
| 5 | Stack (last in, first out) | `PalindromeStrategies.StackBased` |
| 6 | Queue + Stack (first in, first out vs last in, first out) | `PalindromeStrategies.QueueAndStack` |
| 7 | Deque (compare both ends) | `PalindromeStrategies.DequeBased` |
| 8 | Singly linked list (fast/slow pointers, reverse second half) | `PalindromeStrategies.LinkedListBased` |
| 9 | Recursion | `PalindromeStrategies.Recursive` |
| 10 | Ignore case, spaces and punctuation | `TextNormalizer` |
| 11 | Encapsulated service class | `PalindromeService` |
| 12 | Strategy pattern: swap algorithms at runtime | `PalindromeStrategy` |
| 13 | Performance comparison of all strategies | `PerformanceBenchmark` |

## Design notes

- `PalindromeService` normalizes the text once, then hands it to whichever `PalindromeStrategy` is
  selected, so all seven algorithms give identical answers (a test checks this on 2000 random strings).
- Text with no letters or digits (empty, `"!!!"`) and `null` are treated as **not** a palindrome.
- The recursive strategy uses one stack frame per pair of characters, so a very long input would crash
  the JVM. The service catches that and reports "text is too long for the Recursive strategy" instead.
- The benchmark warms each strategy up before timing it, because Java optimizes code as it runs.
  Exact timings differ by machine and by run, so compare the order and not the numbers.

## Run

Requires JDK 17 or newer.

```bash
mkdir out
javac -d out App/src/*.java App/test/*.java
java -cp out PalindromeCheckerApp            # interactive menu
java -cp out PalindromeCheckerApp --demo     # sample words through every strategy
java -cp out PalindromeTests                 # tests, no libraries needed
```

### Menu

```
1. Check text with one strategy
2. Check text with ALL strategies
3. Compare strategy performance
0. Exit
```

## Project structure

```
App/src/    application code (PalindromeMenu = interactive UI, PalindromeService = engine)
App/test/   dependency-free test runner
```

# Description
Solutions for https://adventofcode.com/2026 human written in Java with Maven.

# Build and run
Tests for specific day challenges are written as unit tests (JUnit). The idea is that the source classes are implementing algorithms and tests are providing inputs and validating results. 

It means that test class is basically a part of specific AoC day solution.

To run all tests use the following command:
```shell
mvn -B test --file pom.xml
```

# Generate placeholders for a day

```shell
mvn antrun:run@generate-class -DdayNumber=11 -DclassName=LogisticSoftware
```
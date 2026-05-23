# Membership Service

## Java version

- Java 21 (any JDK >= 14 will work)
- Lombok 1.18.30 — already bundled in `lib/lombok-1.18.30.jar`.

## Commands to run

From the project root (`MemberShipService/`):

```bash

# 1. Compile
rm -rf out && mkdir out
find src -name "*.java" > sources.txt
javac -d out \
      -cp lib/lombok-1.18.30.jar \
      -processorpath lib/lombok-1.18.30.jar \
      -encoding UTF-8 \
      @sources.txt

# 2. Run the demo
java -cp out:lib/lombok-1.18.30.jar Main
```

The demo in `src/Main.java` exercises every requirement: list plans/tiers, subscribe, upgrade, downgrade, cancel, scheduler-driven auto-promotion / auto-demotion, expiry, and a 10-thread concurrency stress test.

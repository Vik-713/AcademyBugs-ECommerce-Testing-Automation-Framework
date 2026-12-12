# AcademyBugs Apache JMeter Performance Test Plans

This directory provides three Apache JMeter (`.jmx`) test plans covering baseline, controlled load, and bounded capacity/stress testing of verified AcademyBugs endpoints.

## Safety & Authorization Policy

- **Public Target Protection:** Never run aggressive load or stress tests against the public educational website (`https://academybugs.com/`).
- Only `baseline-test.jmx` defaults to `https://academybugs.com/` with strict safety limits (`2` virtual users, `4s` ramp-up, `2` loops, `1000ms` think time).
- Both `load-test.jmx` and `stress-test.jmx` default strictly to `http://127.0.0.1:8089` (the bundled local controlled mock server in `jmeter/mock-server/server.js`) so capacity experiments cannot accidentally impact public infrastructure.

## Test Plans Overview

| Scenario ID | File | Default Target | Threads | Ramp-Up | Loops | Assertions & Thresholds |
| :--- | :--- | :--- | :--- | :--- | :--- | :--- |
| **JM-01** | `scenarios/baseline-test.jmx` | `https://academybugs.com` | 2 | 4s | 2 | HTTP 200 + Catalog product assertion |
| **JM-02** | `scenarios/load-test.jmx` | `http://127.0.0.1:8089` | 5 | 15s | 3 | HTTP 200 + Response Duration <= 5000ms |
| **JM-03** | `scenarios/stress-test.jmx` | `http://127.0.0.1:8089` | 25 | 30s | 5 | HTTP 200 + Duration <= 3000ms (`stoptest` on failure) |

## Starting the Controlled Local Mock Server

For `JM-02` and `JM-03` local validation:

```bash
node jmeter/mock-server/server.js
```

## Executing Tests in Non-GUI Mode

Ensure `jmeter` (Apache JMeter 5.6+) is installed and on your `PATH`, then run from inside `jmeter/`:

```bash
cd jmeter
mkdir -p results reports

# Scenario 1: Baseline Performance Test (public site with conservative 2-user limit)
jmeter -n -t scenarios/baseline-test.jmx -l results/baseline-results.jtl -e -o reports/baseline-report

# Scenario 2: Load Test (against running local mock server on 127.0.0.1:8089)
jmeter -n -t scenarios/load-test.jmx -l results/load-results.jtl -e -o reports/load-report

# Scenario 3: Stress/Capacity Test (against running local mock server ONLY)
jmeter -n -t scenarios/stress-test.jmx -l results/stress-results.jtl -e -o reports/stress-report
```

### Overriding Parameters via CLI Properties

All three `.jmx` plans support `-J` property overrides:

```bash
jmeter -n -t scenarios/load-test.jmx -Jhost=127.0.0.1 -Jport=8089 -Jthreads=10 -Jrampup=20 -Jloops=4 -l results/load-results.jtl -e -o reports/load-report
```

## Opening in JMeter GUI

1. Launch Apache JMeter GUI (`jmeter`).
2. Select **File -> Open** and choose a `.jmx` file from `jmeter/scenarios/`.
3. Inspect Thread Group settings (`User Defined Variables`, `threads`, `rampup`, `loops`) before running.

## Interpreting Results

- **Average / Min / Max Response Time (ms):** Baseline latency health; watch for rising averages as concurrency scales.
- **90th / 95th Percentile:** Tail latency experienced by the slowest 5–10% of requests (key capacity indicator in JMeter HTML Dashboard Statistics table).
- **Throughput (req/sec):** Sustainable request processing rate across the sampled duration.
- **Error %:** Percentage of failed HTTP requests or failed response/duration assertions (`0.00%` target threshold).

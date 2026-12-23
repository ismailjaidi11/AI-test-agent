# AI Test Agent for Java

An AI agent that reads a Java class and its Javadoc, writes JUnit 5 tests,
runs them with Maven, and decides whether a failure comes from the test
or from the code.

## How it works

1. Read the class. The Javadoc is treated as the specification.
2. Ask an LLM (Gemini) to write the JUnit tests.
3. Run them with `mvn test`.
4. If a test fails, ask the LLM who is wrong:
   - **the test**: the agent fixes it and runs again (5 attempts max)
   - **the code**: the agent stops and writes a bug report

If the tests only pass after being modified, the result is marked
`A_VERIFIER` (needs human review) instead of `OK`.

## Results

I injected 6 bugs, one at a time, into a small `Robot` class.

| Injected bug | Run 1 (mixed models) | Run 2 (flash-lite only) |
|---|---|---|
| Overheats at 30 min instead of above 30 | found | missed |
| Refuses a job using the exact battery left | found | found |
| Recharge goes above the maximum | found | missed |
| Blocked robot stays blocked after recharge | found | found |
| Wrong priority between two states | found | found |
| Blank name accepted | missed | flagged for review |
| **Total found** | **5/6** | **3/6** |

No false alarm on the correct version in either run.

Run 1 used `gemini-3.5-flash` and `gemini-3.1-flash-lite`, because of API
quotas. The analysis prompt was also improved between the two runs.

## Limitations

- Small benchmark: one class, six bugs, one run per setup.
- The agent may change a correct test until it passes. This is why the
  human review status exists.
- Some reports find the right bug but also blame a correct method.

## Setup

Requires Python 3, Java 17+, Maven and a Gemini API key.

```
pip install google-genai
setx GEMINI_API_KEY "your_key"
```

Open a new terminal, then:

```
python agent.py        # analyse the Robot class
python benchmark.py    # run the benchmark
```

## Files

- `llm.py`: Gemini calls, with retries and fallback models
- `agent.py`: the agent loop
- `benchmark.py`: injects the bugs and records the verdicts
- `java-target/`: Maven project containing the class under test
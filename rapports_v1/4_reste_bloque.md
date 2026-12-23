VERDICT: CODE_BUG

The following bugs were found:

1.  **Method:** `recharge(int amount)`
    **Javadoc rule:** "A BLOCKED robot becomes NORMAL."
    **Expected:** `State.NORMAL`
    **Actual:** `State.BLOCKED` (The code does not change the state if the robot is blocked).

2.  **Method:** `recharge(int amount)`
    **Javadoc rule:** "An OVERHEATED robot stays OVERHEATED."
    **Expected:** `State.OVERHEATED`
    **Actual:** `State.NORMAL` (The code explicitly changes the state to `NORMAL` if it is `OVERHEATED`).

**Corrected logic should be:**
```java
public void recharge(int amount) {
    if (amount <= 0) {
        throw new IllegalArgumentException("amount must be > 0");
    }
    battery += Math.min(amount, maxBattery - battery);
    if (state == State.BLOCKED) {
        state = State.NORMAL;
    }
}
```
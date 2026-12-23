BUG

VERDICT: CODE_BUG

Root causes:

1.  **Method: `work(int minutes)`**
    *   **Javadoc rule broken:** "If the robot is not NORMAL or its battery is too low for the whole job, nothing changes." (Also implies ability to work when battery == minutes).
    *   **Expected:** `work` should allow the job if `battery >= minutes`.
    *   **Actual:** `work` fails if `battery <= minutes` (using `<=` instead of `<`), preventing the robot from working when the battery is exactly the required amount.

2.  **Method: `recharge(int amount)`**
    *   **Javadoc rule broken:** "A BLOCKED robot becomes NORMAL."
    *   **Expected:** `recharge` should set the state to `NORMAL` even if the battery was already full (or if the recharge amount results in a full battery).
    *   **Actual:** `recharge` only sets the state to `NORMAL` if the internal `battery` variable is incremented by the `recharge` logic. If `battery` is already at `maxBattery`, the addition is 0, the state change logic is skipped, and the robot remains `BLOCKED`.
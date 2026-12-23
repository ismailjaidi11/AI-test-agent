BUG

VERDICT: CODE_BUG

Root causes:
* Method: `recharge(int amount)`
* Javadoc rule broken: "A BLOCKED robot becomes NORMAL."
* Expected: `recharge` should set `state` to `NORMAL` regardless of whether the robot was `BLOCKED` or `OVERHEATED`.
* Actual: The implementation only sets `state` to `NORMAL` if the robot is `OVERHEATED`, failing to transition `BLOCKED` to `NORMAL`.
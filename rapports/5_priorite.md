BUG

VERDICT: CODE_BUG

Root causes:
- Method `work(int minutes)`: Javadoc states "After the job, the robot becomes BLOCKED if its battery is 0; otherwise OVERHEATED if the job lasted more than 30 minutes." The implementation logic `if (battery == 0 && minutes <= 30)` fails to set state to `BLOCKED` if `minutes > 30` even if `battery` reaches `0` (it incorrectly leaves it `OVERHEATED` or falls through).
- Method `work(int minutes)`: The condition `if (battery == 0 && minutes <= 30)` is incorrectly coupled, causing a robot with 0 battery after a job > 30 minutes to result in an inconsistent state or logic flow.
- The test failure in `coolDownDoesNotChangeOtherStates` occurs because `work(100)` on a robot with `maxBattery=100` leaves the battery at 0. Due to the faulty `work` logic, the robot is marked `OVERHEATED` instead of `BLOCKED`. Because it is `OVERHEATED`, `coolDown()` transitions it to `NORMAL`, causing the assertion to fail.
- The test failure in `rechargeFixesBlockedState` occurs because the `work(100)` call leaves the robot `OVERHEATED` (as `100 > 30`), so it is not in the `BLOCKED` state when `recharge` is called.
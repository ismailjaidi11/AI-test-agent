VERDICT: CODE_BUG

Method: `work(int minutes)`
Javadoc rule broken: "After the job, the robot becomes BLOCKED if its battery is 0; otherwise OVERHEATED if the job lasted more than 30 minutes."
Expected: When `minutes` is equal to 30 and the battery is not depleted to 0, the robot's state should remain `NORMAL`.
Actual: The robot's state becomes `OVERHEATED` because the condition `minutes >= 30` is used instead of `minutes > 30`.
VERDICT: CODE_BUG

The method `recharge(int amount)` violates the Javadoc requirement "Recharges the battery, never above maxBattery."

1. **Method**: `recharge(int amount)`
2. **Javadoc rule broken**: "Recharges the battery, never above maxBattery."
3. **Expected**: The battery level should be capped at `maxBattery` (e.g., if battery is 80 and `maxBattery` is 100, adding 50 should result in 100).
4. **Actual**: The current implementation `battery += amount;` does not check for `maxBattery`, allowing the battery to exceed the defined limit (e.g., 80 + 50 = 130).
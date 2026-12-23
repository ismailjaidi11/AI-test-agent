package robot;

/**
 * A battery-powered robot. It is NORMAL, OVERHEATED or BLOCKED,
 * and can only work in the NORMAL state.
 */
public class Robot {

    public enum State { NORMAL, OVERHEATED, BLOCKED }

    private final String name;
    private final int maxBattery;
    private int battery;
    private State state;

    /**
     * Creates a robot with a full battery, in the NORMAL state.
     *
     * @param name       the robot's name
     * @param maxBattery the maximum battery level (must be > 0)
     * @throws IllegalArgumentException if name is null or blank,
     *                                  or if maxBattery <= 0
     */
    public Robot(String name, int maxBattery) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("name is required");
        }
        if (maxBattery <= 0) {
            throw new IllegalArgumentException("maxBattery must be > 0");
        }
        this.name = name;
        this.maxBattery = maxBattery;
        this.battery = maxBattery;
        this.state = State.NORMAL;
    }

    /**
     * Makes the robot work, using 1 battery unit per minute.
     * If the robot is not NORMAL or its battery is too low for
     * the whole job, nothing changes.
     * After the job, the robot becomes BLOCKED if its battery is 0;
     * otherwise OVERHEATED if the job lasted more than 30 minutes.
     *
     * @param minutes the duration of the job (must be > 0)
     * @return true if the job was done, false otherwise
     * @throws IllegalArgumentException if minutes <= 0
     */
    public boolean work(int minutes) {
        if (minutes <= 0) {
            throw new IllegalArgumentException("minutes must be > 0");
        }
        if (state != State.NORMAL || battery < minutes) {
            return false;
        }
        battery -= minutes;
        if (battery == 0) {
            state = State.BLOCKED;
        } else if (minutes > 30) {
            state = State.OVERHEATED;
        }
        return true;
    }

    /**
     * Cools the robot down. An OVERHEATED robot becomes NORMAL
     * after a single call. Other states are unchanged.
     */
    public void coolDown() {
        if (state == State.OVERHEATED) {
            state = State.NORMAL;
        }
    }

    /**
     * Recharges the battery, never above maxBattery.
     * A BLOCKED robot becomes NORMAL.
     * An OVERHEATED robot stays OVERHEATED.
     *
     * @param amount the units to add (must be > 0)
     * @throws IllegalArgumentException if amount <= 0
     */
    public void recharge(int amount) {
        if (amount <= 0) {
            throw new IllegalArgumentException("amount must be > 0");
        }
        battery += Math.min(amount, maxBattery - battery);
        if (state == State.BLOCKED) {
            state = State.NORMAL;
        }
    }

    public String getName() { return name; }

    public int getMaxBattery() { return maxBattery; }

    public int getBattery() { return battery; }

    public State getState() { return state; }
}

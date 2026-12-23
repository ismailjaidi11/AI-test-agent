package robot;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.*;

class RobotAgentTest {

    private Robot robot;
    private final String NAME = "TestBot";
    private final int MAX_BATTERY = 100;

    @BeforeEach
    void setUp() {
        robot = new Robot(NAME, MAX_BATTERY);
    }

    @Test
    void constructor_ValidParameters_InitializesCorrectly() {
        assertEquals(NAME, robot.getName());
        assertEquals(MAX_BATTERY, robot.getMaxBattery());
        assertEquals(MAX_BATTERY, robot.getBattery());
        assertEquals(Robot.State.NORMAL, robot.getState());
    }

    @ParameterizedTest
    @ValueSource(strings = {""})
    void constructor_InvalidName_ThrowsException(String name) {
        assertThrows(IllegalArgumentException.class, () -> new Robot(name, 100));
    }

    @Test
    void constructor_NullName_ThrowsException() {
        assertThrows(IllegalArgumentException.class, () -> new Robot(null, 100));
    }

    @ParameterizedTest
    @ValueSource(ints = {0, -1})
    void constructor_InvalidMaxBattery_ThrowsException(int maxBattery) {
        assertThrows(IllegalArgumentException.class, () -> new Robot("Bot", maxBattery));
    }

    @Test
    void work_ValidJob_UpdatesBatteryAndState() {
        assertTrue(robot.work(10));
        assertEquals(90, robot.getBattery());
        assertEquals(Robot.State.NORMAL, robot.getState());
    }

    @Test
    void work_JobLongerThan30Minutes_SetsStateToOverheated() {
        assertTrue(robot.work(31));
        assertEquals(Robot.State.OVERHEATED, robot.getState());
    }

    @Test
    void work_ExactlyZeroBatteryRemaining_SetsStateToBlocked() {
        assertTrue(robot.work(MAX_BATTERY));
        assertEquals(0, robot.getBattery());
        assertEquals(Robot.State.BLOCKED, robot.getState());
    }

    @Test
    void work_InsufficientBattery_ReturnsFalseAndNoStateChange() {
        assertFalse(robot.work(MAX_BATTERY + 1));
        assertEquals(MAX_BATTERY, robot.getBattery());
    }

    @Test
    void work_NotNormalState_ReturnsFalse() {
        robot.work(31); // Becomes OVERHEATED
        assertFalse(robot.work(1));
    }

    @Test
    void work_InvalidMinutes_ThrowsException() {
        assertThrows(IllegalArgumentException.class, () -> robot.work(0));
    }

    @Test
    void coolDown_WhenOverheated_BecomesNormal() {
        robot.work(31);
        robot.coolDown();
        assertEquals(Robot.State.NORMAL, robot.getState());
    }

    @Test
    void coolDown_WhenNotOverheated_StateUnchanged() {
        robot.coolDown();
        assertEquals(Robot.State.NORMAL, robot.getState());
        
        robot.work(100); // Becomes BLOCKED
        robot.coolDown();
        assertEquals(Robot.State.BLOCKED, robot.getState());
    }

    @Test
    void recharge_ValidAmount_IncreasesBattery() {
        robot.work(20);
        robot.recharge(10);
        assertEquals(90, robot.getBattery());
    }

    @Test
    void recharge_ExceedMaxBattery_CapsAtMax() {
        robot.work(20);
        robot.recharge(50);
        assertEquals(MAX_BATTERY, robot.getBattery());
    }

    @Test
    void recharge_WhenBlocked_BecomesNormal() {
        robot.work(MAX_BATTERY);
        robot.recharge(1);
        assertEquals(Robot.State.NORMAL, robot.getState());
    }

    @Test
    void recharge_WhenOverheated_StaysOverheated() {
        robot.work(31);
        robot.recharge(10);
        assertEquals(Robot.State.OVERHEATED, robot.getState());
    }

    @Test
    void recharge_InvalidAmount_ThrowsException() {
        assertThrows(IllegalArgumentException.class, () -> robot.recharge(0));
    }
}

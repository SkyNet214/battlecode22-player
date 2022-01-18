package PythonIsUnbreakable;
import battlecode.common.*;

public class Laboratory extends Robot {
    public Laboratory(RobotController rc) {
        super(rc);
    }

    public void takeTurn() throws GameActionException {
        super.takeTurn();

        rc.setIndicatorString("" + rc.getTransmutationRate());
        if (rc.canTransmute()) {
            rc.transmute();
        }
    }
}

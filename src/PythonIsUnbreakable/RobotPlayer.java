package PythonIsUnbreakable;
import battlecode.common.*;

public strictfp class RobotPlayer {

    /**
     * run() is the method that is called when a robot is instantiated in the Battlecode world.
     * It is like the main function for your robot. If this method returns, the robot dies!
     *
     * @param rc  The RobotController object. You use it to perform actions from this robot, and to get
     *            information on its current status. Essentially your portal to interacting with the world.
     **/
    @SuppressWarnings("unused")
    public static void run(RobotController rc) throws GameActionException {
        Robot me = null;

        switch (rc.getType()) {
            case ARCHON:        me = new Archon(rc);        break;
            case MINER:         me = new Miner(rc);    break;
            case SOLDIER:       me = new Soldier(rc);     break;
            case LABORATORY:    me = new Laboratory(rc);     break;
            case WATCHTOWER:    me = new Watchtower(rc);    break;
            case BUILDER:       me = new Builder(rc);       break;
            case SAGE:          me = new Sage(rc);          break;
        }

        while (true) {
            try {
                if (rc.getRoundNum() > 1000) { // TODO: ENTFERNEN VOR ABGABE!!!
                    rc.resign();
                }
                me.takeTurn();
                Clock.yield();
            } catch (GameActionException e) {
                // Oh no! It looks like we did something illegal in the Battlecode world. You should
                // handle GameActionExceptions judiciously, in case unexpected events occur in the game
                // world. Remember, uncaught exceptions cause your robot to explode!
                System.out.println(rc.getType() + " Exception");
                e.printStackTrace();

            } catch (Exception e) {
                // Oh no! It looks like our code tried to do something bad. This isn't a
                // GameActionException, so it's more likely to be a bug in our code.
                System.out.println(rc.getType() + " Exception");
                e.printStackTrace();

            } finally {
                // Signify we've done everything we want to do, thereby ending our turn.
                // This will make our code wait until the next turn, and then perform this loop again.
                Clock.yield();
            }
        }
    }
}
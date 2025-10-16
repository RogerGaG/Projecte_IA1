package GasolineraProbIA;

import aima.search.framework.GoalTest;


public class GasolineraProbIAGoalTest implements GoalTest {

  public boolean isGoalState(Object state) {
    System.out.println("HA PASSAT PER GOALTEST-");
        return((GasolineraProbIABoard) state).is_goal();
  }
}

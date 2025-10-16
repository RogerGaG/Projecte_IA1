package GasolineraProbIA;
import aima.search.framework.HeuristicFunction;

public class GasolineraProbIAHeuristicFunction implements HeuristicFunction  {

  
  public double getHeuristicValue(Object state) {
   GasolineraProbIABoard board=(GasolineraProbIABoard)state;
   return (board.heuristic());
  }
  
}

//per compilar:
//javac -cp ".;AIMA.jar;Gasolina.jar;.\GasolineraProbIA" .\GasolineraProbIA\*.java .\Main.java
//java -cp ".;AIMA.jar;Gasolina.jar;.\GasolineraProbIA;." Main

// per veure exemple anar a a https://github.com/oriolmirolf/FIB-IA/tree/main/Practica1
import IA.Gasolina.CentrosDistribucion;
import IA.Gasolina.Gasolineras;
import IA.Gasolina.Distribucion;
import IA.Gasolina.Gasolinera;
import GasolineraProbIA.GasolineraProbIABoard;
import GasolineraProbIA.GasolineraProbIAGoalTest;
import GasolineraProbIA.GasolineraProbIAHeuristicFunction;
import GasolineraProbIA.GasolineraProbIASuccesorFunction;

import aima.search.framework.GraphSearch;
import aima.search.framework.Problem;
import aima.search.framework.Search;
import aima.search.framework.SearchAgent;
import aima.search.informed.AStarSearch;
import aima.search.informed.HillClimbingSearch;
import aima.search.informed.SimulatedAnnealingSearch;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Properties;

public class Main {

    public static void main(String[] args) throws Exception {

        // Algoritmos
        printHillClimbing();
        // printSimulatedAnnealing();

    }

    private static void printHillClimbing() throws Exception {

        long startTime = System.currentTimeMillis();

        //Configuracio inicial 
        int gasolineres = 100;
        int centresdistrib = 8;
        int seed = 1234;
        int ncamionsxentre = 4;


        int DIST_MAX = 640;


        GasolineraProbIABoard board = new GasolineraProbIABoard(gasolineres, centresdistrib, ncamionsxentre, seed);

        board.genSolIniOrdenada();
                Problem p = new Problem(board,
                new GasolineraProbIASuccesorFunction(),
                new GasolineraProbIAGoalTest(),
                new GasolineraProbIAHeuristicFunction());
        
        
        System.out.println("Heuristica inicial = " + (-board.heuristic()));
        

        Search alg = new HillClimbingSearch();

        SearchAgent agent = new SearchAgent(p, alg);


        //veure la solució 
        GasolineraProbIABoard finalState = (GasolineraProbIABoard) alg.getGoalState(); 
        System.out.println("\n=== ESTADO FINAL ==="); 
        finalState.printSolutionInfoVerboseWithGasLinear();
        System.out.println("Heuristica final = " + (-finalState.heuristic()));


        // We print the results of the search
        /*System.out.println();
        printActions(agent.getActions());
        printInstrumentation(agent.getInstrumentation());

        // You can access also to the goal state using the

        System.out.println(alg.getGoalState());*/
        // method getGoalState of class Search

        long estimatedTime = System.currentTimeMillis() - startTime;
        System.out.println("Completado en: " + estimatedTime + " milisegundos");

      //  System.out.println("Numero de asignados: " + ((GasolineraProbIABoard) alg.getGoalState()).getAssig());
    
    }

    private static void printInstrumentation(Properties properties) {
        Iterator keys = properties.keySet().iterator();
        while (keys.hasNext()) {
            String key = (String) keys.next();
            String property = properties.getProperty(key);
            System.out.println(key + " : " + property);
        }

    }

    private static void printActions(List actions) {
        for (int i = 0; i < actions.size(); i++) {
            String action = (String) actions.get(i);
            System.out.println(action);
        }
    }

}

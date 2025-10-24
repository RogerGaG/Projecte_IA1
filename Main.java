
//per compilar:
//javac -cp ".;AIMA.jar;Gasolina.jar;.\GasolineraProbIA" .\GasolineraProbIA\*.java .\Main.java
//java -cp ".;AIMA.jar;Gasolina.jar;.\GasolineraProbIA;." Main
import IA.Gasolina.*;
import GasolineraProbIA.*;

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

        //Configuracio inicial 
        int gasolineres = 100;
        int centresdistrib = 10;
        int seed = 1234;
        int ncamionsxentre = 1;
        int heuristictype = 3; //1 es ignorar els dies, 2 es nomes tenir en compte els seguents dies, 3 es la combinacio 

        int DIST_MAX = 640;

        //true  => farem servir SA com a algorisme
        //false => farem servir HC com a algorisme
        boolean useSimAnne = false;

        //variables per el SA
        int nIter = 8000; //nombre de iteracions totals
        int iterBjT = 640; //nombre d'iteracions fins baixar la temperatura
        int temperaturaIn = 32; //temperatura inicial per SA 
        double lbd = 0.1; //lambda, velocitat d'enfriament (quan més a prop de 1, més lent)

        int iterations = 1; // <- Selecciona cuantes iteracions del problema vols fer

        for (int i = 0; i < iterations; i++) {
            long startTime = System.currentTimeMillis();
            GasolineraProbIABoard board = new GasolineraProbIABoard(gasolineres, centresdistrib, ncamionsxentre, seed);
            board.setheuristictype(heuristictype);

            board.genSolIniOrdenada();
            //board.genSolIniPerIndex(); //Descomentem si volem probar l'altre cas d'estat inicial i comentem l'altre 

            double iniheuristica = board.heuristic();

            Problem p;
            Search alg;
            if (useSimAnne) {
                p = new Problem(board,
                        new GasolineraProbIASuccesorFunctionSA(),
                        new GasolineraProbIAGoalTest(),
                        new GasolineraProbIAHeuristicFunction());
                alg = new SimulatedAnnealingSearch(nIter, iterBjT, temperaturaIn, lbd);
            } else {
                p = new Problem(board,
                        new GasolineraProbIASuccesorFunctionHC(),
                        new GasolineraProbIAGoalTest(),
                        new GasolineraProbIAHeuristicFunction());
                alg = new HillClimbingSearch();
            }

            SearchAgent agent = new SearchAgent(p, alg);

            //veure la solució 
            GasolineraProbIABoard finalState = (GasolineraProbIABoard) alg.getGoalState();
            //System.out.println("\n=== ESTADO FINAL ===");

            double finheuristica = finalState.heuristic();

            //finalState.printInstanceInfo();
            //finalState.printSolutionInfoVerboseWithGasLinear();

            //veure canvis fets per l'heuristica
            //printActions(agent.getActions());
            //printInstrumentation(agent.getInstrumentation());
            
            //calcula el temps que ha trigat el programa
            long estimatedTime = System.currentTimeMillis() - startTime;

            //Comenta les lineas seguients si no vols veure els resultats
            // /*
            if (useSimAnne) System.out.println("Algorisme utilitzat: Simulated Annealing");
            else System.out.println("Algorisme utilitzat: Hill Climbing");
            System.out.println("Completado en: " + estimatedTime + " milisegundos");
            System.out.println("Heuristica inicial = " + (-iniheuristica));
            System.out.println("Heuristica final = " + (-finheuristica));
            System.out.println("Benefici de l'heuristica = " + (-finheuristica + iniheuristica));
            // */
        }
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

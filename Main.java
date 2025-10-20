//per compilar:
//javac -cp ".;AIMA.jar;Gasolina.jar;.\GasolineraProbIA" .\GasolineraProbIA\*.java .\Main.java
//java -cp ".;AIMA.jar;Gasolina.jar;.\GasolineraProbIA;." Main

// per veure exemple anar a a https://github.com/oriolmirolf/FIB-IA/tree/main/Practica1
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

        int DIST_MAX = 640;

        int iterations = 10;
        double[][] heuristicainicialv = new double[10][10];
        double[][] heuristicafinalv = new double[10][10];
        long[][] timev = new long[10][10];
        int[] seedsv = {1234, 1, 2, 3, 4, 5, 6, 7, 8, 9};

        //true  => farem servir SA com a algorisme
        //false => farem servir HC com a algorisme
        boolean useSimAnne = false; 

        for (int i = 0; i < iterations; i++) {
            centresdistrib = 10;
            seed = seedsv[i];
            for(int j = 0; j < iterations; j++)
            {

        long startTime = System.currentTimeMillis();
            GasolineraProbIABoard board = new GasolineraProbIABoard(gasolineres, centresdistrib, ncamionsxentre, seed);

            board.genSolIniOrdenada();
            //board.genSolIniPerIndex();

            double iniheuristica = board.heuristic();
            System.out.println("Heuristica inicial = " + (-iniheuristica));
            
            Problem p;
            Search alg;
            if (useSimAnne) {
                p = new Problem(board,
                new GasolineraProbIASuccesorFunctionSA(),
                new GasolineraProbIAGoalTest(),
                new GasolineraProbIAHeuristicFunction());
                alg = new HillClimbingSearch();
            }
            else {
                p = new Problem(board,
                new GasolineraProbIASuccesorFunctionHC(),
                new GasolineraProbIAGoalTest(),
                new GasolineraProbIAHeuristicFunction()); 
                //                                 iter , bjT  Tin lbd
                alg = new SimulatedAnnealingSearch(10000, 100, 50, 1);
            }

            
            SearchAgent agent = new SearchAgent(p, alg);

            //veure la solució 
            GasolineraProbIABoard finalState = (GasolineraProbIABoard) alg.getGoalState();
            //System.out.println("\n=== ESTADO FINAL ===");
            //finalState.printSolutionInfoVerboseWithGasLinear();
            double finheuristica = finalState.heuristic();
            System.out.println("Heuristica final = " + (-finheuristica));

            //veure canvis fets per l'heuristica
            /*
            printActions(agent.getActions());
            printInstrumentation(agent.getInstrumentation());
             
            //calcula el temps que ha trigat el programa
            */
            long estimatedTime = System.currentTimeMillis() - startTime;
            
            /*System.out.println("Completado en: " + estimatedTime + " milisegundos");
            System.out.println("Heuristica inicial = " + (-iniheuristica));
            System.out.println("Heuristica final = " + (-finheuristica));
            System.out.println("Benefici de l'heuristica = " + (-finheuristica + iniheuristica));*/

            //heuristicainicialv[i][j] = -iniheuristica;
            heuristicafinalv[i][j] = -finheuristica;
            timev[i][j] = estimatedTime;
            centresdistrib+= 10;
            }
        }
            
        
        for (int i = 0; i < iterations; i++) {
            System.out.println("Temps amb centresdistrib = "+ (10 +(i* 10)));
            for(int j = 0; j < iterations; j++)
            {

            //System.out.println("Heuristica inicial = " + heuristicainicialv[i]);
            //System.out.println("Heuristica final = " + heuristicafinalv[i][j]);
            //System.out.println("Temps = " + timev[i]);*/
            System.out.println(timev[i][j]);
            }
            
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

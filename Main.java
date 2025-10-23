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

        //true  => farem servir SA com a algorisme
        //false => farem servir HC com a algorisme
        boolean useSimAnne = true; 

        //variables per el SA
        int nIter = 7000; //nombre de iteracions totals
        int iterBjT = 80; //nombre d'iteracions fins baixar la temperatura
        int temperaturaIn = 32; //temperatura inicial per SA 
        double lbd = 0.5; //lambda, velocitat d'enfriament (quan més a prop de 1, més lent)
        
        double[] valors = new double[10];
        //double[] valors_lbd = {1.0, 0.99, 0.95, 0.8, 0.5, 0.35, 0.2, 0.1, 0.01, 0.001}; 
        for (int i = 0; i < 10; i++) valors[i] = 0; 

        
        for (int i = 0; i < 10; i++) {
            //System.out.println("10 execucions amb Valor nIter: " + (nIter));
            //System.out.println("10 execucions amb Valor iterBjT: " + (iterBjT));
            //System.out.println("10 execucions amb Valor temperaturaIn: " + (temperaturaIn));
            //System.out.println("10 execucions amb Valor lbd: " + (lbd));
            GasolineraProbIABoard board_global = new GasolineraProbIABoard(gasolineres, centresdistrib, ncamionsxentre, seed);

            for (int j = 0; j < 10; j++) {
                long startTime = System.currentTimeMillis();
                GasolineraProbIABoard board = new GasolineraProbIABoard(board_global);
                //board.genSolIniOrdenada();
                board.genSolIniPerIndex(); //solucio inicial menys eficient //AGAFA AQUESTA PER FER-HO MES VISUAL PERO EL CORRECTE ES L'ALTRE

                //Print heruristic inicial
                double iniheuristica = board.heuristic();
                // System.out.println("Heuristica inicial = " + (-iniheuristica));
                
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
                    alg = new SimulatedAnnealingSearch(nIter, iterBjT, temperaturaIn, lbd);
                }

                SearchAgent agent = new SearchAgent(p, alg);

                //veure la solució 
                GasolineraProbIABoard finalState = (GasolineraProbIABoard) alg.getGoalState();

                //System.out.println("\n=== ESTADO FINAL ===");
                //finalState.printSolutionInfoVerboseWithGasLinear();
                double finheuristica = finalState.heuristic();
                // System.out.println("Heuristica final = " + (-finheuristica));

                //System.out.println("nIter = " + (nIter) +  ": Heuristica final = " + (-finheuristica));
                //System.out.println("iterBjT = " + (iterBjT) +  ": Heuristica final = " + (-finheuristica));
                //System.out.println("temperaturaIn = " + (temperaturaIn) +  ": Heuristica final = " + (-finheuristica));
                //System.out.println("lbd = " + (lbd) +  ": Heuristica final = " + (-finheuristica));

                //veure canvis fets per l'heuristica
                /*
                printActions(agent.getActions());
                printInstrumentation(agent.getInstrumentation());
                
                //calcula el temps que ha trigat el programa
                */
                long estimatedTime = System.currentTimeMillis() - startTime;
                valors[i] += estimatedTime; 
                System.out.println("SA centres_distrib: " + (centresdistrib)); 
                System.out.println("Temps = " + (estimatedTime));
                //finalState.printSolutionInfoVerboseWithGasLinear();
                //valors[i] += (-finheuristica);
                
            }
            centresdistrib += 10; 
            valors[i] /= 10;
            //nIter += 1000;
            //iterBjT *= 2;
            //temperaturaIn *= 2;
            //if (i < 8) lbd = valors_lbd[i+1];   
            
        }
        for (int i = 0; i < 10; i++) {
            //System.out.println("Valor promig amb nIter" + (i) + " " + valors[i]);
            //System.out.println("Valor promig amb iterBjT" + (i) + " " + valors[i]);
            //System.out.println("Valor promig amb temperaturaIn" + (i) + " " + valors[i]);
            //System.out.println("Valor promig amb lbd" + (valors_lbd[i]) + " " + valors[i]);
            System.out.println("Valor promig temps amb centresdistrib" + (i) + " " + valors[i]);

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

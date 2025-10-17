package GasolineraProbIA;

import java.util.*;

import IA.Gasolina.CentrosDistribucion;
import IA.Gasolina.Gasolineras;
import IA.Gasolina.Distribucion;
import IA.Gasolina.Gasolinera;

class DistXCentre implements Comparable<DistXCentre> {

    int dist;
    int centre;

    DistXCentre(int dist, int centre) {
        this.dist = dist;
        this.centre = centre;
    }

    @Override
    public int compareTo(DistXCentre other) {
        return Integer.compare(this.dist, other.dist);
    }
}

public class GasolineraProbIABoard {

    //Atributs: 
    public static int DIST_MAX = 640;
    public static int NUM_VIATGES = 5;
    public static int TAMANY_M = 100;

    static Gasolineras gasolineras; // m
    static CentrosDistribucion centrosdistrib; // n
    public int ncamionsxcentre;

    public double earnings;

    public List<CamionsDistribucio> solution;
    public List<List<Integer>> peticionsGasolineres;

    //Creadora
    public GasolineraProbIABoard(GasolineraProbIABoard x) {
        gasolineras = x.gasolineras;
        centrosdistrib = x.centrosdistrib;
        ncamionsxcentre = x.getNumCamionsXCentre();
        earnings = x.getEarnings();
        solution = new ArrayList<>();
        for (CamionsDistribucio c : x.solution) {
            solution.add(c.copy());
        }
        // copia superficial de peticions: l'estructura base es compartida en el dataset
        if (x.peticionsGasolineres != null) {
            peticionsGasolineres = new ArrayList<>(x.peticionsGasolineres.size());
            for (List<Integer> li : x.peticionsGasolineres) {
                peticionsGasolineres.add(new ArrayList<>(li));
            }
        }
        // buildPeticionsFromLib();
    }

    /* Explicació parametres;
        gasolineres:    numero de gasolineres
        centresdistrib: numero de centres de distribució
        ncamions:       numero de camions
        seed:           Semilla del generador aleatori
     */
    public GasolineraProbIABoard(int gasolineres, int centresdistrib, int ncamionsxentre, int seed) throws Exception {
        gasolineras = new Gasolineras(gasolineres, seed);
        centrosdistrib = new CentrosDistribucion(centresdistrib, ncamionsxentre, seed);
        this.ncamionsxcentre = ncamionsxentre;
        this.earnings = 0;
        this.solution = new ArrayList<>(centrosdistrib.size());

        for (int i = 0; i < centrosdistrib.size(); i++) {
            int inix = centrosdistrib.get(i).getCoordX();
            int iniy = centrosdistrib.get(i).getCoordY();
            solution.add(new CamionsDistribucio(inix, iniy));
        }
        buildPeticionsFromLib();
        printInstanceInfo();
    }

    //solució dolenta però serveix per generar un estat inicial rapid 
    public void genSolIniPerIndex() {

        if (peticionsGasolineres == null) {
            buildPeticionsFromLib();
        }

        final int S = 2 * NUM_VIATGES;

        int truck = 0;     // camió actual (round-robin)
        int placed = 0;    // comptador informatiu
        int skipped = 0;   // peticions que no s'han pogut col·locar per DIST_MAX o falta d'espai

        // Per cada gasolinera (ordre per índex)
        for (int gi = 0; gi < gasolineras.size(); gi++) {
            Gasolinera g = gasolineras.get(gi);
            int gx = g.getCoordX(), gy = g.getCoordY();
            int numPet = g.getPeticiones().size();

            // Per cada petició d'aquesta gasolinera, col·loca una visita (gx,gy)
            for (int p = 0; p < numPet; p++) {
                boolean colocada = false;
                int intents = 0;

                // prova a tots els camions
                while (!colocada && intents < solution.size()) {
                    CamionsDistribucio c = solution.get(truck);

                    // busca primer slot buit que respecti "no B sense A"
                    int slot = -1;
                    for (int s = 0; s < S; s++) {
                        if (c.destinsx[s] != -1) {
                            continue;
                        }
                        if ((s % 2) == 1 && c.destinsx[s - 1] == -1) {
                            continue; // no B sense A

                                                }slot = s;
                        break;
                    }

                    if (slot != -1) {
                        // Prova de col·locar-hi la visita
                        c.destinsx[slot] = gx;
                        c.destinsy[slot] = gy;
                        recomputeTruck(c);

                        if (c.dist_rec <= DIST_MAX) {
                            colocada = true;
                            placed++;
                        } else {
                            // Reverteix i prova el següent camió
                            c.destinsx[slot] = -1;
                            c.destinsy[slot] = -1;
                            recomputeTruck(c);
                        }
                    }

                    truck = (truck + 1) % solution.size();
                    intents++;
                }

                if (!colocada) {
                    skipped++;  // no s'ha pogut col·locar enlloc

                            }}
        }

        calcEarnings();
        printSolutionInfoVerboseWithGasLinear();

    }

    public void genSolIniOrdenada() {
        if (peticionsGasolineres == null) {
            buildPeticionsFromLib();
        }

        final int m = gasolineras.size();
        final int n = centrosdistrib.size();

        // Precalc: per a cada gasolinera i, centres ordenats per distància
        List<List<DistXCentre>> dists = new ArrayList<>(m);
        for (int i = 0; i < m; i++) {
            Gasolinera g = gasolineras.get(i);
            int gx = g.getCoordX(), gy = g.getCoordY();
            List<DistXCentre> fila = new ArrayList<>(n);
            for (int j = 0; j < n; j++) {
                int cx = centrosdistrib.get(j).getCoordX();
                int cy = centrosdistrib.get(j).getCoordY();
                fila.add(new DistXCentre(distanciaxy(gx, gy, cx, cy), j));
            }
            Collections.sort(fila);
            dists.add(fila);
        }
        // Intentar col·locar TOTES les peticions (cada element = un dipòsit pendent)
        for (int i = 0; i < m; i++) {
            Gasolinera g = gasolineras.get(i);
            int gx = g.getCoordX(), gy = g.getCoordY();
            List<Integer> petis = (i < peticionsGasolineres.size()) ? peticionsGasolineres.get(i) : Collections.emptyList();

            for (int p = 0; p < petis.size(); p++) {
                boolean placed = false;
                for (int l = 0; l < n && !placed; l++) {
                    int centre = dists.get(i).get(l).centre;
                    CamionsDistribucio c = solution.get(centre);
                    for (int slot = 0; slot < 2 * NUM_VIATGES && !placed; slot++) {
                        if (c.destinsx[slot] == -1) {
                            // fem servir el teu operador; ell mateix aplica els comptes i el límit DIST_MAX
                            if (insert(centre, slot, gx, gy)) {
                                // si vols “consumir” la petició perquè ha estat atesa avui:
                                // petis.remove(p); p--;
                                placed = true;
                            }
                        }
                    }
                }
            }
        }
        calcEarnings();
        printSolutionInfoVerboseWithGasLinear();
    }

    public static int distanciaxy(int x1, int y1, int x2, int y2) {
        return Math.abs(x1 - x2) + Math.abs(y1 - y2);
    }

    public boolean swap(int indcamio1, int indcamio2, int inddesti1, int inddesti2) {
        // Valida índexs
        if (indcamio1 < 0 || indcamio1 >= solution.size()
                || indcamio2 < 0 || indcamio2 >= solution.size()) {
            return false;
        }

        int S = 2 * NUM_VIATGES;
        if (inddesti1 < 0 || inddesti1 >= S || inddesti2 < 0 || inddesti2 >= S) {
            return false;
        }

        CamionsDistribucio c1 = solution.get(indcamio1);
        CamionsDistribucio c2 = solution.get(indcamio2);

        int x1 = c1.destinsx[inddesti1], y1 = c1.destinsy[inddesti1];
        int x2 = c2.destinsx[inddesti2], y2 = c2.destinsy[inddesti2];

        c1.destinsx[inddesti1] = x2;
        c1.destinsy[inddesti1] = y2;
        c2.destinsx[inddesti2] = x1;
        c2.destinsy[inddesti2] = y1;

        // Invalida que un camio faci un viatge al segon desti sense tenir primer desti
        if (violatesPairInvariant(c1) || violatesPairInvariant(c2)) {
            // revertir
            c1.destinsx[inddesti1] = x1;
            c1.destinsy[inddesti1] = y1;
            c2.destinsx[inddesti2] = x2;
            c2.destinsy[inddesti2] = y2;
            return false;
        }

        // Recalcula distàncies
        recomputeTruck(c1);
        recomputeTruck(c2);

        // Respecta límit de distància
        if (c1.dist_rec > DIST_MAX || c2.dist_rec > DIST_MAX) {
            // revertir
            c1.destinsx[inddesti1] = x1;
            c1.destinsy[inddesti1] = y1;
            c2.destinsx[inddesti2] = x2;
            c2.destinsy[inddesti2] = y2;
            recomputeTruck(c1);
            recomputeTruck(c2);
            return false;
        }
        return true;
    }

    public boolean insert(int indcamio, int indpos, int destix, int destiy) {
        // Valida índexs i coordenades
        if (indcamio < 0 || indcamio >= solution.size()) {
            return false;
        }
        int S = 2 * NUM_VIATGES;
        if (indpos < 0 || indpos >= S) {
            return false;
        }
        if (destix < 0 || destiy < 0 || destix >= TAMANY_M || destiy >= TAMANY_M) {
            return false;
        }

        CamionsDistribucio c = solution.get(indcamio);

        // Slot ha d’estar buit
        if (c.destinsx[indpos] != -1) {
            return false;
        }

        // Si és una B (índex imparell), exigeix que A existisca
        if ((indpos % 2) == 1) {
            int a = indpos - 1;
            if (c.destinsx[a] == -1) {
                return false; // no posem B sense A

            }
        }

        // Insereix
        c.destinsx[indpos] = destix;
        c.destinsy[indpos] = destiy;

        // Recalcula i valida límit
        recomputeTruck(c);
        if (c.dist_rec > DIST_MAX) {
            // revertir
            c.destinsx[indpos] = -1;
            c.destinsy[indpos] = -1;
            recomputeTruck(c);
            return false;
        }
        return true;
    }

    public boolean delete(int indcamio, int indpos) {
        if (indcamio < 0 || indcamio >= solution.size()) {
            return false;
        }
        int S = 2 * NUM_VIATGES;
        if (indpos < 0 || indpos >= S) {
            return false;
        }

        CamionsDistribucio c = solution.get(indcamio);

        // Slot ja buit
        if (c.destinsx[indpos] == -1) {
            return false;
        }

        // Si borrem A i B existeix, no ho permetem (per mantenir invarianta)
        if ((indpos % 2) == 0) {
            int b = indpos + 1;
            if (b < S && c.destinsx[b] != -1) {
                return false;
            }
        }

        // Elimina i recalcula
        int oldx = c.destinsx[indpos], oldy = c.destinsy[indpos];
        c.destinsx[indpos] = -1;
        c.destinsy[indpos] = -1;

        recomputeTruck(c);
        // (no cal comprovar DIST_MAX, es una eliminació: la distància baixa o igual)

        return true;
    }

// Recalcula la distància recorreguda d’un camió a partir dels slots actuals (O(10))
    private void recomputeTruck(CamionsDistribucio c) {
        int dist = 0;
        int ingressos = 0;
        for (int v = 0; v < NUM_VIATGES; v++) {
            int a = 2 * v, b = a + 1;
            int ax = c.destinsx[a], ay = c.destinsy[a];
            int bx = c.destinsx[b], by = c.destinsy[b];

            if (ax == -1 && bx == -1) {
                continue; // viatge buit
            }
            if (ax != -1 && bx != -1) {
                // base -> A -> B -> base
                dist += distanciaxy(c.inix, c.iniy, ax, ay);
                dist += distanciaxy(ax, ay, bx, by);
                dist += distanciaxy(bx, by, c.inix, c.iniy);
                ingressos += 2040;
            } else if (ax != -1) {
                // base -> A -> base
                dist += distanciaxy(c.inix, c.iniy, ax, ay);
                dist += distanciaxy(ax, ay, c.inix, c.iniy);
                ingressos += 1020;
            }
        }
        c.dist_rec = dist;
        c.earnings = ingressos - 2 * dist;
    }

// Comprova “no B sense A” a tots els viatges del camió
    private boolean violatesPairInvariant(CamionsDistribucio c) {
        for (int v = 0; v < NUM_VIATGES; v++) {
            int a = 2 * v, b = a + 1;
            if (c.destinsx[a] == -1 && c.destinsx[b] != -1) {
                return true;
            }
        }
        return false;
    }

    private void buildPeticionsFromLib() {
        // Llista de llistes: per a cada gasolinera i, guardem una llista
        // amb tantes entrades com peticions (valor = dies pendents)
        peticionsGasolineres = new ArrayList<>(gasolineras.size());
        for (int i = 0; i < gasolineras.size(); i++) {
            ArrayList<Integer> p = gasolineras.get(i).getPeticiones();
            // fem una còpia per si després “consumim” peticions
            peticionsGasolineres.add(new ArrayList<>(p));
        }
    }

// Cerca lineal: retorna "Gas#7" si (x,y) és la gasolinera 7, "Gas#[3,17]" si n'hi ha més d'una,
// "no-gas" si no hi ha cap gasolinera en aquestes coordenades, i "—" per slots buits (-1).
    private String gasTagLinear(int x, int y) {
        if (x < 0 || y < 0) {
            return "—";
        }
        if (gasolineras == null) {
            return "no-gas";
        }
        ArrayList<Integer> ids = new ArrayList<>();
        for (int i = 0; i < gasolineras.size(); i++) {
            Gasolinera g = gasolineras.get(i);
            if (g.getCoordX() == x && g.getCoordY() == y) {
                ids.add(i);
            }
        }
        if (ids.isEmpty()) {
            return "no-gas";
        }
        return (ids.size() == 1) ? ("Gas#" + ids.get(0)) : ("Gas#" + ids.toString());
    }

// Imprimeix la solució amb etiqueta de gasolinera per a cada parada (sense cap index auxiliar)
    public void printSolutionInfoVerboseWithGasLinear() {
        System.out.println("=========== ASSIGNACIONS (cerca lineal Gas#) ===========");
        if (solution == null) {
            System.out.println("(solution == null)");
            return;
        }

        for (int t = 0; t < solution.size(); t++) {
            CamionsDistribucio c = solution.get(t);
            System.out.println("Camió #" + t
                    + " | start=(" + c.inix + "," + c.iniy + ")"
                    + " | dist=" + c.dist_rec
                    + " | earnings=" + c.earnings);

            for (int v = 0; v < NUM_VIATGES; v++) {
                int a = 2 * v, b = a + 1;
                int ax = c.destinsx[a], ay = c.destinsy[a];
                int bx = c.destinsx[b], by = c.destinsy[b];

                if (ax == -1 && bx == -1) {
                    System.out.println("  Viatge " + v + ": --- (buit)");
                    continue;
                }

                String labA = (ax != -1) ? ("(" + ax + "," + ay + ") [" + gasTagLinear(ax, ay) + "]") : "—";
                String labB = (bx != -1) ? ("(" + bx + "," + by + ") [" + gasTagLinear(bx, by) + "]") : "";

                StringBuilder sb = new StringBuilder();
                sb.append("  Viatge ").append(v).append(": ");
                sb.append("(").append(c.inix).append(",").append(c.iniy).append(") -> ");
                sb.append(labA);
                if (bx != -1) {
                    sb.append(" -> ").append(labB);
                }
                sb.append(" -> (").append(c.inix).append(",").append(c.iniy).append(")");

                System.out.println(sb.toString());
            }
        }
        System.out.println("=========================================================");
    }

    //Retorna el numero de peticions totals
    private int totalPeticions() {
        if (peticionsGasolineres == null) {
            return 0;
        }
        int tot = 0;
        for (List<Integer> li : peticionsGasolineres) {
            tot += li.size();
        }
        return tot;
    }

    //Escriu les dades del programa (util per veure com es la configuracio inicial)
    public void printInstanceInfo() {
        System.out.println("=============== DADES DE LA INSTÀNCIA ===============");
        if (gasolineras == null || centrosdistrib == null) {
            System.out.println("(gasolineras o centrosdistrib és null)");
            return;
        }
        if (peticionsGasolineres == null) {
            buildPeticionsFromLib();
        }

        System.out.println("Gasolineres: " + gasolineras.size()
                + " | Centres: " + centrosdistrib.size()
                + " | Camions/centre: " + ncamionsxcentre
                + " | Peticions totals: " + totalPeticions());

        // Centres
        System.out.println("-- Centres de distribució --");
        for (int c = 0; c < centrosdistrib.size(); c++) {
            int cx = centrosdistrib.get(c).getCoordX();
            int cy = centrosdistrib.get(c).getCoordY();
            int firstTruck = c * ncamionsxcentre;
            int lastTruck = firstTruck + ncamionsxcentre - 1;
            System.out.printf("Centre #%d: (%d,%d) | camions idx [%d..%d]%n",
                    c, cx, cy, firstTruck, lastTruck);
        }

        // Gasolineres + peticions
        System.out.println("-- Gasolineres --");
        for (int i = 0; i < gasolineras.size(); i++) {
            IA.Gasolina.Gasolinera g = gasolineras.get(i);
            ArrayList<Integer> p = g.getPeticiones(); // dies: 0..3
            System.out.printf("Gas #%d: (%d,%d) | #peticions=%d | dies=%s%n",
                    i, g.getCoordX(), g.getCoordY(), p.size(), p.toString());
        }
        System.out.println("=====================================================");
    }

    public void calcEarnings() {
        double ingressos = 0.0;
        double cost = 0.0;
        for (CamionsDistribucio c : solution) {
            // cost per km:
            cost += 2.0 * c.dist_rec;
            // ingressos per cada slot servit
            for (int s = 0; s < c.destinsx.length; s++) {
                if (c.destinsx[s] != -1) {
                    int dies = 0; // falta posar
                    double pct = (dies == 0) ? 1.02 : (1.0 - 0.02 * dies);
                    ingressos += 1000.0 * pct;
                }
            }
        }
        earnings = ingressos - cost;
    }

    public boolean is_goal() { // falta completar
        return (false);
    }

    public double heuristic() {
        int e = 0;
        for (CamionsDistribucio c : solution) {
            e += c.earnings;
        }
        return -e;
    }

    public double getEarnings() {
        return earnings;
    }

    public int getNumCamionsXCentre() {
        return ncamionsxcentre;
    }

    public void printSolutionInfo() {
        for (int i = 0; i < solution.size(); i++) {
            CamionsDistribucio c = solution.get(i);
            System.out.println("Camio " + i + ":  dist=" + c.dist_rec);
        }
    }

}

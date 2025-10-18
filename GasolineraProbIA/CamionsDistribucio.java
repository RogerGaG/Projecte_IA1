package GasolineraProbIA;

import java.util.Arrays;

public class CamionsDistribucio {

    // La forma de destinsx será:
    // 2 -1 291321 233 189 213 -1 -1 -1 -1
    // Tindrem 3 casos (suposo i parella)
    // v[i] > -1 && v[i+1] == -1
    // el camió farà un viatge d'anada a v[i] y després tornara a casa
    //
    // v[i] > -1 && v[i+1] > -1
    // el camió farà un viatge d'anada a v[i], despres anirà a v[i+1], després
    // torna a casa
    //
    // v[i] == -1
    // el camió esta a casa a l'inici, no es mou, i per tant els altres viatges
    // es a dir, posicions posteriors a i, tots han de ser -1.
    
    public Integer[] destinsx;
    public Integer[] destinsy;
    public Integer[] dies;
    public int earnings;
    public int dist_rec;
    public int inix;
    public int iniy;

    public CamionsDistribucio(int inix, int iniy) {
        this.earnings = 0;
        this.dist_rec = 0;
        this.inix = inix;
        this.iniy = iniy;

        this.destinsx = new Integer[2 * GasolineraProbIABoard.NUM_VIATGES];
        Arrays.fill(this.destinsx, -1);
        this.destinsy = new Integer[2 * GasolineraProbIABoard.NUM_VIATGES];
        Arrays.fill(this.destinsy, -1);
        this.dies = new Integer[2 * GasolineraProbIABoard.NUM_VIATGES];
        Arrays.fill(this.dies, -1);

         
    }

        public CamionsDistribucio copy() {
        CamionsDistribucio c = new CamionsDistribucio(this.inix, this.iniy);
        c.earnings = this.earnings;
        c.dist_rec = this.dist_rec;
        c.destinsx = Arrays.copyOf(this.destinsx, GasolineraProbIABoard.NUM_VIATGES * 2);
        c.destinsy = Arrays.copyOf(this.destinsy, GasolineraProbIABoard.NUM_VIATGES * 2);
        c.dies = Arrays.copyOf(this.dies, GasolineraProbIABoard.NUM_VIATGES * 2);
        return c;
    }
}
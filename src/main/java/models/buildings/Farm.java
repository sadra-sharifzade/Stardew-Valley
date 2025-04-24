package models.buildings;

import java.util.ArrayList;

public class Farm extends Building{
    private static final Farm instance1(0,0,50,50,new Home());
    private static final Farm instance2;
    private static final Farm instance3;
    private static final Farm instance4;

    private final Home home;
    private final Greenhouse greenhouse;
    private final ArrayList<Quarry> quarries;
    private final ArrayList<Lake> lakes;

    private Farm(int x, int y, int width, int height, Home home, Greenhouse greenhouse, ArrayList<Quarry> quarries,
                ArrayList<Lake> lakes) {
        super(x, y, width, height);
        this.home = home;
        this.greenhouse = greenhouse;
        this.quarries = quarries;
        this.lakes = lakes;
    }

    public static Farm getInstance1() {return instance1;}

    public static Farm getInstance2() {return instance2;}

    public static Farm getInstance3() {return instance3;}

    public static Farm getInstance4() {return instance4;}

    public Home getHome() {return home;}

    public void setHome(Home home) {this.home = home;}

    public Greenhouse getGreenhouse() {return greenhouse;}


    public ArrayList<Quarry> getQuarries() {return quarries;}

    public void setQuarries(ArrayList<Quarry> quarries) {this.quarries = quarries;}

    public ArrayList<Lake> getLakes() {return lakes;}

    public void setLakes(ArrayList<Lake> lakes) {this.lakes = lakes;}
}

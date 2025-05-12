package models.buildings;

public class JojoMart extends Shop {
    private static JojoMart jojoMart;
    private JojoMart() {
        super(64,35,10,31,"jojo mart");
    }
    public static JojoMart getInstance() {
        if (jojoMart == null) {
            jojoMart = new JojoMart();
        }
        return jojoMart;
    }
}

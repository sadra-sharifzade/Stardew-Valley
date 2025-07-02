package main;

import models.ObjectsRegistry;
import views.AppView;

public class Game {
    public static void main(String[] args) {
        ObjectsRegistry.loadObjects();
        AppView.run();
    }

}

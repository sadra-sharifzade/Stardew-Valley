package com.stardewValley.main;

import com.stardewValley.models.ObjectsRegistry;
import com.stardewValley.views.AppView;

public class Game {
    public static void main(String[] args) {
        ObjectsRegistry.loadObjects();
        AppView.run();
    }
}

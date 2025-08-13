package com.stardewValley.client.controllers;

import com.stardewValley.models.DateAndTime;

public class ClockController {
    private final DateAndTime dateAndTime;

    public ClockController(DateAndTime dateAndTime) {
        this.dateAndTime = dateAndTime;
    }

    private float elapsedTime = 0f;
    private int gameMinutes = 0;

    public void update(float delta) {
        elapsedTime += delta;
        while (elapsedTime >= 1f) {
            gameMinutes = (gameMinutes + 1) % (24 * 60);
            elapsedTime -= 1f;
            dateAndTime.addMinute();
        }
    }
}

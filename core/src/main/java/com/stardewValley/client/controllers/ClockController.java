package com.stardewValley.client.controllers;

import com.stardewValley.models.DateAndTime;

public class ClockController {
    private final DateAndTime dateAndTime;

    public ClockController(DateAndTime dateAndTime) {
        this.dateAndTime = dateAndTime;
    }

    private float elapsedTime = 0f; // زمان واقعی از آخرین تغییر
    private int gameMinutes = 0; // دقیقه‌های بازی از 00:00

    public void update(float delta) {
        elapsedTime += delta;
        while (elapsedTime >= 1f) {
            gameMinutes = (gameMinutes + 1) % (24 * 60);
            elapsedTime -= 1f;
            dateAndTime.addMinute();
        }
    }
}

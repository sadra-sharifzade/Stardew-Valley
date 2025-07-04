package com.stardewValley.views;

import com.stardewValley.models.Result;

import java.util.Scanner;

public class ExitMenu implements AppMenu {
    @Override
    public Result check(Scanner scanner) {
        return new Result(true, "");
    }
}

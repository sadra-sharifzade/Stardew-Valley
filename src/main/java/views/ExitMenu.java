package views;

import models.Result;

import java.util.Scanner;
import java.util.regex.Matcher;

public class ExitMenu implements AppMenu {
    @Override
    public Result check(Scanner scanner) {
        return new Result(true, "");
    }
}

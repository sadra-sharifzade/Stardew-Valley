package com.stardewValley.models.commands;

public class SimpleObject extends Command {
    public String requestType;
    public Object value;
    public SimpleObject() {}
    public SimpleObject(String requestType, Object value) {
        this.requestType = requestType;
        this.value = value;
    }
}

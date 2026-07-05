package com.stardewValley.models.commands;

import org.apache.fury.Fury;
import org.apache.fury.config.Language;

public class SimpleList {
    public byte[] data;
    public String requestType;
    private static Fury fury = Fury.builder().withLanguage(Language.JAVA)
        .requireClassRegistration(false).withRefTracking(true)
        .build();
    public SimpleList() {}
    public SimpleList(Object obj, String requestType) {
        this.data = fury.serialize(obj);
        this.requestType = requestType;
    }
    public Object deserialize() {
        Object x = fury.deserialize(data);
        fury.resetBuffer();
        return x;
    }
}

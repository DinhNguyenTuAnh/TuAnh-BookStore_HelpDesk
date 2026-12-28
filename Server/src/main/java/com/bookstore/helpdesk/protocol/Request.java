package com.bookstore.helpdesk.protocol;

import com.google.gson.JsonObject;

public class Request {

    private String action;
    private JsonObject data;

    public String getAction() {
        return action;
    }

    public JsonObject getData() {
        return data;
    }
}
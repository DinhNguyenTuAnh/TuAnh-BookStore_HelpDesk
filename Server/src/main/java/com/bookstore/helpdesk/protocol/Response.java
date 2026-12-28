package com.bookstore.helpdesk.protocol;

public class Response {

    private boolean success;
    private String message;
    private Object data;

    public Response(boolean success,
                    String message,
                    Object data) {

        this.success = success;
        this.message = message;
        this.data = data;
    }

    public Response(boolean success, String message) {
        this(success, message, null);
    }
}
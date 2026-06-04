package org.example.trsp5.dto;

public class WsIncomingMessage {

    private String type;
    private String text;

    public WsIncomingMessage() {
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public String getText() {
        return text;
    }

    public void setText(String text) {
        this.text = text;
    }
}

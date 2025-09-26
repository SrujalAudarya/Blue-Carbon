package com.codehunter.bluecarbon;

public class RequestItem {
    private String title;
    private String status;

    public RequestItem() { }

    public RequestItem(String title, String status) {
        this.title = title;
        this.status = status;
    }

    public String getTitle() { return title; }
    public String getStatus() { return status; }
}


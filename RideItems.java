package com.example.bvrouteease;

public class RideItems {

    private int requestId;
    private String pickup;
    private String drop;

    public RideItems(int requestId, String pickup, String drop) {
        this.requestId = requestId;
        this.pickup = pickup;
        this.drop = drop;
    }

    public int getRequestId() {
        return requestId;
    }

    public String getPickup() {
        return pickup;
    }

    public String getDrop() {
        return drop;
    }
}
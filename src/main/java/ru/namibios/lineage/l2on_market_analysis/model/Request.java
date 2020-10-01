package ru.namibios.lineage.l2on_market_analysis.model;

import java.sql.Timestamp;

public class Request {

    public Request() {
    }

    public Request(int entity, int world) {
        this.entity = entity;
        this.world = world;
    }

    public Request(int entity) {
        this.entity = entity;
    }

    private int entity;

    private int world;

    private Timestamp lastSale;

    private Timestamp lastBuy;

    private L2onItem l2onItem;

    public L2onItem getL2onItem() {
        return l2onItem;
    }

    public void setL2onItem(L2onItem l2onItem) {
        this.l2onItem = l2onItem;
    }

    public int getEntity() {
        return entity;
    }

    public void setEntity(int entity) {
        this.entity = entity;
    }

    public int getWorld() {
        return world;
    }

    public void setWorld(int world) {
        this.world = world;
    }

    public Timestamp getLastSale() {
        return lastSale;
    }

    public void setLastSale(Timestamp lastSale) {
        this.lastSale = lastSale;
    }

    public Timestamp getLastBuy() {
        return lastBuy;
    }

    public void setLastBuy(Timestamp lastBuy) {
        this.lastBuy = lastBuy;
    }


    @Override
    public String toString() {
        return "Request{" +
                "entity=" + entity +
                ", world=" + world +
                ", lastSale=" + lastSale +
                ", lastBuy=" + lastBuy +
                ", l2onItem=" + l2onItem +
                '}';
    }
}
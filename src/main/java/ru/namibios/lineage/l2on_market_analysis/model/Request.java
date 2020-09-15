package ru.namibios.lineage.l2on_market_analysis.model;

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

    @Override
    public String toString() {
        return "Request{" +
                "entity=" + entity +
                ", world=" + world +
                '}';
    }

}
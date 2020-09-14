package ru.namibios.lineage.l2on_market_analysis.model;

public class Request {

    private int entity;

    private int world;

    private boolean isStackable;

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

    public boolean isStackable() {
        return isStackable;
    }

    public void setStackable(boolean stackable) {
        isStackable = stackable;
    }

    @Override
    public String toString() {
        return "Request{" +
                "entity=" + entity +
                ", world=" + world +
                ", isStackable=" + isStackable +
                '}';
    }

}
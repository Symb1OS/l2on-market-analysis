package ru.namibios.lineage.l2on_market_analysis.model;

public class Entity {

    private int id;

    private String name;

    private Price buy;

    private Price sale;

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    @Override
    public String toString() {
        return "Entity{" +
                "id=" + id +
                ", name='" + name + '\'' +
                ", buy=" + buy +
                ", sale=" + sale +
                '}';
    }
}
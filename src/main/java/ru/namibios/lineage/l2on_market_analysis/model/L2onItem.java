package ru.namibios.lineage.l2on_market_analysis.model;

public class L2onItem {

    private int id;

    private String name;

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
        return "L2onItem{" +
                "id=" + id +
                ", name='" + name + '\'' +
                '}';
    }
}

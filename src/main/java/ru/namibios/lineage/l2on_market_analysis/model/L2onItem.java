package ru.namibios.lineage.l2on_market_analysis.model;

public class L2onItem {

    private int id;

    private String name;

    private boolean present;

    private boolean stackable;

    private boolean enchantable;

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

    public boolean isPresent() {
        return present;
    }

    public void setPresent(boolean present) {
        this.present = present;
    }

    public boolean isStackable() {
        return stackable;
    }

    public void setStackable(boolean stackable) {
        this.stackable = stackable;
    }

    public boolean isEnchantable() {
        return enchantable;
    }

    public void setEnchantable(boolean enchantable) {
        this.enchantable = enchantable;
    }

    @Override
    public String toString() {
        return "L2onItem{" +
                "id=" + id +
                ", name='" + name + '\'' +
                ", present=" + present +
                ", stackable=" + stackable +
                ", enchantable=" + enchantable +
                '}';
    }
}

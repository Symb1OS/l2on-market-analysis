package ru.namibios.lineage.l2on_market_analysis.model;

public class L2onItem {

    private int id;

    private String name;

    private boolean present;

    private boolean stackable;

    private boolean enchantable;

    private String grade;

    private Long crystal;

    private Long shopPrice;

    public String getGrade() {
        return grade;
    }

    public void setGrade(String grade) {
        this.grade = grade;
    }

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

    public Long getCrystal() {
        return crystal;
    }

    public void setCrystal(Long crystal) {
        this.crystal = crystal;
    }

    public Long getShopPrice() {
        return shopPrice;
    }

    public void setShopPrice(Long shopPrice) {
        this.shopPrice = shopPrice;
    }

    @Override
    public String toString() {
        return "L2onItem{" +
                "id=" + id +
                ", name='" + name + '\'' +
                ", present=" + present +
                ", stackable=" + stackable +
                ", enchantable=" + enchantable +
                ", grade=" + grade +
                ", crystal=" + crystal +
                ", shopPrice=" + shopPrice +
                '}';
    }
}
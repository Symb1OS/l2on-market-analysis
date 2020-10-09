package ru.namibios.lineage.l2on_market_analysis.model;

public class User {

    private String name;
    private String apiKey;

    public User() {
    }

    public User(String username, String apiKey) {
        this.name = username;
        this.apiKey = apiKey;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getApiKey() {
        return apiKey;
    }

    public void setApiKey(String apiKey) {
        this.apiKey = apiKey;
    }

    @Override
    public String toString() {
        return "User{" +
                "name='" + name + '\'' +
                ", apiKey='" + apiKey + '\'' +
                '}';
    }
}

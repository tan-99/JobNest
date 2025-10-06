package com.jobportalapp.JobService.model;

public class Level {

    private String name;
    private String short_name;

    public Level() {}

    public Level(String name, String short_name) {
        this.name = name;
        this.short_name = short_name;
    }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getShort_name() { return short_name; }
    public void setShort_name(String short_name) { this.short_name = short_name; }

    @Override
    public String toString() {
        return "Level{" +
                "name='" + name + '\'' +
                ", short_name='" + short_name + '\'' +
                '}';
    }
}

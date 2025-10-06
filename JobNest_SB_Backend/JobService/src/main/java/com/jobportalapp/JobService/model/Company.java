package com.jobportalapp.JobService.model;


public class Company {

    private long id;
    private String short_name;
    private String name;

    public Company() {}

    public Company(long id, String short_name, String name) {
        this.id = id;
        this.short_name = short_name;
        this.name = name;
    }

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }

    public String getShort_name() { return short_name; }
    public void setShort_name(String short_name) { this.short_name = short_name; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    @Override
    public String toString() {
        return "Company{" +
                "id=" + id +
                ", short_name='" + short_name + '\'' +
                ", name='" + name + '\'' +
                '}';
    }
}

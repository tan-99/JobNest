package com.jobportalapp.JobService.model;

public class Refs {

    private String landing_page;

    public Refs() {}

    public Refs(String landing_page) {
        this.landing_page = landing_page;
    }

    public String getLanding_page() { return landing_page; }
    public void setLanding_page(String landing_page) { this.landing_page = landing_page; }

    @Override
    public String toString() {
        return "Refs{" +
                "landing_page='" + landing_page + '\'' +
                '}';
    }
}

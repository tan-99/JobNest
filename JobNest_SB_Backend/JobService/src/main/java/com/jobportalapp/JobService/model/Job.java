package com.jobportalapp.JobService.model;

import java.util.List;

public class Job {

    private String contents;
    private String name;
    private String type;
    private String publication_date;
    private String short_name;
    private String model_type;
    private long id;
    private List<Location> locations;
    private List<Category> categories;
    private List<Level> levels;
    private List<String> tags;
    private Refs refs;
    private Company company;

    public Job() {}

    public Job(String contents, String name, String type, String publication_date, String short_name,
               String model_type, long id, List<Location> locations, List<Category> categories,
               List<Level> levels, List<String> tags, Refs refs, Company company) {
        this.contents = contents;
        this.name = name;
        this.type = type;
        this.publication_date = publication_date;
        this.short_name = short_name;
        this.model_type = model_type;
        this.id = id;
        this.locations = locations;
        this.categories = categories;
        this.levels = levels;
        this.tags = tags;
        this.refs = refs;
        this.company = company;
    }

    public String getContents() { return contents; }
    public void setContents(String contents) { this.contents = contents; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getType() { return type; }
    public void setType(String type) { this.type = type; }

    public String getPublication_date() { return publication_date; }
    public void setPublication_date(String publication_date) { this.publication_date = publication_date; }

    public String getShort_name() { return short_name; }
    public void setShort_name(String short_name) { this.short_name = short_name; }

    public String getModel_type() { return model_type; }
    public void setModel_type(String model_type) { this.model_type = model_type; }

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }

    public List<Location> getLocations() { return locations; }
    public void setLocations(List<Location> locations) { this.locations = locations; }

    public List<Category> getCategories() { return categories; }
    public void setCategories(List<Category> categories) { this.categories = categories; }

    public List<Level> getLevels() { return levels; }
    public void setLevels(List<Level> levels) { this.levels = levels; }

    public List<String> getTags() { return tags; }
    public void setTags(List<String> tags) { this.tags = tags; }

    public Refs getRefs() { return refs; }
    public void setRefs(Refs refs) { this.refs = refs; }

    public Company getCompany() { return company; }
    public void setCompany(Company company) { this.company = company; }

    @Override
    public String toString() {
        return "Job{" +
                "contents='" + contents + '\'' +
                ", name='" + name + '\'' +
                ", type='" + type + '\'' +
                ", publication_date='" + publication_date + '\'' +
                ", short_name='" + short_name + '\'' +
                ", model_type='" + model_type + '\'' +
                ", id=" + id +
                ", locations=" + locations +
                ", categories=" + categories +
                ", levels=" + levels +
                ", tags=" + tags +
                ", refs=" + refs +
                ", company=" + company +
                '}';
    }
}

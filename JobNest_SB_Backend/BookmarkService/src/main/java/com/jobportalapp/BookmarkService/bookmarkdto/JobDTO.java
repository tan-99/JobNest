package com.jobportalapp.BookmarkService.bookmarkdto;

import com.jobportalapp.BookmarkService.bookmarkdto.*;

import java.time.ZonedDateTime;
import java.util.List;

public class JobDTO {
    private Long id;
    private String name;
    private String short_name;
    private String type;
    private ZonedDateTime publication_date;
    private String contents;
    private CompanyDTO company;
    private List<LocationDTO> locations;
    private List<LevelDTO> levels;
    private List<CategoryDTO> categories;
    private RefsDTO refs;


    public JobDTO() {
        super();
        // TODO Auto-generated constructor stub
    }

    public JobDTO(Long id, String name, String short_name, String type, ZonedDateTime publication_date,
                  String contents, CompanyDTO company,List<CategoryDTO> categories, List<LocationDTO> locations, List<LevelDTO> levels, RefsDTO refs) {
        super();
        this.id = id;
        this.name = name;
        this.short_name = short_name;
        this.type = type;
        this.publication_date = publication_date;
        this.contents = contents;
        this.company = company;
        this.categories = categories;
        this.locations = locations;
        this.levels = levels;
        this.refs = refs;
    }

    public Long getId() {
        return id;
    }
    public void setId(Long id) {
        this.id = id;
    }
    public String getName() {
        return name;
    }
    public void setName(String name) {
        this.name = name;
    }
    public String getShort_name() {
        return short_name;
    }
    public void setShort_name(String short_name) {
        this.short_name = short_name;
    }
    public String getType() {
        return type;
    }
    public void setType(String type) {
        this.type = type;
    }
    public ZonedDateTime getPublication_date() {
        return publication_date;
    }
    public void setPublication_date(ZonedDateTime publication_date) {
        this.publication_date = publication_date;
    }
    public String getContents() {
        return contents;
    }
    public void setContents(String contents) {
        this.contents = contents;
    }
    public CompanyDTO getCompany() {
        return company;
    }
    public void setCompany(CompanyDTO company) {
        this.company = company;
    }
    public List<LocationDTO> getLocations() {
        return locations;
    }
    public void setLocations(List<LocationDTO> locations) {
        this.locations = locations;
    }
    public List<LevelDTO> getLevels() {
        return levels;
    }
    public void setLevels(List<LevelDTO> levels) {
        this.levels = levels;
    }
    public RefsDTO getRefs() {
        return refs;
    }
    public void setRefs(RefsDTO refs) {
        this.refs = refs;
    }
    public List<CategoryDTO> getCategories() {
        return categories;
    }
    public void setCategories(List<CategoryDTO> categories) {
        this.categories = categories;
    }
}

package com.jobportalapp.JobService.model;

import java.util.List;

public class JobResponse {

    private int page;
    private int page_count;
    private int items_per_page;
    private int took;
    private boolean timed_out;
    private int total;
    private List<Job> results;

    public JobResponse() {}

    public JobResponse(int page, int page_count, int items_per_page, int took, boolean timed_out, int total, List<Job> results) {
        this.page = page;
        this.page_count = page_count;
        this.items_per_page = items_per_page;
        this.took = took;
        this.timed_out = timed_out;
        this.total = total;
        this.results = results;
    }

    public int getPage() { return page; }
    public void setPage(int page) { this.page = page; }

    public int getPage_count() { return page_count; }
    public void setPage_count(int page_count) { this.page_count = page_count; }

    public int getItems_per_page() { return items_per_page; }
    public void setItems_per_page(int items_per_page) { this.items_per_page = items_per_page; }

    public int getTook() { return took; }
    public void setTook(int took) { this.took = took; }

    public boolean isTimed_out() { return timed_out; }
    public void setTimed_out(boolean timed_out) { this.timed_out = timed_out; }

    public int getTotal() { return total; }
    public void setTotal(int total) { this.total = total; }

    public List<Job> getResults() { return results; }
    public void setResults(List<Job> results) { this.results = results; }

    @Override
    public String toString() {
        return "JobResponse{" +
                "page=" + page +
                ", page_count=" + page_count +
                ", items_per_page=" + items_per_page +
                ", took=" + took +
                ", timed_out=" + timed_out +
                ", total=" + total +
                ", results=" + results +
                '}';
    }
}

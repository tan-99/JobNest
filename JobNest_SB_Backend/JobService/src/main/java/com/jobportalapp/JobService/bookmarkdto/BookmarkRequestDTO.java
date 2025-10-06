package com.jobportalapp.JobService.bookmarkdto;

public class BookmarkRequestDTO {
	    private Long userId;
	    private JobDTO job;

	    // Getters and setters
	    public Long getUserId() {
	        return userId;
	    }
	    public void setUserId(Long userId) {
	        this.userId = userId;
	    }
	    public JobDTO getJob() {
	        return job;
	    }
	    public void setJob(JobDTO job) {
	        this.job = job;
	    }
}

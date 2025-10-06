package com.jobportalapp.JobService.controller;


import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.jobportalapp.JobService.model.JobResponse;
import com.jobportalapp.JobService.service.JobService;

import java.util.Map;

@RestController
@RequestMapping("/api/v1")
public class JobController {

    private final JobService jobService;

    public JobController(JobService jobService) {
        this.jobService = jobService;
    }

    @GetMapping("/page")
    public ResponseEntity<JobResponse> getJobs(
            @RequestParam(defaultValue = "1") int page
    ) {
        if (page < 1) {
            return ResponseEntity.badRequest().build();
        }
        return ResponseEntity.ok(jobService.getJobListings(page));
    }

//    @GetMapping("/search")
//    public ResponseEntity<JobResponse> searchJobs(
//            @RequestParam(required = false) String company,
//            @RequestParam(required = false) String category,
//            @RequestParam(required = false) String level,
//            @RequestParam(required = false) String location,
//            @RequestParam(defaultValue = "1") int page,
//            @RequestParam(defaultValue = "false") boolean descending
//    ) {
//        return ResponseEntity.ok(jobService.searchJobs(company, category, level, location, page, descending));
//    }

        @GetMapping("/company")
        public ResponseEntity<JobResponse> searchByCompany(
                @RequestParam String company,
                @RequestParam(defaultValue = "1") int page,
                @RequestParam(defaultValue = "false") boolean descending
        ) {
            return ResponseEntity.ok(jobService.searchJobs(company, null, null, null, page, descending));
        }

        @GetMapping("/category")
        public ResponseEntity<JobResponse> searchByCategory(
                @RequestParam String category,
                @RequestParam(defaultValue = "1") int page,
                @RequestParam(defaultValue = "false") boolean descending
        ) {
            return ResponseEntity.ok(jobService.searchJobs(null, category, null, null, page, descending));
        }

        @GetMapping("/level")
        public ResponseEntity<JobResponse> searchByLevel(
                @RequestParam String level,
                @RequestParam(defaultValue = "1") int page,
                @RequestParam(defaultValue = "false") boolean descending
        ) {
            return ResponseEntity.ok(jobService.searchJobs(null, null, level, null, page, descending));
        }

        @GetMapping("/location")
        public ResponseEntity<JobResponse> searchByLocation(
                @RequestParam String location,
                @RequestParam(defaultValue = "1") int page,
                @RequestParam(defaultValue = "false") boolean descending
        ) {
            return ResponseEntity.ok(jobService.searchJobs(null, null, null, location, page, descending));
        }

        @GetMapping("/search")
        public ResponseEntity<JobResponse> searchAll(
                @RequestParam(required = false) String company,
                @RequestParam(required = false) String category,
                @RequestParam(required = false) String level,
                @RequestParam(required = false) String location,
                @RequestParam(defaultValue = "1") int page,
                @RequestParam(defaultValue = "false") boolean descending
        ) {
            return ResponseEntity.ok(jobService.searchJobs(company, category, level, location, page, descending));
        }
        
        
        //Bookmark Service Endpoint
        @PostMapping("/bookmark/{jobId}")
        public ResponseEntity<Map<String, Object>> bookmarkJob(
                @RequestBody Long userId,
                @PathVariable Long jobId) {

            jobService.bookmarkJob(jobId, userId);

            Map<String, Object> response = Map.of(
                    "success", true,
                    "message", "Job bookmarked successfully.",
                    "jobId", jobId,
                    "userId", userId
            );

            return ResponseEntity.ok(response);
        }


        
}



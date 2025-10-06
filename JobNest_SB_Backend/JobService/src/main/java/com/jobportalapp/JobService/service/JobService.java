package com.jobportalapp.JobService.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.jobportalapp.JobService.bookmarkdto.BookmarkRequestDTO;
import com.jobportalapp.JobService.bookmarkdto.JobDTO;
import com.jobportalapp.JobService.model.JobResponse;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;

@Service
public class JobService {

    private final RestTemplate restTemplate;
      
    //For BookmarService 15, 
    private ObjectMapper objectMapper;  
    
    @Autowired
    private KafkaTemplate<String, String> kafkaTemplate;
    

    public JobService(RestTemplate restTemplate, ObjectMapper objectMapper) {
        this.restTemplate = restTemplate;
        this.objectMapper = objectMapper;
    }

    public JobResponse getJobListings(int page) {
        String url = "https://www.themuse.com/api/public/jobs?page=" + page;
        return restTemplate.getForObject(url, JobResponse.class);
    }

    public JobResponse searchJobs(String company, String category, String level, String location, int page, boolean descending) {
    	UriComponentsBuilder builder = UriComponentsBuilder
    			.fromUriString("https://www.themuse.com/api/public/jobs")
                .queryParam("page", page)
                .queryParam("descending", descending);

        if (company != null && !company.isEmpty()) {
            builder.queryParam("company", company);
        }
        if (category != null && !category.isEmpty()) {
            builder.queryParam("category", category);
        }
        if (level != null && !level.isEmpty()) {
            builder.queryParam("level", level);
        }
        if (location != null && !location.isEmpty()) {
            builder.queryParam("location", location);
        }

        String url = builder.toUriString();
        return restTemplate.getForObject(url, JobResponse.class);
    }
    
    
    //BookmarkService 54-68
    public JobDTO fetchByJobId(Long jobId) {
        String url = "https://www.themuse.com/api/public/jobs/" + jobId;

        try {
            System.out.println("Calling URL: " + url);
            ResponseEntity<String> res = restTemplate.getForEntity(url, String.class);
            String responseBody = res.getBody();
            System.out.println("Response: " + responseBody);

            JobDTO jobDto = objectMapper.readValue(responseBody, JobDTO.class);
            return jobDto;
        } catch(Exception e) {
            e.printStackTrace();
            throw new RuntimeException("Failed to fetch or map job data from third-party API");
        }
    }
    
    public void bookmarkJob(Long jobId, Long userId) {
        JobDTO jobDTO = fetchByJobId(jobId);
        BookmarkRequestDTO request = new BookmarkRequestDTO();
        request.setUserId(userId);
        request.setJob(jobDTO);

        try {
            String jobString = objectMapper.writeValueAsString(request);
            kafkaTemplate.send("bookmark-topic", jobString);
        } catch (JsonProcessingException e) {
            throw new RuntimeException("Failed to serialize bookmark request", e);
        }
    }


    
}

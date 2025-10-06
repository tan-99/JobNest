package com.jobportalapp.BookmarkService.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.JsonMappingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.jobportalapp.BookmarkService.bookmarkdto.BookmarkRequestDTO;
import com.jobportalapp.BookmarkService.mapper.BookmarkMapper;
import com.jobportalapp.BookmarkService.model.Bookmark;
import com.jobportalapp.BookmarkService.repository.BookmarkRepository;

import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.Cache;
import org.springframework.cache.CacheManager;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class BookmarkService {
	@Autowired
    private BookmarkRepository bookmarkRepository;

	@Autowired
	private CacheManager cacheManager;
	
	@KafkaListener(topics = "bookmark-topic", groupId = "group_id")
	public void consumeMessage(String message) {
	    try {
	        ObjectMapper objectMapper = new ObjectMapper();
	        objectMapper.registerModule(new JavaTimeModule()); // For ZonedDateTime etc.
	        BookmarkRequestDTO bookmarkDto = objectMapper.readValue(message, BookmarkRequestDTO.class);

	        Bookmark bookmark = BookmarkMapper.toEntity(bookmarkDto);
	        if (bookmark != null) {
				bookmarkRepository.save(bookmark);
				System.out.println("[Kafka] Saved bookmark for userId=" + bookmark.getUserId());

//				evictBookmarkCache(bookmark.getUserId());
			} else {
	            System.out.println("Received null or invalid bookmark DTO");
	        }
	    } catch (Exception e) {
	        System.err.println("Error processing Kafka message: " + e.getMessage());
	        e.printStackTrace();
	    }
	   
	}

//	@Cacheable(value = "bookmarks", key = "#userId")
	public List<Bookmark> getAllBookmarks(Long userId) {
		System.out.println("[Cache MISS] Fetching bookmarks from DB for userId=" + userId);
		List<Bookmark> bookmarks = bookmarkRepository.findByUserId(userId);
		System.out.println("[Cache PUT] Stored bookmarks in cache for userId=" + userId);
		return bookmarks;
	}

	@Transactional
	public void delete_bookmark(Long bookmarkId) {
		Optional<Bookmark> opt_b = bookmarkRepository.findById(bookmarkId);
		opt_b.ifPresent(bookmark -> {
			Long userId = bookmark.getUserId();
			bookmarkRepository.deleteById(bookmarkId);
			evictBookmarkCache(userId);
		});

	}

	@Transactional
	public void delete_bookmark_by_ids(Long userId, Long jobId) {
		bookmarkRepository.deleteByUserIdAndJobId(userId, jobId);
//		evictBookmarkCache(userId);
	}

	private void evictBookmarkCache(Long userId) {
		Cache cache = cacheManager.getCache("bookmarks");
		if (cache != null) {
			cache.evict(userId);
			System.out.println("[Cache EVICT] Evicted cache for userId=" + userId);
		}
	}

}

package com.jobportalapp.BookmarkService.controller;

import com.jobportalapp.BookmarkService.model.Bookmark;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.jobportalapp.BookmarkService.service.BookmarkService;

import java.util.List;

@RestController
@RequestMapping("/api/v1")
public class BookmarkController {
    
	@Autowired
    private BookmarkService bookmarkService;

    @GetMapping("/getAllBookmarks")
    public ResponseEntity<List<Bookmark>> getAllBookmarks(@RequestParam Long userId) {
        List<Bookmark> all_bookmarks = bookmarkService.getAllBookmarks(userId);
        return new ResponseEntity<>(all_bookmarks, HttpStatus.OK);
    }

    @DeleteMapping("/deleteBookmark_id")
    public ResponseEntity<String> deleteBookmark(@RequestParam Long bookmarkId) {
        bookmarkService.delete_bookmark(bookmarkId);
        return new ResponseEntity<>("Bookmark Deleted...", HttpStatus.OK);
    }

    @DeleteMapping("/deleteBookmark_jobId/{jobId}")
    public ResponseEntity<String> deleteBookmarkByJobId(@PathVariable Long jobId, @RequestParam Long userId) {
        bookmarkService.delete_bookmark_by_ids(userId, jobId);
        return new ResponseEntity<>("Bookmark Deleted...", HttpStatus.OK);
    }
}

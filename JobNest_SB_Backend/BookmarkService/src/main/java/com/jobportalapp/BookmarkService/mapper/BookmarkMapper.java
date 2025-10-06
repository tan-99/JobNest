package com.jobportalapp.BookmarkService.mapper;

import com.jobportalapp.BookmarkService.bookmarkdto.BookmarkRequestDTO;
import com.jobportalapp.BookmarkService.bookmarkdto.CategoryDTO;
import com.jobportalapp.BookmarkService.model.Bookmark;
import org.hibernate.annotations.Array;

import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

public class BookmarkMapper {

    public static Bookmark toEntity(BookmarkRequestDTO dto) {
        if (dto == null || dto.getJob() == null) {
            return null;
        }

        Bookmark bookmark = new Bookmark();
        bookmark.setUserId(dto.getUserId());

        // Map job fields
        var job = dto.getJob();
        bookmark.setJobId(job.getId());
        bookmark.setName(job.getName());
        bookmark.setShortName(job.getShort_name());
        bookmark.setType(job.getType());
        bookmark.setPublicationDate(job.getPublication_date());
//        bookmark.setContents(job.getContents());

        // Map company info if present
        if (job.getCompany() != null) {
            bookmark.setCompanyName(job.getCompany().getName());
            bookmark.setCompanyShortName(job.getCompany().getShort_name());
        }
        if (job.getCategories() != null && !job.getCategories().isEmpty()) {
            List<String> categoryNames = job.getCategories().stream()
                    .map(CategoryDTO::getName)
                    .collect(Collectors.toList());
            bookmark.setCategory(categoryNames);
        } else {
            bookmark.setCategory(Collections.emptyList()); // optional
        }

        // Map landing page URL if present
        if (job.getRefs() != null) {
            bookmark.setLandingPage(job.getRefs().getLanding_page());
        }

        return bookmark;
    }
}

package com.studencollabfin.server.model;

import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import java.time.LocalDateTime;
import java.util.List;

@Data
@Document(collection = "posts")
public class Post {
    @Id
    private String id;
    private String authorId;
    private String content;
    private String postType; // Question, Discussion, Poll, etc.
    private List<String> tags;
    private List<String> likes;
    private List<Comment> comments;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private boolean isResolved;
    private int views;
    
    @Data
    public static class Comment {
        private String id;
        private String authorId;
        private String content;
        private LocalDateTime createdAt;
        private List<String> likes;
        private boolean isAnswer; // For question-type posts
    }
}

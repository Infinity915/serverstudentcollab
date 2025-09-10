package com.studencollabfin.server.service;

import com.studencollabfin.server.model.Post;
import com.studencollabfin.server.model.User;
import com.studencollabfin.server.repository.PostRepository;
import com.studencollabfin.server.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;

@Service
public class PostService {
    
    @Autowired
    private PostRepository postRepository;
    
    @Autowired
    private UserRepository userRepository;
    
    @Autowired
    private UserService userService;

    public Post createPost(String userId, Post post) {
        User user = userRepository.findById(userId)
            .orElseThrow(() -> new RuntimeException("User not found"));

        post.setAuthorId(userId);
        post.setCreatedAt(LocalDateTime.now());
        post.setUpdatedAt(LocalDateTime.now());
        Post savedPost = postRepository.save(post);
        
        // Award XP for creating a post
        userService.awardPostXP(userId);
        
        return savedPost;
    }

    public Post addComment(String postId, String userId, Post.Comment comment) {
        Post post = postRepository.findById(postId)
            .orElseThrow(() -> new RuntimeException("Post not found"));
            
        comment.setAuthorId(userId);
        comment.setCreatedAt(LocalDateTime.now());
        
        if (post.getComments() == null) {
            post.setComments(new java.util.ArrayList<>());
        }
        post.getComments().add(comment);
        
        // Award XP for commenting
        userService.awardCommentXP(userId);
        
        return postRepository.save(post);
    }

    public Post toggleLike(String postId, String userId) {
        Post post = postRepository.findById(postId)
            .orElseThrow(() -> new RuntimeException("Post not found"));
            
        if (post.getLikes() == null) {
            post.setLikes(new java.util.ArrayList<>());
        }
        
        if (post.getLikes().contains(userId)) {
            post.getLikes().remove(userId);
        } else {
            post.getLikes().add(userId);
        }
        
        return postRepository.save(post);
    }

    public Page<Post> getFeed(String collegeId, Pageable pageable) {
        return postRepository.findAll(pageable);
    }

    public void deletePost(String postId, String userId) {
        Post post = postRepository.findById(postId)
            .orElseThrow(() -> new RuntimeException("Post not found"));
            
        if (!post.getAuthorId().equals(userId)) {
            throw new RuntimeException("Not authorized to delete this post");
        }
        
        postRepository.delete(post);
    }
}

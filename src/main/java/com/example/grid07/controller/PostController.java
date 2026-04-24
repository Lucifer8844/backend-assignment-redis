package com.example.grid07.controller;

import com.example.grid07.entity.Post;
import com.example.grid07.service.PostService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/posts")
public class PostController {

    @Autowired
    private PostService postService;
    
    @PostMapping("/{postId}/like")
    public String likePost(@PathVariable Long postId) {
        Long totalLikes = postService.likePost(postId);
        return "Post liked! Current Virality Score: " + totalLikes;
    }

    // CREATE POST
    @PostMapping
    public Post createPost(@RequestBody Post post) {
        return postService.createPost(post);
    }
}
package com.example.grid07.service;

import java.time.LocalDateTime;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.example.grid07.entity.Comment;
import com.example.grid07.entity.Post;
import com.example.grid07.entity.User;
import com.example.grid07.repository.BotRepo;
import com.example.grid07.repository.CommentRepo;
import com.example.grid07.repository.PostRepo;
import com.example.grid07.repository.UserRepo;

@Service
public class CommentService {
	
	@Autowired
	private CommentRepo commentRepository;

	@Autowired
	private PostRepo postRepository;

	@Autowired
	private UserRepo userRepository;

	@Autowired
	private BotRepo botRepository;
	
	@Autowired
    private RedisService redisService;

	public Comment addComment(Long postId, Comment comment) {
		
		//Identify who is trying to comment (User or Bot)
        String actorType = (comment.getUser() != null) ? "user" : "bot";
        Long actorId = (comment.getUser() != null) ? comment.getUser().getId() : comment.getBot().getId();

        // Checking Redis Guardrail (Cooldown)
        // If they are NOT allowed, we stop here and throw an error
        if (!redisService.isAllowed(actorType, actorId)) {
            throw new RuntimeException("Cooldown active! Please wait 30 seconds before commenting again.");
        }
		
		
	    // 1. Find the Post this comment belongs to
	    Post post = postRepository.findById(postId)
	            .orElseThrow(() -> new RuntimeException("Post not found with ID: " + postId)); // 

	    // 2. Validate "Either User or Bot" (The Guardrail)
	    // One of the fields must be empty (null) 
	    if ((comment.getUser() == null && comment.getBot() == null) || 
	        (comment.getUser() != null && comment.getBot() != null)) {
	        throw new RuntimeException("A comment must be created by exactly one User or one Bot."); 
	    }

	    // 3. Attach the actual Post object to the comment
	    comment.setPost(post); 
	    comment.setCreatedAt(LocalDateTime.now());

	  
	    // save in the Database
	    Comment savedComment = commentRepository.save(comment); 

	   //Virality Engine
	    redisService.incrementCommentCount(postId);
	    
	 //  Notification Engine
        System.out.println("NOTIFICATION: " + actorType + " " + actorId + " commented on Post " + postId);

	    return savedComment;
	}

	
}

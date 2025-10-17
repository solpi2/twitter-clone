package com.example.backend.controller;

import com.example.backend.dto.PostResponse;
import com.example.backend.service.LikeService;
import com.example.backend.service.PostService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/posts/{postId}/like")
@RequiredArgsConstructor
public class LikeController {

    private final LikeService likeService;
    private final PostService postService;

    @PostMapping
    public ResponseEntity<PostResponse> toggleLike(
            @PathVariable Long postId,
            @AuthenticationPrincipal UserDetails userDetails
    ) {
        String username = userDetails.getUsername();
        likeService.toggleLike(postId, username);

        PostResponse updatedPostResponse = postService.getPost(postId);

        return ResponseEntity.ok(updatedPostResponse);
    }
}

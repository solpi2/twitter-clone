package com.example.backend.controller;

import com.example.backend.dto.UserResponse;
import com.example.backend.service.FollowService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/users/{userId}")
@RequiredArgsConstructor
public class FollowController {

    private final FollowService followService;

    @PostMapping("/follow")
    public ResponseEntity<Map<String, Boolean>> toggleFollow(
            @PathVariable Long userId,
            @AuthenticationPrincipal UserDetails userDetails
    ) {
        boolean isFollowing = followService.toggleFollow(userId, userDetails.getUsername());
        return ResponseEntity.ok(Map.of("isFollowing", isFollowing));
    }

    @GetMapping("/followers")
    public ResponseEntity<List<UserResponse>> getFollowers(@PathVariable Long userId) {
        List<UserResponse> followers = followService.getFollowers(userId);
        return ResponseEntity.ok(followers);
    }

    @GetMapping("/following")
    public ResponseEntity<List<UserResponse>> getFollowing(@PathVariable Long userId) {
        List<UserResponse> following = followService.getFollowing(userId);
        return ResponseEntity.ok(following);
    }
}

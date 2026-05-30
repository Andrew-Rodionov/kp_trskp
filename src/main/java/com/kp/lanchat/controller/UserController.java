package com.kp.lanchat.controller;

import com.kp.lanchat.dto.user.UserResponse;
import com.kp.lanchat.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    @GetMapping("/search")
    public List<UserResponse> search(@RequestParam("q") String query) {
        return userService.search(query);
    }

    @GetMapping("/me")
    public UserResponse me(Authentication authentication) {
        return userService.me(authentication.getName());
    }

    @GetMapping("/{username}")
    public UserResponse profile(@PathVariable String username) {
        return userService.me(username);
    }

    @PostMapping(value = "/me/avatar", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public UserResponse uploadAvatar(@RequestParam("file") MultipartFile file, Authentication authentication) {
        return userService.uploadAvatar(authentication.getName(), file);
    }
}

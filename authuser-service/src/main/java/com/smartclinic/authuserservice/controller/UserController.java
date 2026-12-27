package com.smartclinic.authuserservice.controller;

import com.smartclinic.authuserservice.repository.UserRepository;
import org.springframework.web.bind.annotation.*;
import java.util.Map;

@RestController
@RequestMapping("/api/users")
public class UserController {

    private final UserRepository users;

    public UserController(UserRepository users) { this.users = users; }

    @GetMapping("/{userCode}")
    public Map<String, String> name(@PathVariable String userCode) {
        return Map.of("name", users.findByUserCode(userCode)
                .map(u -> u.getName()).orElse("Unknown"));
    }
}
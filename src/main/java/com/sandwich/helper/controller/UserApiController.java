package com.sandwich.helper.controller;

import com.sandwich.helper.models.UserDao;
import com.sandwich.helper.models.UserEntity;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class UserApiController {

    @Autowired
    private UserDao userDao;

    @GetMapping("/users/me")
    public UserEntity getCurrentUser(
            Authentication authentication) {

        String email = authentication.getName();

        return userDao
                .getUserDetailsByEmail(email);
    }

    @GetMapping("/users/getFirst")
    public UserEntity getUser() {
        return userDao.getAllUsers().getFirst();
    }
}

package com.sandwich.helper.controller;

import com.sandwich.helper.models.LoginRequest;
import com.sandwich.helper.models.UserDao;
import com.sandwich.helper.models.UserEntity;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.bcrypt.BCrypt;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
public class LoginApiController {

    @Autowired
    private UserDao userDao;

    @PostMapping("/users/login")
    public ResponseEntity loginNewUser(@RequestBody LoginRequest request) {

        List<String> userEmail = userDao.checkUserEmail(request.getEmail());

        if(userEmail.isEmpty()) {
            return new ResponseEntity<>("Пользователь с такой почтой не существует", HttpStatus.NOT_FOUND);
        }

        String password = userDao.checkPasswordByEmail(request.getEmail());

        if(!BCrypt.checkpw(request.getPassword(), password)) {
            return new ResponseEntity<>("Неправильный пароль", HttpStatus.BAD_REQUEST);
        }

        UserEntity user = userDao.getUserDetailsByEmail(request.getEmail());
        return new ResponseEntity<>(user, HttpStatus.OK);
    }
}

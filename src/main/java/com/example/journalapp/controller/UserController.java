package com.example.journalapp.controller;

import com.example.journalapp.api.response.WeatherResponse;
import com.example.journalapp.entity.User;
import com.example.journalapp.repository.UserRepository;
import com.example.journalapp.service.UserService;
import com.example.journalapp.service.WeatherService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/user")
public class UserController {

    @Autowired
    private UserService userService;
    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private WeatherService weatherService;

    @PutMapping
    public ResponseEntity<?> updateUser(@RequestBody User user) {

        Authentication auth =
                SecurityContextHolder.getContext().getAuthentication();

        String username = auth.getName();

        User userInDb = userService.findByUsername(username);

        userInDb.setUsername(user.getUsername());
        userInDb.setPassword(passwordEncoder.encode(user.getPassword()));

        userService.saveNewUser(userInDb);

        return ResponseEntity.ok("User updated");
    }

    @DeleteMapping
    public ResponseEntity<?> deleteUser(@RequestBody User user) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        userRepository.deleteByUsername(auth.getName());
        return ResponseEntity.ok("User deleted");

    }


    @GetMapping
    public ResponseEntity<?> greetings() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        WeatherResponse weatherResponse = weatherService.getWeather("Delhi");
        String greetings = "";
        if (weatherResponse != null && weatherResponse.getCurrent() != null) {
            greetings = ", Weather feels like " + weatherResponse.getCurrent().getFeelslike();
        } else {
            greetings = ", (Weather data unavailable)";
        }

        return new ResponseEntity<>("Hi "+ auth.getName() + greetings, HttpStatus.OK);
    }

}

package com.example.journalapp.controller;


import com.example.journalapp.Cache.AppCache;
import com.example.journalapp.Scheduler.UserScheduler;
import com.example.journalapp.entity.User;
import com.example.journalapp.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/admin")
public class AdminController {

    @Autowired
    private UserService userService;

    @Autowired
    private AppCache appCache;

//    @Autowired
//    private UserScheduler userScheduler;

    @GetMapping("/all-users")
    public ResponseEntity<?> getAllUsers() {
    List<User>all = userService.getAll();
    if(all.isEmpty()){
        return new ResponseEntity<>(HttpStatus.NOT_FOUND);
    }
    return  new ResponseEntity<>(all, HttpStatus.OK);
    }

    @PostMapping("/create-admin-user")
    public void createUser(@RequestBody User user) {
        userService.saveAdmin(user);
    }

    @GetMapping("clear-app-cache")
    public  void clearAppCache(){
        appCache.init();
    }


//    @GetMapping("/test-scheduler")
//    public String testScheduler() {
//        userScheduler.fetchUsersAndSendSaMail();
//        return "Scheduler Executed! Check your console logs.";
//    }
}

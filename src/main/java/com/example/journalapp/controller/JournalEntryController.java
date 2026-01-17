package com.example.journalapp.controller;

import com.example.journalapp.entity.JournalClass;
import com.example.journalapp.entity.User;
import com.example.journalapp.service.JournalEntryService;
import com.example.journalapp.service.UserService;
import org.bson.types.ObjectId;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.annotation.Id;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/journal")
public class JournalEntryController {

    @Autowired
    private JournalEntryService journalEntryService;

    @Autowired
    private UserService userService;


    @GetMapping()
    public ResponseEntity<?> getAllJournalEntriesOfUser() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String username = auth.getName();
        User user =userService.findByUsername(username);
        List<JournalClass> all =  user.getJournalClasses();
        if(all.isEmpty()) {
            return new ResponseEntity<>(HttpStatus.NO_CONTENT);
        }

        return new ResponseEntity<>(all, HttpStatus.OK);
    }

    @PostMapping()
    public ResponseEntity<JournalClass>  saveEntry(@RequestBody JournalClass journalClass) {
        try {
            Authentication auth = SecurityContextHolder.getContext().getAuthentication();
            String username = auth.getName();
            journalEntryService.saveEntry(journalClass,username);
            return new ResponseEntity<>(journalClass, HttpStatus.CREATED);
        }
        catch (Exception e){
            return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
        }

    }

    @GetMapping("/id/{myId}")
    public ResponseEntity<JournalClass> getJournalEntryById(
            @PathVariable ObjectId myId) {

        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String username = auth.getName();
        User user = userService.findByUsername(username);

        List<JournalClass> journalClasses =
                user.getJournalClasses()
                        .stream()
                        .filter(x -> x.getId().equals(myId))
                        .toList();

        if (!journalClasses.isEmpty()) {
            return new ResponseEntity<>(journalClasses.get(0), HttpStatus.OK);
        }

        return new ResponseEntity<>(HttpStatus.NOT_FOUND);
    }


    @DeleteMapping("/id/{myId}")
    public ResponseEntity<?> deleteJournalEntryById(@PathVariable ObjectId myId) {
        Authentication auth =
                SecurityContextHolder.getContext().getAuthentication();

        String username = auth.getName();
        boolean removed= journalEntryService.deleteJournalEntryById(myId,username);
        if(removed){
            return new ResponseEntity<>(HttpStatus.NO_CONTENT);
        }
        return new ResponseEntity<>(HttpStatus.NOT_FOUND);
    }


    @PutMapping("/id/{id}")
    public ResponseEntity<?> updateJournalById(@PathVariable ObjectId id, @RequestBody JournalClass newEntry) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String username = auth.getName();

        Optional<JournalClass> optionalOld = journalEntryService.getJournalEntryById(id);
        User user = userService.findByUsername(username);

        List<JournalClass> journalClasses = user.getJournalClasses().stream().filter(x -> x.getId()
                        .equals(id)).toList();

        if (!journalClasses.isEmpty()) {
            Optional<JournalClass> journalClass = journalEntryService.getJournalEntryById(id);

            if (journalClass.isPresent()) {
                JournalClass old =  journalClass.get();
                old.setTitle(newEntry.getTitle()!=null && !newEntry.getTitle().equals("") ? newEntry.getTitle() : old.getTitle());
                old.setContent(newEntry.getContent()!=null && !newEntry.getContent().equals("") ? newEntry.getContent() : old.getContent());
                journalEntryService.saveEntry(old);
                return new ResponseEntity<>(HttpStatus.OK);
            }
        }
        return new ResponseEntity<>(HttpStatus.NOT_FOUND);
    }

}

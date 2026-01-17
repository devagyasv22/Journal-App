package com.example.journalapp.service;

import com.example.journalapp.entity.JournalClass;
import com.example.journalapp.entity.User;
import com.example.journalapp.repository.JournalEntryRepository;
import org.bson.types.ObjectId;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class JournalEntryService {
    @Autowired
    private JournalEntryRepository journalEntryRepository;
    @Autowired
    private UserService userService;

    @Transactional
    public void saveEntry(JournalClass journalClass, String userName) {
        try{
            User user = userService.findByUsername(userName);
            journalClass.setDate(LocalDateTime.now());
            journalEntryRepository.save(journalClass);
            JournalClass saved = journalEntryRepository.save(journalClass);
            user.getJournalClasses().add(saved);
            userService.saveUser(user);
        }
        catch(Exception e){
            throw new RuntimeException("something went wrong");
        }
    }

    public void saveEntry(JournalClass old) {
        journalEntryRepository.save(old);
    }

    public List<JournalClass> getAllJournalEntries(){
        return journalEntryRepository.findAll();
    }

    public Optional<JournalClass> getJournalEntryById(ObjectId id) {
        return journalEntryRepository.findById(id);
    }

    @Transactional
    public boolean deleteJournalEntryById(ObjectId id, String username) {
        boolean removed=false;
        try {
            User user = userService.findByUsername(username);
            removed = user.getJournalClasses().removeIf(j -> j.getId().equals(id));

            if (removed) {
                userService.saveUser(user);
                journalEntryRepository.deleteById(id);
            }
        }
        catch (Exception e){
            System.out.println(e.getMessage());
        }
    return removed;
    }



}

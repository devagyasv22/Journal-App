package com.example.journalapp.Scheduler;


import com.example.journalapp.Cache.AppCache;
import com.example.journalapp.entity.JournalClass;
import com.example.journalapp.entity.User;
import com.example.journalapp.enums.Sentiment;
import com.example.journalapp.repository.UserRepository;
import com.example.journalapp.repository.UserRepositoryImpl;
import com.example.journalapp.service.EmailService;
import com.example.journalapp.service.SentimentAnalysisService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class UserScheduler {

    @Autowired
    private UserRepositoryImpl userRepository;

    @Autowired
    private EmailService emailService;

    @Autowired
    private SentimentAnalysisService sentimentAnalysisService;

    @Autowired
    private MongoTemplate mongoTemplate;

    @Autowired
    private AppCache appCache;

//    @Scheduled(cron = "0 0 9 * * Sun")
    public void fetchUsersAndSendSaMail() {
        List<User> users = userRepository.getUserForSA();
//        System.out.println("Step 1: Found " + users.size() + " users for SA.");
        for (User user : users) {
            List<JournalClass> journalEntries = user.getJournalClasses();

            List<Sentiment> sentiments = journalEntries.stream()
                    .filter(x -> x.getDate().isAfter(LocalDateTime.now().minus(7, ChronoUnit.DAYS)))
                    .map(x->x.getSentiment()).collect(Collectors.toList());

//            System.out.println("Step 2: User " + user.getUsername() + " has " + sentiments.size() + " recent entries.");

            Map<Sentiment, Integer> sentimentCounts = new HashMap<>();
            for (Sentiment sentiment : sentiments) {
                if (sentiment != null) {
                    sentimentCounts.put(sentiment, sentimentCounts.getOrDefault(sentiment, 0) + 1);
                }
            }

            Sentiment mostFrequentSentiment = null;
            int maxCount = 0;
            for (Map.Entry<Sentiment, Integer> entry : sentimentCounts.entrySet()) {
                if (entry.getValue() > maxCount) {

                    maxCount = entry.getValue();
                    mostFrequentSentiment = entry.getKey();
                }
            }


            if (mostFrequentSentiment != null) {
//                System.out.println("Step 3: Sending email to " + user.getEmail() + " with sentiment " + mostFrequentSentiment);
                emailService.sendEmail(user.getEmail(), "Sentiment for last 7 days", mostFrequentSentiment.toString()
                );
            }
        }
    }

    @Scheduled(cron = "0 0/10 * ? * *")
    public void clearAppCache() {
        appCache.init();
    }
}

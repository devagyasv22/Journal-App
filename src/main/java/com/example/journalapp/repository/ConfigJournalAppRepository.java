package com.example.journalapp.repository;

import com.example.journalapp.entity.ConfigJournalApp;
import com.example.journalapp.entity.JournalClass;
import org.bson.types.ObjectId;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface ConfigJournalAppRepository extends MongoRepository<ConfigJournalApp, ObjectId> {

}

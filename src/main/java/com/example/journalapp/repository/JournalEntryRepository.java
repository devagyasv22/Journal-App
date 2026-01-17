package com.example.journalapp.repository;

import com.example.journalapp.entity.JournalClass;
import org.bson.types.ObjectId;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface JournalEntryRepository
        extends MongoRepository<JournalClass, ObjectId> {
}

package com.example.journalapp.entity;

import com.example.journalapp.enums.Sentiment;
import lombok.*;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import org.bson.types.ObjectId;

import java.time.LocalDateTime;
@Data
@NoArgsConstructor
@Document(collection = "journal")
public class JournalClass {

    @Id
    private ObjectId id;
    @NonNull
    private String title;
    private String content;

    private LocalDateTime date;
    private Sentiment sentiment;
}

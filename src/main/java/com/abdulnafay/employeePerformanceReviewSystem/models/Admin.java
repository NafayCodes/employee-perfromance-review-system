package com.abdulnafay.employeePerformanceReviewSystem.models;

import java.util.List;

import org.bson.types.ObjectId;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import lombok.Data;
import lombok.NoArgsConstructor;

@Document(collection = "admins")
@Data
@NoArgsConstructor
public class Admin {
    @Id
    private ObjectId id;

    @Indexed(unique = true)
    private String userName;

    private String password;

    private List<String> roles;
}

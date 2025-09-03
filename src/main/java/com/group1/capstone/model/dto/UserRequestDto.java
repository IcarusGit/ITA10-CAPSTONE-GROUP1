package com.group1.capstone.model.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Getter;
import lombok.Setter;

import java.sql.Timestamp;


@Getter
@Setter
public class UserRequestDto {
    @JsonProperty("id")
    private int id;
    @JsonProperty("firstName")
    private String firstName;
    @JsonProperty("lastName")
    private String lastName;
    @JsonProperty("username")
    private String username;
    @JsonProperty("email")
    private String email;
    @JsonProperty("contactNumber")
    private String contactNumber;
    @JsonProperty("role")
    private String role;
    @JsonProperty("createdAt")
    private Timestamp createdAt;
    @JsonProperty("updatedAt")
    private Timestamp updatedAt;
}
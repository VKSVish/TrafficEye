package com.trafficeye.payload.request;

import lombok.Data;

@Data
public class SignupRequest {
    private String badgeNumber;
    private String name;
    private String rank;
    private String password;
    private String role;
}

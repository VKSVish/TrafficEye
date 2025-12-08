package com.trafficeye.payload.request;

import lombok.Data;

@Data
public class LoginRequest {
    private String badgeNumber;
    private String password;
}

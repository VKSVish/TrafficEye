package com.trafficeye.payload.response;

import lombok.Data;
import java.util.List;

@Data
public class JwtResponse {
    private String token;
    private String type = "Bearer";
    private Long id;
    private String badgeNumber;
    private String rank;
    private List<String> roles;

    public JwtResponse(String accessToken, Long id, String badgeNumber, String rank, List<String> roles) {
        this.token = accessToken;
        this.id = id;
        this.badgeNumber = badgeNumber;
        this.rank = rank;
        this.roles = roles;
    }
}

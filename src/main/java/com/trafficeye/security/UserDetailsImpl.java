package com.trafficeye.security;

import java.util.Collection;
import java.util.List;
import java.util.Objects;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import com.trafficeye.model.Officer;
import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.Getter;

public class UserDetailsImpl implements UserDetails {
    private static final long serialVersionUID = 1L;

    @Getter
    private Long id;
    private String username;
    @Getter
    private String rank;
    @JsonIgnore
    private String password;
    private Collection<? extends GrantedAuthority> authorities;

    public UserDetailsImpl(Long id, String username, String rank, String password,
            Collection<? extends GrantedAuthority> authorities) {
        this.id = id;
        this.username = username;
        this.rank = rank;
        this.password = password;
        this.authorities = authorities;
    }

    public static UserDetailsImpl build(Officer officer) {
        // Ensure role has ROLE_ prefix if not present, though usually stored in DB
        // For simplicity assuming DB has "ROLE_ADMIN" or "ROLE_OFFICER"
        List<GrantedAuthority> authorities = List.of(new SimpleGrantedAuthority(officer.getRole()));

        return new UserDetailsImpl(
                officer.getId(),
                officer.getBadgeNumber(),
                officer.getRank(),
                officer.getPassword(),
                authorities);
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return authorities;
    }

    @Override
    public String getPassword() {
        return password;
    }

    @Override
    public String getUsername() {
        return username;
    }

    @Override
    public boolean isAccountNonExpired() {
        return true;
    }

    @Override
    public boolean isAccountNonLocked() {
        return true;
    }

    @Override
    public boolean isCredentialsNonExpired() {
        return true;
    }

    @Override
    public boolean isEnabled() {
        return true;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o)
            return true;
        if (o == null || getClass() != o.getClass())
            return false;
        UserDetailsImpl user = (UserDetailsImpl) o;
        return Objects.equals(id, user.id);
    }
}

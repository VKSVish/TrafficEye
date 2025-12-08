package com.trafficeye.security;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.trafficeye.model.Officer;
import com.trafficeye.repository.OfficerRepository;

@Service
public class UserDetailsServiceImpl implements UserDetailsService {
    @Autowired
    OfficerRepository officerRepository;

    @Override
    @Transactional
    public UserDetails loadUserByUsername(String badgeNumber) throws UsernameNotFoundException {
        Officer officer = officerRepository.findByBadgeNumber(badgeNumber)
                .orElseThrow(() -> new UsernameNotFoundException("User Not Found with badge number: " + badgeNumber));

        return UserDetailsImpl.build(officer);
    }
}

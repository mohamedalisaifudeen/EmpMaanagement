package com.Assignment.Assignment.service;

import com.Assignment.Assignment.Config.CustomUserDetails;
import com.Assignment.Assignment.model.User;
import com.Assignment.Assignment.repo.UserRepo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
public class CustomUserDetailsService implements UserDetailsService {

    @Autowired
    private UserRepo userRepo;

    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        User user=userRepo.getUserByUsername(username);
        if (user==null){
            throw  new UsernameNotFoundException("Could not find the username");
        }
        return new CustomUserDetails(user);

    }
}

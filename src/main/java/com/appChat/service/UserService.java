package com.appChat.service;

import com.appChat.entity.User;
import com.appChat.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;

    //Lấy tất cả user trừ chính người login
    public List<User> getAllUsersExcept(Long currentUserId) {
        return userRepository.findAll()
                             .stream()
                             .filter(u -> !u.getUserId().equals(currentUserId))
                             .toList();
    }
    
    //Lấy user theo id
    public User getById(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("User id " + id + " not found"));
    }
}

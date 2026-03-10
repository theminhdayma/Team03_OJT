package com.ra.base_spring_boot.config;

import com.ra.base_spring_boot.model.User;
import com.ra.base_spring_boot.repository.IUserRepository;
import com.ra.base_spring_boot.services.IUserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Component
public class DeleteUnverifiedUsers {

    @Autowired
    private IUserRepository userRepository;
    @Autowired
    private IUserService userService;


    @Scheduled(fixedRate = 60 * 60* 1000)
    @Transactional
    public void deleteUnverifiedUsers() {
        LocalDateTime threshold = LocalDateTime.now().minusDays(1);
        List<User> usersToDelete = userRepository.findUnverifiedUsersBefore(threshold);

        for (User user : usersToDelete) {
            userService.deleteUserById(user.getId());
        }
    }
}

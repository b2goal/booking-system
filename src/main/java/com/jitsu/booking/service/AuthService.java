package com.jitsu.booking.service;

import java.util.Optional;
import com.jitsu.booking.dao.UserDao;
import com.jitsu.booking.model.User;
import com.jitsu.booking.util.JwtUtil;
import org.mindrot.jbcrypt.BCrypt;

public class AuthService {
    private final UserDao userDao;

    public AuthService(UserDao userDao) {
        this.userDao = userDao;
    }

    public Optional<String> login(String username, String password) {
        Optional<User> userOpt = userDao.findByName(username);

        if (userOpt.isEmpty()) {
            return Optional.empty(); // User not found
        }

        User user = userOpt.get();
        if (BCrypt.checkpw(password, user.getPasswordHash())) {
            String token = JwtUtil.generateToken(user.getId(), user.getRole());
            return Optional.of(token);
        }

        return Optional.empty(); // Password incorrect
    }
}

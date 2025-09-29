package com.DoD.definitionOfDone.services;

import com.DoD.definitionOfDone.models.PasswordResetToken;
import com.DoD.definitionOfDone.models.User;
import com.DoD.definitionOfDone.repositories.PasswordTokenRepository;
import com.DoD.definitionOfDone.repositories.UserRepository;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Date;

@Slf4j
@Service
@AllArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final PasswordTokenRepository passwordTokenRepository;
    PasswordEncoder encoder;

    public Integer findUserIdByUsername(String username){
        return userRepository.findUserIdByUsername(username);
    }

    public User findUserByEmail(String email){
        return userRepository.findByEmail(email);
    }

    public void createPasswordResetTokenForUser(User user, String token) {
        Date expirationDate = new Date(System.currentTimeMillis() + 3600000);
        PasswordResetToken myToken = new PasswordResetToken(token, user, expirationDate);
        passwordTokenRepository.save(myToken);
    }

    public boolean tokenExists(String token) {
        PasswordResetToken existingToken = passwordTokenRepository.findByToken(token);
        return existingToken != null;
    }

    public void updatePassword(String password, String email){
        User user = findUserByEmail(email);
        user.setPassword(encoder.encode(password));
        userRepository.save(user);
    }
}

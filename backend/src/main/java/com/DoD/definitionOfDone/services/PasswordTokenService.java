package com.DoD.definitionOfDone.services;

import com.DoD.definitionOfDone.models.PasswordResetToken;
import com.DoD.definitionOfDone.repositories.PasswordTokenRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.Calendar;
import java.util.Date;

@Slf4j
@Service
@RequiredArgsConstructor
public class PasswordTokenService {

    private final PasswordTokenRepository passwordTokenRepository;

    public String validatePasswordResetToken(String token) {
        PasswordResetToken passwordResetToken = passwordTokenRepository.findByToken(token);
        if (passwordResetToken == null) {
            return "Invalid token";
        }
        return passwordResetToken.getExpiryDate().before(new Date()) ? "Expired" : null;
    }

    public String getEmailFromToken(String token) {
        PasswordResetToken passwordResetToken = passwordTokenRepository.findByToken(token);
        if (passwordResetToken == null) {
            return "";
        }
        return passwordResetToken.getUser().getEmail();
    }


}

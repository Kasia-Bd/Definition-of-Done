package com.DoD.definitionOfDone.API;

import com.DoD.definitionOfDone.payload.request.ChangePasswordRequest;
import com.DoD.definitionOfDone.payload.request.ResetPasswordRequest;
import com.DoD.definitionOfDone.models.User;
import com.DoD.definitionOfDone.payload.request.ValidateTokenRequest;
import com.DoD.definitionOfDone.payload.response.GenericResponse;
import com.DoD.definitionOfDone.payload.response.ValidateTokenResponse;
import com.DoD.definitionOfDone.services.PasswordTokenService;
import com.DoD.definitionOfDone.services.UserService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.env.Environment;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

import org.springframework.context.MessageSource;

@Slf4j
@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;
    private final MessageSource messageSource;
    private final JavaMailSender mailSender;
    private final Environment env;
    private final PasswordTokenService passwordTokenService;

    @GetMapping("/getIdUser/{username}")
    public Integer findUserIdByUsername(@PathVariable String username) {
        log.info("Controller: Find user by username: {}", username);
        return userService.findUserIdByUsername(username);
    }

    // send token to user email
    @PostMapping("/resetPassword")
    public ResponseEntity<GenericResponse> resetPassword(HttpServletRequest request, @Valid @RequestBody ResetPasswordRequest resetPasswordRequest){
        log.info("Controller: Reset password for user: {}", resetPasswordRequest.getEmail());
        User user = userService.findUserByEmail(resetPasswordRequest.getEmail());
        if (user == null){
            throw new UsernameNotFoundException("User not found");
        }
        String token = UUID.randomUUID().toString();
        if (userService.tokenExists(token)){
            return ResponseEntity.status(HttpStatus.CONFLICT).body(new GenericResponse("Token already exists"));
        }
        userService.createPasswordResetTokenForUser(user, token);
        try {
            mailSender.send(constructResetTokenEmail(getAppUrl(request), token, user));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(new GenericResponse("Failed to send password reset email. " +
                    "Please try again later."));
        }
        return ResponseEntity.ok(new GenericResponse("Successful email sent"));
    }

    private String getAppUrl(HttpServletRequest request) {
        return request.getScheme() + "://" + request.getServerName() + ":" + request.getServerPort();
    }

    private SimpleMailMessage constructResetTokenEmail(
            String contextPath, String token, User user) {
        String url = contextPath + "/user/changePassword?token=" + token;
        String body = "Reset password token: " + token;
        return constructEmail("Reset Password", body, user);
    }

    private SimpleMailMessage constructEmail(String subject, String body,
                                             User user) {
        SimpleMailMessage email = new SimpleMailMessage();
        email.setSubject(subject);
        email.setText(body);
        email.setTo(user.getEmail());
        email.setFrom(env.getProperty("support.email"));
        return email;
    }


    @PostMapping("/validateToken")
    public ResponseEntity<ValidateTokenResponse> validateToken(HttpServletRequest request, @Valid @RequestBody ValidateTokenRequest validateTokenRequest) {
        String result = passwordTokenService.validatePasswordResetToken(validateTokenRequest.getToken());
        if (result != null){
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(new ValidateTokenResponse("Token invalid", ""));
        } else {
            return ResponseEntity.status(HttpStatus.OK).body(new ValidateTokenResponse(
                    "Token valid",
                    passwordTokenService.getEmailFromToken(validateTokenRequest.getToken())));
        }
    }

    @PostMapping("/changePassword")
    public ResponseEntity<GenericResponse> changePassword(HttpServletRequest request, @Valid @RequestBody ChangePasswordRequest changePasswordRequest) {
        log.info("Controller: Change password for user: {} {}", changePasswordRequest.getEmail(), changePasswordRequest.getPassword());
        try {
            userService.updatePassword(changePasswordRequest.getPassword(), changePasswordRequest.getEmail());
        } catch (Exception e){
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(new GenericResponse("Failed to send password reset email. " +
                    "Please try again later."));
        }
        return ResponseEntity.ok(new GenericResponse("Successful password change"));


    }

}

package app.service;

import java.time.LocalDateTime;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import app.model.Role;
import app.model.User;
import app.repository.UserRepository;
import app.util.Hash;
import app.util.Otp;

@Service
public class UserService {

    private final UserRepository userRepository;

    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public boolean usernameTaken(String username) {
        return userRepository.existsByUsername(username);
    }

    public boolean emailTaken(String email) {
        return userRepository.existsByEmail(email);
    }

    @Transactional(readOnly = true)
    public Optional<User> findById(Long id) {
        return userRepository.findById(id);
    }

    @Transactional(readOnly = true)
    public Optional<User> findByUsername(String username) {
        return userRepository.findByUsername(username);
    }

    @Transactional(readOnly = true)
    public Optional<User> findByEmail(String email) {
        return userRepository.findByEmail(email);
    }

    @Transactional(readOnly = true)
    public Page<User> findByNameContaining(String keywords, Pageable page) {
        return userRepository.findByUsernameContainingIgnoreCase(keywords, page);
    }

    @Transactional(readOnly = true)
    public Page<User> findAll(Pageable page) {
        return userRepository.findAll(page);
    }

    @Transactional
    public User register(String username, String email, String password, Role role) {
        User user = new User();
        user.setUsername(username);
        user.setEmail(email);
        user.setPassword(Hash.hashPassword(password));
        user.setRole(role);
        user.setEmailVerified(false);
        return userRepository.save(user);
    }

    @Transactional
    public Optional<String> reissueVerificationCode(String username) {
        return userRepository.findByUsername(username)
                .filter(user -> !Boolean.TRUE.equals(user.getEmailVerified()))
                .map(user -> {
                    String code = Otp.generate();
                    user.setVerificationOtp(code);
                    user.setVerificationOtpExpiresAt(LocalDateTime.now().plusMinutes(Otp.VALID_MINUTES));
                    return code;
                });
    }

    @Transactional
    public boolean verifyEmail(String username, String code) {
        LocalDateTime now = LocalDateTime.now();
        return userRepository.findByUsername(username)
                .filter(user -> code != null && code.equals(user.getVerificationOtp()))
                .filter(user -> user.getVerificationOtpExpiresAt() != null
                        && user.getVerificationOtpExpiresAt().isAfter(now))
                .map(user -> {
                    user.setEmailVerified(true);
                    user.setVerificationOtp(null);
                    user.setVerificationOtpExpiresAt(null);
                    return true;
                })
                .orElse(false);
    }

    @Transactional
    public Optional<String> createPasswordResetCode(String email) {
        return userRepository.findByEmail(email)
                .map(user -> {
                    String code = Otp.generate();
                    user.setResetOtp(code);
                    user.setResetOtpExpiresAt(LocalDateTime.now().plusMinutes(Otp.VALID_MINUTES));
                    return code;
                });
    }

    @Transactional
    public boolean resetPassword(String email, String code, String newPassword) {
        LocalDateTime now = LocalDateTime.now();
        return userRepository.findByEmail(email)
                .filter(user -> code != null && code.equals(user.getResetOtp()))
                .filter(user -> user.getResetOtpExpiresAt() != null
                        && user.getResetOtpExpiresAt().isAfter(now))
                .map(user -> {
                    user.setPassword(Hash.hashPassword(newPassword));
                    user.setResetOtp(null);
                    user.setResetOtpExpiresAt(null);
                    return true;
                })
                .orElse(false);
    }

    @Transactional
    public boolean updateAvatar(Long userId, String avatarUrl) {
        return userRepository.findById(userId)
                .map(user -> {
                    user.setAvatarUrl(avatarUrl);
                    return true;
                })
                .orElse(false);
    }
}

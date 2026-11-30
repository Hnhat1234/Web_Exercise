package app.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import app.model.Role;
import app.model.User;
import app.repository.UserRepository;
import app.util.Hash;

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
        return userRepository.save(user);
    }

    @Transactional(readOnly = true)
    public User authenticate(String username, String password) {
        return userRepository.findByUsername(username)
                .filter(user -> Hash.checkPassword(password, user.getPassword()))
                .orElse(null);
    }
}

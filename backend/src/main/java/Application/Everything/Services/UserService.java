package Application.Everything.Services;

import Application.Everything.Entities.User;
import Application.Everything.Repositories.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Autowired
    public UserService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public List<User> getUsers() {
        List<User> userList = new ArrayList<>();
        userRepository.findAll().forEach(userList::add);
        return userList;
    }

    public boolean checkUser(String username, String rawPassword) {
        User user = userRepository.findUserByUsername(username);
        return user != null && passwordEncoder.matches(rawPassword, user.getPassword());
    }

    public boolean addUser(String username, String rawPassword) {
        if (userRepository.findUserByUsername(username) != null) {
            return false;
        }
        try {
            User user = new User();
            user.setUsername(username);
            user.setPassword(passwordEncoder.encode(rawPassword));
            userRepository.save(user);
            return true;
        } catch (IllegalArgumentException | OptimisticLockingFailureException ignored) {
            return false;
        }
    }
}

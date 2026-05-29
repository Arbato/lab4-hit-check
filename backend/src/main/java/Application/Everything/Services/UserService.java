package Application.Everything.Services;

import Application.Everything.Entities.User;
import Application.Everything.Repositories.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class UserService {

    @Autowired
    private UserRepository userRepository;

    public List<User> getUsers(){
        List<User> userList = new ArrayList<>();
        userRepository.findAll().forEach(userList::add);
        return userList;
    }

    public boolean checkUser(User user){
        User userFromDB = userRepository.findUserByUsername(user.getUsername());
        if (userFromDB == null) return false;
        else {
            return userFromDB.getPassword().equals(user.getPassword());
        }
    }

    public boolean addUser(User user){
        try {
            userRepository.save(user);
            return true;
        } catch (IllegalArgumentException | OptimisticLockingFailureException ignored){}
        return false;
    }
}

package Application.Everything.Services;

import Application.Everything.Entities.Point;
import Application.Everything.Entities.User;
import Application.Everything.Forms.PointForm;
import Application.Everything.Repositories.PointRepository;
import Application.Everything.Repositories.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.security.crypto.bcrypt.BCrypt;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.PostMapping;

import java.util.ArrayList;
import java.util.List;

@Service
public class PointService {

    @Autowired
    private PointRepository pointRepository;

    @Autowired
    private UserRepository userRepository;

    public List<Point> getPoints(String username, String password){
        User user = userRepository.findUserByUsername(username);
        List<Point> pointList = new ArrayList<>();
        if (user != null)
            if (user.getPassword().equals(String.valueOf(password.hashCode())))
                pointRepository.findPointsByUserId(user.getId()).forEach(pointList::add);
        return pointList;
    }

    public boolean addPoint(Point point, String username, String password){
        try {
            User user = userRepository.findUserByUsername(username);
            if (user != null)
                if (user.getPassword().equals(String.valueOf(password.hashCode()))) {
                    point.setUser_id(user.getId());
                    pointRepository.save(point);
                    return true;
                }
        } catch (IllegalArgumentException | OptimisticLockingFailureException ignored){
        }
        return false;
    }

    public boolean deletePoints(String username, String password){
        User user = userRepository.findUserByUsername(username);
        if (user != null)
            if (user.getPassword().equals(String.valueOf(password.hashCode()))) {
                pointRepository.deletePointsByUserId(user.getId());
                return true;
            }
        return false;
    }
}

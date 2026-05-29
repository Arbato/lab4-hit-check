package Application.Everything.Services;

import Application.Everything.Entities.Point;
import Application.Everything.Entities.User;
import Application.Everything.Repositories.PointRepository;
import Application.Everything.Repositories.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class PointService {

    private final PointRepository pointRepository;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Autowired
    public PointService(PointRepository pointRepository,
                        UserRepository userRepository,
                        PasswordEncoder passwordEncoder) {
        this.pointRepository = pointRepository;
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public List<Point> getPoints(String username, String rawPassword) {
        User user = authenticate(username, rawPassword);
        if (user == null) return List.of();
        List<Point> pointList = new ArrayList<>();
        pointRepository.findPointsByUserId(user.getId()).forEach(pointList::add);
        return pointList;
    }

    public boolean addPoint(Point point, String username, String rawPassword) {
        User user = authenticate(username, rawPassword);
        if (user == null) return false;
        try {
            point.setUser_id(user.getId());
            pointRepository.save(point);
            return true;
        } catch (IllegalArgumentException | OptimisticLockingFailureException ignored) {
            return false;
        }
    }

    public boolean deletePoints(String username, String rawPassword) {
        User user = authenticate(username, rawPassword);
        if (user == null) return false;
        pointRepository.deletePointsByUserId(user.getId());
        return true;
    }

    private User authenticate(String username, String rawPassword) {
        User user = userRepository.findUserByUsername(username);
        if (user == null) return null;
        return passwordEncoder.matches(rawPassword, user.getPassword()) ? user : null;
    }
}

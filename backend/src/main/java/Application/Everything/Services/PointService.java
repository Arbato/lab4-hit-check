package Application.Everything.Services;

import Application.Everything.Entities.Point;
import Application.Everything.Entities.User;
import Application.Everything.Forms.PointForm;
import Application.Everything.Repositories.PointRepository;
import Application.Everything.Repositories.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.sql.Time;
import java.time.LocalTime;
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

    public boolean addPoint(PointForm form) {
        User user = authenticate(form.getUsername(), form.getPassword());
        if (user == null) return false;
        try {
            Point point = buildPoint(form.getXValue(), form.getYValue(), form.getRValue());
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

    private static Point buildPoint(double x, double y, double r) {
        long start = System.nanoTime();
        Point point = new Point();
        point.setXValue(x);
        point.setYValue(y);
        point.setRValue(r);
        point.setRequestTime(Time.valueOf(LocalTime.now()));
        point.setHitResult(isHit(x, y, r));
        point.setExecutionTime(System.nanoTime() - start);
        return point;
    }

    /**
     * Составная фигура: четверть круга, прямоугольник и треугольник.
     * Положительный r — фигура в I/II/IV четвертях, отрицательный — зеркальная в III.
     */
    private static boolean isHit(double x, double y, double r) {
        if (r < 0) {
            if (x <= 0 && y <= 0) {
                return x * x + y * y <= r * r / 4;
            }
            if (x >= 0 && y <= 0) {
                return x <= -r && y >= r;
            }
            if (x >= 0 && y >= 0) {
                return y <= -x - r;
            }
            return false;
        }
        if (x >= 0 && y >= 0) {
            return x * x + y * y <= r * r / 4;
        }
        if (x <= 0 && y >= 0) {
            return x >= -r && y <= r;
        }
        if (x <= 0 && y <= 0) {
            return y >= -x - r;
        }
        return false;
    }
}

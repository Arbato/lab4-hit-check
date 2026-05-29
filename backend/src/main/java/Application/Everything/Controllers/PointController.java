package Application.Everything.Controllers;

import Application.Everything.Entities.Point;
import Application.Everything.Forms.PointForm;
import Application.Everything.Forms.UserForm;
import Application.Everything.Services.PointService;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;

@RestController
@RequestMapping("/points")
public class PointController {

    @Autowired
    private PointService pointService;

    @PostMapping("/getPoints")
    public String getPoints(@Valid @RequestBody UserForm userForm) {
        List<Point> pointList = pointService.getPoints(userForm.getUsername(), userForm.getPassword());

        ObjectMapper objectMapper = new ObjectMapper();
        HashMap<String, Object> map = new HashMap<>();

        try {
            map.put("result", "success");
            map.put("list", pointList);
            return objectMapper.writeValueAsString(map);
        } catch (JsonProcessingException e) {
            return "{\"result\":\"failure\"}";
        }
    }

    @PostMapping("/addPoint")
    public String addPoint(@Valid @RequestBody PointForm pointForm) {
        if (pointService.addPoint(pointForm)) {
            return "{\"result\":\"success\"}";
        }
        return "{\"result\":\"failure\"}";
    }

    @PostMapping("/deletePoints")
    public String deletePoints(@Valid @RequestBody UserForm userForm) {
        if (pointService.deletePoints(userForm.getUsername(), userForm.getPassword())) {
            return "{\"result\":\"success\"}";
        }
        return "{\"result\":\"failure\"}";
    }
}

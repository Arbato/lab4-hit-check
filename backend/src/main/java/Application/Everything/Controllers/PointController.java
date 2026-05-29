package Application.Everything.Controllers;

import Application.Everything.Entities.Point;
import Application.Everything.Forms.PointForm;
import Application.Everything.Forms.UserForm;
import Application.Everything.Services.PointService;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.sql.Time;
import java.time.LocalTime;
import java.util.HashMap;
import java.util.List;

@RestController
@RequestMapping("/points")
public class PointController {

    @Autowired
    private PointService pointService;

    @PostMapping("/getPoints")
    public String getPoints(@RequestBody UserForm userForm){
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
    public String addPoint(@RequestBody PointForm pointForm){
        System.out.println(pointForm.toString());
        Long start = System.nanoTime();

        Point point = new Point();

        point.setRequestTime(Time.valueOf(LocalTime.now()));

        Double xValue = pointForm.getXValue();
        Double yValue = pointForm.getYValue();
        Double rValue = pointForm.getRValue();

        point.setXValue(xValue);
        point.setYValue(yValue);
        point.setRValue(rValue);

        boolean xFlag = true;
        boolean yFlag = true;
        boolean rFlag = true;

        if (!((xValue <= 5) && (xValue >= -5))) xFlag = false;
        if (!((yValue <= 5) && (yValue >= -3))) yFlag = false;
        if (!((rValue <= 5) && (rValue >= -5))) rFlag = false;

        boolean hitResult = false;

        if (xFlag && yFlag && rFlag){

            if (rValue < 0) {

                if (xValue <= 0 && yValue <= 0) {
                    if (xValue * xValue + yValue * yValue <= rValue * rValue / 4)
                        hitResult = true;
                } else if (xValue >= 0 && yValue <= 0) {
                    if (xValue <= -1 * rValue && yValue >= rValue)
                        hitResult = true;
                } else if (xValue >= 0 && yValue >= 0) {
                    if (yValue <= -1 * xValue - rValue)
                        hitResult = true;
                }

            } else {

                if (xValue >= 0 && yValue >= 0) {
                    if (xValue * xValue + yValue * yValue <= rValue * rValue / 4)
                        hitResult = true;
                } else if (xValue <= 0 && yValue >= 0) {
                    if (xValue >= -1 * rValue && yValue <= rValue)
                        hitResult = true;
                } else if (xValue <= 0 && yValue <= 0) {
                    if (yValue >= -1 * xValue - rValue)
                        hitResult = true;
                }

            }

        }

        point.setHitResult(hitResult);
        point.setExecutionTime(System.nanoTime() - start);
        if (pointService.addPoint(point, pointForm.getUsername(), pointForm.getPassword()))
                return "{\"result\":\"success\"}";
        else return "{\"result\":\"failure\"}";
    }

    @PostMapping("/deletePoints")
    public String deletePoints(@RequestBody UserForm userForm){
        if (pointService.deletePoints(userForm.getUsername(), userForm.getPassword()))
            return "{\"result\":\"success\"}";
        else return "{\"result\":\"failure\"}";
    }
}

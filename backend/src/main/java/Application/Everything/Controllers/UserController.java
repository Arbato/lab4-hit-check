package Application.Everything.Controllers;

import Application.Everything.Entities.User;
import Application.Everything.Forms.UserForm;
import Application.Everything.Services.UserService;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/users")
public class UserController {

    @Autowired
    private UserService userService;

    @GetMapping("/getUsers")
    public String getUsers(){
        ObjectMapper objectMapper = new ObjectMapper();
        List<String> userList = new ArrayList<>();
        userService.getUsers().forEach((user) -> userList.add(user.getUsername()));
        try {
            return objectMapper.writeValueAsString(userList);
        } catch (JsonProcessingException e) {
            return "{\"result\":\"failed\"}";
        }
    }

    @PostMapping("/checkUser")
    public String checkUser(@RequestBody UserForm form){
        User user = new User();
        user.setUsername(form.getUsername());
        user.setPassword(form.getPassword());
        if (userService.checkUser(user)) return "{\"result\":\"success\"}";
        else return "{\"result\":\"failure\"}";
    }

    @PostMapping("/addUser")
    public String addUser(@RequestBody UserForm form){
        User user = new User();
        user.setPassword(form.getPassword());
        user.setUsername(form.getUsername());
        if (userService.addUser(user)) return "{\"result\":\"success\"}";
        else return "\"result\":\"failure\"";
    }
}

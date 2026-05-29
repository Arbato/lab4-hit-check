package Application.Everything.Controllers;

import Application.Everything.Forms.UserForm;
import Application.Everything.Services.UserService;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;

@RestController
@RequestMapping("/users")
public class UserController {

    @Autowired
    private UserService userService;

    @GetMapping("/getUsers")
    public String getUsers() {
        ObjectMapper objectMapper = new ObjectMapper();
        List<String> userList = new ArrayList<>();
        userService.getUsers().forEach((user) -> userList.add(user.getUsername()));
        try {
            return objectMapper.writeValueAsString(userList);
        } catch (JsonProcessingException e) {
            return "{\"result\":\"failure\"}";
        }
    }

    @PostMapping("/checkUser")
    public String checkUser(@Valid @RequestBody UserForm form) {
        if (userService.checkUser(form.getUsername(), form.getPassword())) {
            return "{\"result\":\"success\"}";
        }
        return "{\"result\":\"failure\"}";
    }

    @PostMapping("/addUser")
    public String addUser(@Valid @RequestBody UserForm form) {
        if (userService.addUser(form.getUsername(), form.getPassword())) {
            return "{\"result\":\"success\"}";
        }
        return "{\"result\":\"failure\"}";
    }
}

package lucabarezzani.bandmanagementbe.controllers;

import org.springframework.web.bind.annotation.RestController;

import lucabarezzani.bandmanagementbe.services.UserService;
import lucabarezzani.bandmanagementbe.utils.payloads.responses.UserPayload;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;



@RestController 
@RequestMapping("/api/users")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping(produces = MediaType.APPLICATION_JSON_VALUE)
    public List<UserPayload> getUsers(
        @RequestParam String role,
        @RequestParam String instrumentId,
        @RequestParam String active,
        @RequestParam String q
    ) {
        if (role == null && instrumentId == null && active == null && q == null)
            return userService.getAllUsers();

        return null;
    }
    
    @PostMapping(produces = MediaType.APPLICATION_JSON_VALUE)
    @ResponseStatus(HttpStatus.CREATED)
    public UserPayload postMethodName(@RequestBody UserPayload user) {
        return userService.save(user);
    }
}

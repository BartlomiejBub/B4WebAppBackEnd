package com.example.apkabazadanych2.user;

import com.example.apkabazadanych2.security.AuthenticationService;
import lombok.AllArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@CrossOrigin(origins = "*")
@RestController
@RequestMapping(path = "api/v1/user")

public class UserController {

    private final UserService userService;
    private final AuthenticationService authenticationService;

    @Autowired
    public UserController(UserService userService, AuthenticationService authenticationService){
        this.userService = userService;
        this.authenticationService = authenticationService;
    }

    @GetMapping
    public List<User> getUsers(){
        return userService.getUsers();
    }

    @PostMapping
    public void registerNewUser(@RequestBody User user){
        userService.addNewUser(user);
    }

    @DeleteMapping(path = "/{userId}")
    public void deleteUser(@PathVariable("userId") Long userId){
        userService.deleteUser(userId);
    }

    @PutMapping
    public void updateUser(@RequestBody User user){
        userService.updateUser(user);
    }

    @GetMapping(path = "/{userLogin}")
    public Optional<User> getUser(@PathVariable("userLogin") String userLogin){return userService.getUser(userLogin);}

    // "me" = the user from the JWT token, so nobody can read or change someone else's goals
    @GetMapping(path = "/me/goals")
    public UserGoals getGoals(@AuthenticationPrincipal User user){
        return userService.getGoals(user.ID_User);
    }

    @PutMapping(path = "/me/goals")
    public UserGoals updateGoals(@AuthenticationPrincipal User user, @RequestBody UserGoals goals){
        return userService.updateGoals(user.ID_User, goals);
    }

    @PostMapping(path = "/login/try")
    public LoginResponse loginUser(@RequestBody LoginRequest loginRequest){return authenticationService.loginUser(loginRequest.login, loginRequest.password);}
}
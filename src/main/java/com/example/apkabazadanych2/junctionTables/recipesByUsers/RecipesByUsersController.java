package com.example.apkabazadanych2.junctionTables.recipesByUsers;

import com.example.apkabazadanych2.junctionTables.productsByUsers.ProductByUserAddRequest;
import com.example.apkabazadanych2.junctionTables.productsByUsers.ProductsByUsersResponse;
import com.example.apkabazadanych2.junctionTables.productsByUsers.ProductsByUsersService;
import com.example.apkabazadanych2.user.User;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@CrossOrigin(origins = "*")
@RestController
@RequestMapping(path = "api/v1/recipesByUser")
public class RecipesByUsersController {

    private final RecipesByUsersService recipesByUsersService;

    @Autowired
    public RecipesByUsersController(RecipesByUsersService recipesByUsersService){
        this.recipesByUsersService = recipesByUsersService;
    }

    @GetMapping(path="/{date}")
    public List<ProductsByUsersResponse> getProductsByUsers(@PathVariable("date") LocalDate date, @AuthenticationPrincipal User user){
        return recipesByUsersService.findByUserAndDate(user.ID_User, date);
    }

    @PostMapping(path="add")
    public void addNewRecipeByUser(@RequestBody ProductByUserAddRequest productByUserAddRequest, @AuthenticationPrincipal User user){
        // the entry always belongs to the logged-in user, whatever userID the client sent
        productByUserAddRequest.userID = user.ID_User;
        recipesByUsersService.addNewRecipeByUsers(productByUserAddRequest);
    }

    @DeleteMapping(path = "/{id}")
    public void deleteRecipeByUser(@PathVariable("id") Long id){
        recipesByUsersService.deleteRecipeByUsers(id);
    }

}

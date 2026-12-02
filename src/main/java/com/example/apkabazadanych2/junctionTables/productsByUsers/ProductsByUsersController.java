package com.example.apkabazadanych2.junctionTables.productsByUsers;

import com.example.apkabazadanych2.user.User;
import lombok.AllArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@CrossOrigin(origins = "*")
@RestController
@RequestMapping(path = "api/v1/productsByUser")
public class ProductsByUsersController {

    private final ProductsByUsersService productsByUsersService;

    @Autowired
    public ProductsByUsersController(ProductsByUsersService productsByUsersService){
        this.productsByUsersService = productsByUsersService;
    }

    @GetMapping(path="/{date}")
    public List<ProductsByUsersResponse> getProductsByUsers(@PathVariable("date") LocalDate date, @AuthenticationPrincipal User user){
        return productsByUsersService.findByUserAndDate(user.ID_User, date);
    }

    @PostMapping(path="add")
    public void addNewProduct(@RequestBody ProductByUserAddRequest productByUserAddRequest, @AuthenticationPrincipal User user){
        // the entry always belongs to the logged-in user, whatever userID the client sent
        productByUserAddRequest.userID = user.ID_User;
        productsByUsersService.addNewProductByUsers(productByUserAddRequest);
    }

    @DeleteMapping(path = "/{id}")
    public void deleteProduct(@PathVariable("id") Long id){
        productsByUsersService.deleteProductByUsers(id);
    }

}
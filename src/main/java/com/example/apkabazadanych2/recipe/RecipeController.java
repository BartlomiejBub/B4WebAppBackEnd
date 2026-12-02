package com.example.apkabazadanych2.recipe;

import com.example.apkabazadanych2.junctionTables.recipe.RecipeProductList;
import com.example.apkabazadanych2.junctionTables.recipe.RecipeProductListRepository;
import com.example.apkabazadanych2.junctionTables.recipe.RecipeProductListService;
import com.example.apkabazadanych2.product.Product;
import com.example.apkabazadanych2.product.ProductService;
import com.example.apkabazadanych2.user.User;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@CrossOrigin(origins = "*")
@RestController
@RequestMapping(path = "api/v1/recipe")
public class RecipeController {

    private final RecipeProductListService recipeProductListService;
    private final RecipeService recipeService;
    private final RecipeRepository recipeRepository;

    @Autowired
    public RecipeController(RecipeProductListService recipeProductListService, RecipeService recipeService, RecipeRepository recipeRepository){
        this.recipeProductListService = recipeProductListService;
        this.recipeService = recipeService;
        this.recipeRepository = recipeRepository;
    }


    @GetMapping
    public List<Recipe> getRecipes(){
        return recipeService.getRecipes();
    }

    @GetMapping(path = "/withProducts")
    public List<RecipeWithProductsResponse> getRecipesWithProducts(){
        return recipeService.getRecipesWithProducts();
    }

    @GetMapping(path = "/getProductsFromRecipe/{recipeID}")
    public List<Product> getProductsFromRecipe(@PathVariable("recipeID") Long recipeID){
        return recipeProductListService.getRecipeProductList(recipeID);
    }

    @GetMapping(path = "/getProductsWeightsFromRecipe/{recipeID}")
    public List<Long> getProductsWeightsFromRecipe(@PathVariable("recipeID") Long recipeID){
        return recipeProductListService.getRecipeProductWeightList(recipeID);
    }

    @PostMapping
    public Recipe addNewRecipe(@RequestBody RecipeAddRequest recipeAddRequest, @AuthenticationPrincipal User user){
        Recipe addedRecipe =  recipeService.addRecipe(recipeAddRequest.recipe, user.ID_User);
        recipeProductListService.addRecipeProductList(recipeAddRequest.productIDs, addedRecipe.ID_Recipe, recipeAddRequest.weights);
        return recipeAddRequest.recipe;
    }

    @DeleteMapping(path = "/{recipeID}")
    public void deleteRecipe(@PathVariable("recipeID") Long recipeID){
        recipeService.deleteRecipe(recipeID);
    }

}

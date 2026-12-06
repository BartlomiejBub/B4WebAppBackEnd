package com.example.apkabazadanych2.junctionTables.productsByUsers;

import com.example.apkabazadanych2.product.Product;
import com.example.apkabazadanych2.product.ProductRepository;
import com.example.apkabazadanych2.user.User;
import com.example.apkabazadanych2.user.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ProductsByUsersServiceTest {

    @Mock
    private ProductsByUsersRepository productsByUsersRepository;
    @Mock
    private UserRepository userRepository;
    @Mock
    private ProductRepository productRepository;

    @InjectMocks
    private ProductsByUsersService productsByUsersService;

    @Test
    void checkingMacrosCalculation() {
        LocalDate date = LocalDate.of(2026, 12, 6);
        User user = new User();
        Product product = new Product(null, "Product", 200.0, 10.0, 5.0, 30.0, 100L, "123123123", user);
        ProductsByUsers productsByUsers = new ProductsByUsers(null, user, product, date, 150L, 1L);

        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(productsByUsersRepository.findByUserAndDate(user,date)).thenReturn( List.of(productsByUsers));

        List<ProductsByUsersResponse> actualList = productsByUsersService.findByUserAndDate(1L, date);
        Double actual = actualList.getFirst().caloriesCalculated;


        assertEquals(300.0 , actual);
    }

    @Test
    void addNewProductByUsers() {
    }
}
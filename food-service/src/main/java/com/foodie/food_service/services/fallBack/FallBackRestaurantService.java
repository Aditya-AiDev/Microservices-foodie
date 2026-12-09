package com.foodie.food_service.services.fallBack;

import java.util.Collection;
import java.util.Collections;
import java.util.List;

import org.springframework.stereotype.Component;

import com.foodie.food_service.dto.RestaurantDto;
import com.foodie.food_service.services.externalFeignCleint.RestaurantService;

@Component
public class FallBackRestaurantService implements RestaurantService {

    @Override
    public RestaurantDto getById(String restaurantId) {
        System.out.println("FallBack Executed");
        return null;
    }

    @Override
    public List<RestaurantDto> getAll() {
        System.out.println("FallBack Executed");
        return Collections.emptyList();
    }

    @Override
    public RestaurantDto create(RestaurantDto restaurantDto) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'create'");
    }

    @Override
    public void delete(String restaurantId) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'delete'");
    }

}

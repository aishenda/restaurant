package com.restaurant.service;

import com.restaurant.entity.Merchant;

public interface MerchantService {
    String login(String username, String password);
    void logout(String token);
    Merchant getById(Long id);
}

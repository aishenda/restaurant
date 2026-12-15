package com.restaurant.controller;

import com.restaurant.common.Result;
import com.restaurant.dto.AdminLoginDTO;
import com.restaurant.service.MerchantService;
import com.restaurant.util.TokenUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.LinkedHashMap;
import java.util.Map;

@RestController
@RequestMapping("/merchant")
@RequiredArgsConstructor
public class MerchantController {

    private final MerchantService merchantService;
    private final TokenUtil tokenUtil;

    @PostMapping("/login")
    public Result<Map<String, Object>> login(@Valid @RequestBody AdminLoginDTO dto) {
        String token = merchantService.login(dto.getUsername(), dto.getPassword());
        Long merchantId = tokenUtil.getMerchantIdFromToken(token);
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("token", token);
        data.put("merchantId", merchantId);
        com.restaurant.entity.Merchant m = merchantService.getById(merchantId);
        if (m != null) data.put("name", m.getName());
        return Result.success(data);
    }

    @PostMapping("/logout")
    public Result<Void> logout(@RequestHeader(value = "merchant-token", required = false) String token) {
        tokenUtil.removeMerchantToken(token);
        return Result.success();
    }
}

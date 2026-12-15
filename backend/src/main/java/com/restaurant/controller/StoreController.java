package com.restaurant.controller;

import com.restaurant.common.Result;
import com.restaurant.entity.Store;
import com.restaurant.service.StoreService;
import com.restaurant.vo.StoreVO;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/store")
@RequiredArgsConstructor
public class StoreController {

    private final StoreService storeService;

    @GetMapping("/list")
    public Result<List<StoreVO>> list() {
        return Result.success(storeService.listAll());
    }

    @GetMapping("/detail")
    public Result<StoreVO> detail(@RequestParam Long id) {
        return Result.success(storeService.getById(id));
    }

    /** 管理后台：门店列表（admin-token 鉴权，返回所有） */
    @GetMapping("/admin/list")
    public Result<List<StoreVO>> adminList() {
        Long staffStoreId = com.restaurant.config.interceptor.AdminContext.getStoreId();
        if (staffStoreId != null) {
            // 员工只能看到自己的门店
            return Result.success(java.util.Collections.singletonList(storeService.getById(staffStoreId)));
        }
        Long merchantId = com.restaurant.config.interceptor.AdminContext.getMerchantId();
        if (merchantId != null) {
            return Result.success(storeService.listByMerchant(merchantId));
        }
        return Result.success(storeService.listAll());
    }

    /** 管理后台：保存门店 */
    @PostMapping("/admin/save")
    public Result<Void> adminSave(@RequestBody Store store) {
        if (store.getId() == null && store.getMerchantId() == null) {
            store.setMerchantId(1L); // 默认商户
        }
        storeService.save(store);
        return Result.success();
    }

    /** 管理后台：删除门店 */
    @DeleteMapping("/admin/delete")
    public Result<Void> adminDelete(@RequestParam Long id) {
        storeService.delete(id);
        return Result.success();
    }
}

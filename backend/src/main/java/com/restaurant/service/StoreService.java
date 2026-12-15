package com.restaurant.service;

import com.restaurant.entity.Store;
import com.restaurant.vo.StoreVO;

import java.util.List;

public interface StoreService {
    List<StoreVO> listAll();
    List<StoreVO> listByMerchant(Long merchantId);
    StoreVO getById(Long id);
    Store getEntity(Long id);
    void save(Store store);
    void delete(Long id);
    void updateStatus(Long id, Integer status);
}

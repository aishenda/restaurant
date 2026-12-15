package com.restaurant.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.restaurant.common.BizException;
import com.restaurant.common.PageResult;
import com.restaurant.common.ResultCode;
import com.restaurant.entity.Store;
import com.restaurant.mapper.StoreMapper;
import com.restaurant.service.StoreService;
import com.restaurant.vo.StoreVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 门店服务实现
 */
@Service
@RequiredArgsConstructor
public class StoreServiceImpl implements StoreService {

    private final StoreMapper storeMapper;

    @Override
    public List<StoreVO> listAll() {
        return storeMapper.selectList(new LambdaQueryWrapper<Store>()
                        .eq(Store::getStatus, 1)
                        .orderByDesc(Store::getSort))
                .stream().map(this::toVO).collect(Collectors.toList());
    }

    @Override
    public List<StoreVO> listByMerchant(Long merchantId) {
        return storeMapper.selectList(new LambdaQueryWrapper<Store>()
                        .eq(Store::getMerchantId, merchantId)
                        .orderByDesc(Store::getSort))
                .stream().map(this::toVO).collect(Collectors.toList());
    }

    @Override
    public StoreVO getById(Long id) {
        Store store = storeMapper.selectById(id);
        if (store == null) {
            throw new BizException(ResultCode.NOT_FOUND, "门店不存在");
        }
        return toVO(store);
    }

    @Override
    public Store getEntity(Long id) {
        return storeMapper.selectById(id);
    }

    @Override
    @Transactional
    public void save(Store store) {
        if (store.getId() == null) {
            storeMapper.insert(store);
        } else {
            storeMapper.updateById(store);
        }
    }

    @Override
    @Transactional
    public void delete(Long id) {
        storeMapper.deleteById(id);
    }

    @Override
    @Transactional
    public void updateStatus(Long id, Integer status) {
        Store store = new Store();
        store.setId(id);
        store.setStatus(status);
        storeMapper.updateById(store);
    }

    private StoreVO toVO(Store s) {
        StoreVO vo = new StoreVO();
        vo.setId(s.getId());
        vo.setMerchantId(s.getMerchantId());
        vo.setName(s.getName());
        vo.setPhone(s.getPhone());
        vo.setAddress(s.getAddress());
        vo.setLat(s.getLat());
        vo.setLng(s.getLng());
        vo.setBusinessHours(s.getBusinessHours());
        vo.setNotice(s.getNotice());
        vo.setLogo(s.getLogo());
        vo.setStatus(s.getStatus());
        return vo;
    }
}

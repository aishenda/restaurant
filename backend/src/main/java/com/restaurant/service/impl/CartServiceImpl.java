package com.restaurant.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.restaurant.common.BizException;
import com.restaurant.common.ResultCode;
import com.restaurant.dto.CartAddDTO;
import com.restaurant.entity.CartItem;
import com.restaurant.entity.Dish;
import com.restaurant.entity.DishSpec;
import com.restaurant.mapper.CartItemMapper;
import com.restaurant.mapper.DishMapper;
import com.restaurant.mapper.DishSpecMapper;
import com.restaurant.service.CartService;
import com.restaurant.vo.CartItemVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 购物车服务实现
 */
@Service
@RequiredArgsConstructor
public class CartServiceImpl implements CartService {

    private final CartItemMapper cartItemMapper;
    private final DishMapper dishMapper;
    private final DishSpecMapper dishSpecMapper;

    @Override
    @Transactional
    public void add(Long userId, CartAddDTO dto) {
        Dish dish = dishMapper.selectById(dto.getDishId());
        if (dish == null || dish.getStatus() != 1) {
            throw new BizException(ResultCode.DISH_OFF_SHELF);
        }
        // 规格校验
        if (dto.getSpecId() != null) {
            DishSpec spec = dishSpecMapper.selectById(dto.getSpecId());
            if (spec == null || !spec.getDishId().equals(dish.getId())) {
                throw new BizException(ResultCode.PARAM_ERROR, "规格不存在");
            }
        }

        // 是否已存在同菜品+同规格
        CartItem exist = cartItemMapper.selectOne(new LambdaQueryWrapper<CartItem>()
                .eq(CartItem::getUserId, userId)
                .eq(CartItem::getDishId, dto.getDishId())
                .eq(dto.getSpecId() != null, CartItem::getSpecId, dto.getSpecId())
                .isNull(dto.getSpecId() == null, CartItem::getSpecId));
        if (exist != null) {
            exist.setQuantity(exist.getQuantity() + dto.getQuantity());
            cartItemMapper.updateById(exist);
        } else {
            CartItem item = new CartItem();
            item.setUserId(userId);
            item.setDishId(dto.getDishId());
            item.setSpecId(dto.getSpecId());
            item.setQuantity(dto.getQuantity());
            cartItemMapper.insert(item);
        }
    }

    @Override
    @Transactional
    public void update(Long userId, Long cartItemId, Integer quantity) {
        CartItem item = cartItemMapper.selectById(cartItemId);
        if (item == null || !item.getUserId().equals(userId)) {
            throw new BizException(ResultCode.NOT_FOUND, "购物车记录不存在");
        }
        if (quantity <= 0) {
            cartItemMapper.deleteById(cartItemId);
        } else {
            item.setQuantity(quantity);
            cartItemMapper.updateById(item);
        }
    }

    @Override
    @Transactional
    public void delete(Long userId, Long cartItemId) {
        CartItem item = cartItemMapper.selectById(cartItemId);
        if (item == null || !item.getUserId().equals(userId)) {
            throw new BizException(ResultCode.NOT_FOUND, "购物车记录不存在");
        }
        cartItemMapper.deleteById(cartItemId);
    }

    @Override
    @Transactional
    public void clear(Long userId) {
        cartItemMapper.delete(new LambdaQueryWrapper<CartItem>().eq(CartItem::getUserId, userId));
    }

    @Override
    public List<CartItemVO> list(Long userId) {
        List<CartItem> items = cartItemMapper.selectList(new LambdaQueryWrapper<CartItem>()
                .eq(CartItem::getUserId, userId)
                .orderByDesc(CartItem::getUpdateTime));
        if (items.isEmpty()) {
            return Collections.emptyList();
        }

        List<Long> dishIds = items.stream().map(CartItem::getDishId).distinct().collect(Collectors.toList());
        Map<Long, Dish> dishMap = dishMapper.selectBatchIds(dishIds).stream()
                .collect(Collectors.toMap(Dish::getId, d -> d));

        List<Long> specIds = items.stream().map(CartItem::getSpecId)
                .filter(java.util.Objects::nonNull).distinct().collect(Collectors.toList());
        Map<Long, DishSpec> specMap = specIds.isEmpty() ? Collections.emptyMap()
                : dishSpecMapper.selectBatchIds(specIds).stream()
                .collect(Collectors.toMap(DishSpec::getId, s -> s));

        return items.stream().map(item -> {
            CartItemVO vo = new CartItemVO();
            vo.setId(item.getId());
            vo.setDishId(item.getDishId());
            vo.setSpecId(item.getSpecId());
            vo.setQuantity(item.getQuantity());

            Dish dish = dishMap.get(item.getDishId());
            if (dish != null) {
                vo.setDishName(dish.getName());
                vo.setImage(dish.getImage());
            }
            BigDecimal price = dish != null ? dish.getPrice() : BigDecimal.ZERO;
            String specName = "";
            if (item.getSpecId() != null) {
                DishSpec spec = specMap.get(item.getSpecId());
                if (spec != null) {
                    price = spec.getPrice();
                    specName = spec.getName();
                }
            }
            vo.setSpecName(specName);
            vo.setPrice(price);
            vo.setSubtotal(price.multiply(BigDecimal.valueOf(item.getQuantity())));
            return vo;
        }).collect(Collectors.toList());
    }
}

package com.restaurant.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.restaurant.common.BizException;
import com.restaurant.common.ResultCode;
import com.restaurant.entity.Category;
import com.restaurant.entity.Dish;
import com.restaurant.entity.DishSpec;
import com.restaurant.mapper.CategoryMapper;
import com.restaurant.mapper.DishMapper;
import com.restaurant.mapper.DishSpecMapper;
import com.restaurant.config.interceptor.StoreContext;
import com.restaurant.service.DishService;
import com.restaurant.vo.DishVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 菜品服务实现
 */
@Service
@RequiredArgsConstructor
public class DishServiceImpl implements DishService {

    private final DishMapper dishMapper;
    private final DishSpecMapper dishSpecMapper;
    private final CategoryMapper categoryMapper;

    @Override
    public List<DishVO> listByCategory(Long categoryId) {
        Long storeId = StoreContext.getStoreId();
        LambdaQueryWrapper<Dish> wrapper = new LambdaQueryWrapper<Dish>()
                .eq(Dish::getStatus, 1)
                .eq(storeId != null, Dish::getStoreId, storeId)
                .eq(categoryId != null, Dish::getCategoryId, categoryId)
                .orderByDesc(Dish::getSort)
                .orderByDesc(Dish::getSales);
        List<Dish> dishes = dishMapper.selectList(wrapper);
        return fillSpecs(dishes);
    }

    @Override
    public List<DishVO> listRecommend() {
        Long storeId = StoreContext.getStoreId();
        List<Dish> dishes = dishMapper.selectList(new LambdaQueryWrapper<Dish>()
                .eq(Dish::getStatus, 1)
                .eq(storeId != null, Dish::getStoreId, storeId)
                .eq(Dish::getIsRecommend, 1)
                .orderByDesc(Dish::getSort)
                .last("limit 6"));
        return fillSpecs(dishes);
    }

    @Override
    public DishVO getDetail(Long dishId) {
        Dish dish = dishMapper.selectById(dishId);
        if (dish == null || dish.getStatus() != 1) {
            throw new BizException(ResultCode.DISH_OFF_SHELF);
        }
        return toVO(dish);
    }

    /**
     * 批量填充规格与分类名
     */
    private List<DishVO> fillSpecs(List<Dish> dishes) {
        if (dishes == null || dishes.isEmpty()) {
            return Collections.emptyList();
        }
        // 收集 dishId
        List<Long> dishIds = dishes.stream().map(Dish::getId).collect(Collectors.toList());
        List<DishSpec> specs = dishSpecMapper.selectList(
                new LambdaQueryWrapper<DishSpec>().in(DishSpec::getDishId, dishIds));
        Map<Long, List<DishSpec>> specMap = specs.stream()
                .collect(Collectors.groupingBy(DishSpec::getDishId));

        // 分类名
        List<Long> catIds = dishes.stream().map(Dish::getCategoryId).distinct().collect(Collectors.toList());
        List<Category> categories = categoryMapper.selectBatchIds(catIds);
        Map<Long, String> catNameMap = categories.stream()
                .collect(Collectors.toMap(Category::getId, Category::getName));

        return dishes.stream().map(dish -> {
            DishVO vo = toVO(dish);
            vo.setCategoryName(catNameMap.getOrDefault(dish.getCategoryId(), ""));
            vo.setSpecs(specMap.getOrDefault(dish.getId(), Collections.emptyList()).stream()
                    .map(s -> {
                        DishVO.SpecVO sVo = new DishVO.SpecVO();
                        sVo.setId(s.getId());
                        sVo.setName(s.getName());
                        sVo.setPrice(s.getPrice());
                        return sVo;
                    }).collect(Collectors.toList()));
            return vo;
        }).collect(Collectors.toList());
    }

    private DishVO toVO(Dish dish) {
        DishVO vo = new DishVO();
        vo.setId(dish.getId());
        vo.setCategoryId(dish.getCategoryId());
        vo.setName(dish.getName());
        vo.setDescription(dish.getDescription());
        vo.setImage(dish.getImage());
        vo.setPrice(dish.getPrice());
        vo.setSales(dish.getSales());
        vo.setIsRecommend(dish.getIsRecommend());
        return vo;
    }
}

package com.restaurant.service;

import java.util.List;
import java.util.Map;

/**
 * 分类服务接口
 */
public interface CategoryService {

    /**
     * 查询启用中的分类列表
     */
    List<Map<String, Object>> list();
}

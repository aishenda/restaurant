package com.restaurant.util;

import cn.hutool.http.HttpUtil;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import com.restaurant.common.BizException;
import com.restaurant.common.ResultCode;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/**
 * 微信小程序登录工具（code2session）
 * 支持多商户：可传入指定商户的 AppID/AppSecret
 */
@Slf4j
@Component
public class WxAuthUtil {

    @Value("${restaurant.wx.app-id}")
    private String defaultAppId;

    @Value("${restaurant.wx.app-secret}")
    private String defaultAppSecret;

    private static final String CODE2SESSION_URL =
            "https://api.weixin.qq.com/sns/jscode2session?appid=%s&secret=%s&js_code=%s&grant_type=authorization_code";

    /**
     * 使用默认（全局）AppID 登录
     */
    public String code2Session(String code) {
        return code2Session(code, defaultAppId, defaultAppSecret);
    }

    /**
     * 使用指定商户的 AppID 登录
     */
    public String code2Session(String code, String appId, String appSecret) {
        if (appId == null || appId.isEmpty()) {
            appId = defaultAppId;
            appSecret = defaultAppSecret;
        }
        String url = String.format(CODE2SESSION_URL, appId, appSecret, code);
        try {
            String body = HttpUtil.get(url);
            JSONObject json = JSONUtil.parseObj(body);
            if (json.containsKey("openid")) {
                return json.getStr("openid");
            }
            log.error("微信登录失败: {}", body);
            throw new BizException(ResultCode.LOGIN_FAILED, "微信登录失败：" + json.getStr("errmsg"));
        } catch (BizException e) {
            throw e;
        } catch (Exception e) {
            log.error("微信登录请求异常", e);
            throw new BizException(ResultCode.LOGIN_FAILED, "微信登录异常");
        }
    }
}

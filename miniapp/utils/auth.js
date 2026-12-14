/**
 * 登录鉴权工具
 */
const { postSilent, post } = require('./request');

/**
 * 是否已登录
 */
function checkLogin() {
  return !!wx.getStorageSync('token');
}

/**
 * 静默登录：wx.login -> 后端 code2session -> token
 * 使用静默请求，不弹 loading/toast、不跳转登录页
 */
function silentLogin() {
  return new Promise((resolve, reject) => {
    wx.login({
      success(res) {
        if (!res.code) {
          reject(new Error('登录失败'));
          return;
        }
        postSilent('/user/login', { code: res.code })
          .then(data => {
            wx.setStorageSync('token', data.token);
            wx.setStorageSync('userInfo', data);
            try {
              const app = getApp();
              if (app && app.globalData) {
                app.globalData.token = data.token;
                app.globalData.userInfo = data;
              }
            } catch (e) {}
            resolve(data);
          })
          .catch(reject);
      },
      fail: reject
    });
  });
}

/**
 * 确保已登录，否则跳转登录页
 */
function ensureLogin() {
  return new Promise((resolve, reject) => {
    if (checkLogin()) {
      resolve(wx.getStorageSync('userInfo'));
      return;
    }
    silentLogin()
      .then(resolve)
      .catch(() => {
        try {
          wx.navigateTo({ url: '/pages/login/login' });
        } catch (e) {}
        reject(new Error('未登录'));
      });
  });
}

/**
 * 退出登录
 */
function logout() {
  return post('/user/logout').catch(() => {}).then(() => {
    wx.removeStorageSync('token');
    wx.removeStorageSync('userInfo');
    try {
      const app = getApp();
      if (app && app.globalData) {
        app.globalData.token = '';
        app.globalData.userInfo = null;
      }
    } catch (e) {}
  });
}

module.exports = { checkLogin, silentLogin, ensureLogin, logout };

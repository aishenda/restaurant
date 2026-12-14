// app.js
const { checkLogin, silentLogin } = require('./utils/auth');

App({
  globalData: {
    userInfo: null,
    token: '',
    statusBarHeight: 0,
    navBarHeight: 44,
    storeInfo: null,
    cartCount: 0
  },

  onLaunch() {
    // 系统信息（兼容不同基础库版本）
    try {
      const sys = wx.getSystemInfoSync();
      this.globalData.statusBarHeight = (sys && sys.statusBarHeight) || 20;
    } catch (e) {
      this.globalData.statusBarHeight = 20;
    }

    // token
    this.globalData.token = wx.getStorageSync('token') || '';

    // 静默登录
    if (checkLogin()) {
      this.refreshUserInfo();
    } else {
      silentLogin().then(() => {
        this.refreshUserInfo();
      }).catch(() => {});
    }
  },

  refreshUserInfo() {
    const { get } = require('./utils/request');
    get('/user/info').then(res => {
      this.globalData.userInfo = res;
    }).catch(() => {});
  },

  setToken(token) {
    this.globalData.token = token;
    wx.setStorageSync('token', token);
  },

  clearToken() {
    this.globalData.token = '';
    this.globalData.userInfo = null;
    wx.removeStorageSync('token');
    wx.removeStorageSync('userInfo');
  }
});

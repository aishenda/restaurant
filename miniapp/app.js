// app.js
const { checkLogin, silentLogin } = require('./utils/auth');

App({
  globalData: {
    userInfo: null,
    token: '',
    statusBarHeight: 0,
    navBarHeight: 44,
    storeInfo: null,
    storeId: null,
    storeName: '',
    cartCount: 0
  },

  setStore(store) {
    this.globalData.storeId = store.id;
    this.globalData.storeName = store.name;
    wx.setStorageSync('storeId', store.id);
    wx.setStorageSync('storeName', store.name);
  },

  onLaunch() {
    // 系统信息（兼容不同基础库版本）
    try {
      const sys = wx.getSystemInfoSync();
      this.globalData.statusBarHeight = (sys && sys.statusBarHeight) || 20;
    } catch (e) {
      this.globalData.statusBarHeight = 20;
    }

    // token & store
    this.globalData.token = wx.getStorageSync('token') || '';
    this.globalData.storeId = wx.getStorageSync('storeId') || null;
    this.globalData.storeName = wx.getStorageSync('storeName') || '';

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

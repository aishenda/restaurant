const { get } = require('../../utils/request');
const { checkLogin, silentLogin, logout } = require('../../utils/auth');

Page({
  data: {
    userInfo: null,
    storeInfo: {},
    hasLogin: false
  },

  onShow() {
    this.setData({ hasLogin: checkLogin() });
    if (checkLogin()) {
      this.loadUserInfo();
    }
    this.loadStoreInfo();
  },

  async loadUserInfo() {
    try {
      const info = await get('/user/info');
      this.setData({ userInfo: info });
    } catch (e) {}
  },

  async loadStoreInfo() {
    try {
      const info = await get('/config/store');
      this.setData({ storeInfo: info });
    } catch (e) {}
  },

  onLogin() {
    if (this.data.hasLogin) return;
    wx.navigateTo({ url: '/pages/login/login' });
  },

  goOrders(e) {
    const status = e.currentTarget.dataset.status;
    if (!checkLogin()) {
      return wx.navigateTo({ url: '/pages/login/login' });
    }
    wx.navigateTo({
      url: `/pages/order-list/order-list?status=${status === undefined ? 'null' : status}`
    });
  },

  goReservations() {
    wx.switchTab({ url: '/pages/reservation/reservation' });
  },

  goCart() {
    if (!checkLogin()) {
      return wx.navigateTo({ url: '/pages/login/login' });
    }
    wx.navigateTo({ url: '/pages/cart/cart' });
  },

  goStoreList() {
    wx.navigateTo({ url: '/pages/store/store' });
  },

  callStore() {
    const phone = this.data.storeInfo.storePhone;
    if (phone) {
      wx.makePhoneCall({ phoneNumber: phone });
    }
  },

  openMap() {
    const info = this.data.storeInfo;
    if (!info || !info.storeLat) {
      if (info && info.storeAddress) {
        wx.setClipboardData({ data: info.storeAddress });
      }
      return;
    }
    wx.openLocation({
      latitude: Number(info.storeLat),
      longitude: Number(info.storeLng),
      name: info.storeName || '悦味轩',
      address: info.storeAddress || '',
      scale: 16
    });
  },

  onLogout() {
    wx.showModal({
      title: '退出登录',
      content: '确定退出当前账号吗？',
      confirmColor: '#E5553D',
      success: (res) => {
        if (res.confirm) {
          logout().then(() => {
            this.setData({ userInfo: null, hasLogin: false });
            wx.showToast({ title: '已退出', icon: 'none' });
          });
        }
      }
    });
  }
});

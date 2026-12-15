const { get } = require('../../utils/request');
const { checkLogin, silentLogin } = require('../../utils/auth');

Page({
  data: {
    banners: [],
    storeInfo: {},
    recommendDishes: [],
    loading: true,
    loaded: false,
    storeName: ''
  },

  onLoad() {
    console.log('[index] onLoad');
    const app = getApp();
    if (!app.globalData.storeId) {
      wx.navigateTo({ url: '/pages/store/store' });
      return;
    }
    this.setData({ storeName: app.globalData.storeName || '' });
    this.init();
  },

  onShow() {
    const app = getApp();
    const storeName = app.globalData.storeName || '';
    if (this.data.storeName !== storeName) {
      this.setData({ storeName: storeName, loaded: false });
    }
    if (app.globalData.storeId && !this.data.loaded) {
      this.init();
    }
  },

  onPullDownRefresh() {
    this.init().then(() => wx.stopPullDownRefresh());
  },

  async init() {
    console.log('[index] init start');
    this.setData({ loading: true });
    try {
      const [banners, storeInfo, recommend] = await Promise.all([
        get('/banner/list').catch(e => { console.log('[index] banner fail', e); return []; }),
        get('/config/store').catch(e => { console.log('[index] store fail', e); return {}; }),
        get('/dish/recommend').catch(e => { console.log('[index] dish fail', e); return []; })
      ]);
      console.log('[index] data loaded:', banners.length, storeInfo.storeName, recommend.length);
      this.setData({
        banners: banners || [],
        storeInfo: storeInfo || {},
        recommendDishes: recommend || [],
        loading: false,
        loaded: true
      });
    } catch (e) {
      console.log('[index] init error', e);
      this.setData({ loading: false });
    }
  },

  onBannerTap(e) {
    const link = e.currentTarget.dataset.link;
    if (!link) return;
    // TabBar 页面必须用 switchTab
    const tabPages = ['/pages/index/index', '/pages/menu/menu', '/pages/reservation/reservation', '/pages/mine/mine'];
    const isTab = tabPages.some(p => link.indexOf(p) === 0);
    if (isTab) {
      wx.switchTab({ url: link });
    } else if (link.startsWith('/pages')) {
      wx.navigateTo({ url: link });
    }
  },

  onDishAdd(e) {
    this.addCart(e.detail.dish, 1);
  },

  onDishTap(e) {
    wx.switchTab({ url: '/pages/menu/menu' });
  },

  async addCart(dish, quantity) {
    if (!checkLogin()) {
      try {
        await silentLogin();
      } catch (err) {
        return;
      }
    }
    const { post } = require('../../utils/request');
    post('/cart/add', {
      dishId: dish.id,
      specId: null,
      quantity
    }).then(() => {
      wx.showToast({ title: '已加入购物车', icon: 'none' });
    });
  },

  goMenu() {
    wx.switchTab({ url: '/pages/menu/menu' });
  },

  goReservation() {
    wx.switchTab({ url: '/pages/reservation/reservation' });
  },

  goStoreList() {
    wx.navigateTo({ url: '/pages/store/store' });
  },

  goCart() {
    wx.navigateTo({ url: '/pages/cart/cart' });
  },

  openMap() {
    const info = this.data.storeInfo;
    if (!info.storeLat || !info.storeLng) {
      wx.setClipboardData({ data: info.storeAddress || '' });
      wx.showToast({ title: '地址已复制', icon: 'none' });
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

  callStore() {
    const phone = this.data.storeInfo.storePhone;
    if (phone) {
      wx.makePhoneCall({ phoneNumber: phone });
    }
  }
});

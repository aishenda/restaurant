const { get } = require('../../utils/request');

Page({
  data: {
    stores: [],
    currentStore: null,
    loading: true
  },

  onLoad() {
    this.loadStores();
  },

  onPullDownRefresh() {
    this.loadStores().then(() => wx.stopPullDownRefresh());
  },

  async loadStores() {
    try {
      const stores = await get('/store/list');
      this.setData({ stores: stores || [], loading: false });
    } catch (e) {
      this.setData({ loading: false });
    }
  },

  onSelect(e) {
    const store = e.currentTarget.dataset.store;
    const app = getApp();
    const prevStoreId = app.globalData.storeId;
    app.setStore(store);
    if (prevStoreId && prevStoreId !== store.id) {
      // 切换门店，返回上一页并刷新
      wx.navigateBack();
    } else {
      wx.switchTab({ url: '/pages/index/index' });
    }
  }
});

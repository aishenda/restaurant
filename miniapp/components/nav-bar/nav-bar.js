/**
 * 自定义导航栏组件
 */
Component({
  properties: {
    title: { type: String, value: '' },
    back: { type: Boolean, value: true },
    bgColor: { type: String, value: '#FAF7F2' },
    color: { type: String, value: '#2D2A26' }
  },

  data: {
    statusBarHeight: 20
  },

  lifetimes() {
    try {
      const app = getApp();
      const h = (app && app.globalData && app.globalData.statusBarHeight) || 20;
      this.setData({ statusBarHeight: h });
    } catch (e) {
      this.setData({ statusBarHeight: 20 });
    }
  },

  methods: {
    onBack() {
      const pages = getCurrentPages();
      if (pages.length > 1) {
        wx.navigateBack();
      } else {
        wx.switchTab({ url: '/pages/index/index' });
      }
    }
  }
});

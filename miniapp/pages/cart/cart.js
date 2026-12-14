const { get, put, del } = require('../../utils/request');
const { checkLogin } = require('../../utils/auth');

Page({
  data: {
    cartList: [],
    total: '0.00',
    count: 0,
    loading: true
  },

  onShow() {
    if (!checkLogin()) {
      wx.navigateTo({ url: '/pages/login/login' });
      return;
    }
    this.loadCart();
  },

  onPullDownRefresh() {
    this.loadCart().then(() => wx.stopPullDownRefresh());
  },

  async loadCart() {
    this.setData({ loading: true });
    try {
      const list = await get('/cart/list');
      let total = 0, count = 0;
      list.forEach(item => {
        total += item.subtotal;
        count += item.quantity;
      });
      this.setData({
        cartList: list,
        total: total.toFixed(2),
        count,
        loading: false
      });
    } catch (e) {
      this.setData({ loading: false });
    }
  },

  onChange(e) {
    const { value } = e.detail;
    const item = e.currentTarget.dataset.item;
    this.updateItem(item.id, value);
  },

  async updateItem(id, quantity) {
    try {
      await put('/cart/update', { id, quantity });
      this.loadCart();
    } catch (e) {}
  },

  onDelete(e) {
    const item = e.currentTarget.dataset.item;
    wx.showModal({
      title: '删除菜品',
      content: `确定删除「${item.dishName}」吗？`,
      confirmColor: '#E5553D',
      success: (res) => {
        if (res.confirm) {
          del('/cart/delete', { id: item.id }).then(() => this.loadCart());
        }
      }
    });
  },

  onClear() {
    wx.showModal({
      title: '清空购物车',
      content: '确定清空所有菜品吗？',
      confirmColor: '#E5553D',
      success: (res) => {
        if (res.confirm) {
          del('/cart/clear').then(() => this.loadCart());
        }
      }
    });
  },

  goMenu() {
    wx.switchTab({ url: '/pages/menu/menu' });
  },

  goCheckout() {
    if (this.data.count === 0) return;
    wx.navigateTo({ url: '/pages/order-confirm/order-confirm?from=cart' });
  }
});

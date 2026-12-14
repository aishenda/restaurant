const { get, post } = require('../../utils/request');
const { checkLogin } = require('../../utils/auth');

Page({
  data: {
    items: [],
    total: '0.00',
    orderType: 1,
    tableNo: '',
    peopleCount: 1,
    remark: '',
    reservationId: null,
    submitting: false
  },

  onLoad(options) {
    if (options.reservationId) {
      this.setData({
        reservationId: Number(options.reservationId),
        orderType: 2
      });
    }
    this.loadCart();
  },

  async loadCart() {
    if (!checkLogin()) {
      wx.navigateTo({ url: '/pages/login/login' });
      return;
    }
    try {
      const list = await get('/cart/list');
      let total = 0;
      list.forEach(item => { total += item.subtotal; });
      this.setData({
        items: list,
        total: total.toFixed(2)
      });
    } catch (e) {}
  },

  onTypeChange(e) {
    this.setData({ orderType: Number(e.currentTarget.dataset.type) });
  },

  onInput(e) {
    const field = e.currentTarget.dataset.field;
    this.setData({ [field]: e.detail.value });
  },

  async onSubmit() {
    const { items, orderType, tableNo, peopleCount, remark, reservationId, submitting, total } = this.data;
    if (submitting) return;
    if (items.length === 0) {
      return wx.showToast({ title: '购物车为空', icon: 'none' });
    }
    if (orderType === 2 && !reservationId) {
      return wx.showToast({ title: '请先选择预约', icon: 'none' });
    }

    this.setData({ submitting: true });
    try {
      const orderItems = items.map(i => ({
        dishId: i.dishId,
        specId: i.specId || null,
        quantity: i.quantity
      }));

      const res = await post('/order/create', {
        orderType,
        reservationId: orderType === 2 ? reservationId : null,
        tableNo,
        peopleCount: Number(peopleCount),
        remark,
        items: orderItems
      });

      // 清空购物车
      const { del } = require('../../utils/request');
      await del('/cart/clear').catch(() => {});

      wx.showToast({ title: '下单成功', icon: 'success' });
      setTimeout(() => {
        wx.redirectTo({ url: `/pages/order-detail/order-detail?id=${res.id}` });
      }, 600);
    } catch (e) {
    } finally {
      this.setData({ submitting: false });
    }
  },

  goBack() {
    wx.navigateBack();
  }
});

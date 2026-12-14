const { get, post } = require('../../utils/request');
const config = require('../../utils/config');
const { formatDateTime } = require('../../utils/util');

Page({
  data: {
    order: null,
    loading: true
  },

  onLoad(options) {
    this.orderId = options.id;
    this.loadDetail();
  },

  async loadDetail() {
    try {
      const res = await get('/order/detail', { id: this.orderId });
      this.setData({
        order: {
          ...res,
          statusText: config.ORDER_STATUS[res.orderStatus] || '未知',
          payStatusText: config.PAY_STATUS[res.payStatus] || '',
          typeText: config.ORDER_TYPE[res.orderType] || '',
          createTimeText: formatDateTime(res.createTime),
          payTimeText: res.payTime ? formatDateTime(res.payTime) : ''
        },
        loading: false
      });
    } catch (e) {
      this.setData({ loading: false });
    }
  },

  onPay() {
    post(`/order/pay?id=${this.orderId}`).then(() => {
      wx.showToast({ title: '支付成功', icon: 'success' });
      this.loadDetail();
    });
  },

  onCancel() {
    wx.showModal({
      title: '取消订单',
      content: '确定取消该订单吗？',
      confirmColor: '#E5553D',
      success: (res) => {
        if (res.confirm) {
          post(`/order/cancel?id=${this.orderId}&reason=用户取消`).then(() => {
            wx.showToast({ title: '已取消', icon: 'none' });
            this.loadDetail();
          });
        }
      }
    });
  },

  onCopy() {
    wx.setClipboardData({
      data: this.data.order.orderNo,
      success: () => wx.showToast({ title: '已复制', icon: 'none' })
    });
  },

  goMenu() {
    wx.switchTab({ url: '/pages/menu/menu' });
  }
});

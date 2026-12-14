const { get, post } = require('../../utils/request');
const { checkLogin } = require('../../utils/auth');
const config = require('../../utils/config');
const { formatDateTime } = require('../../utils/util');

Page({
  data: {
    tabs: [
      { key: null, label: '全部' },
      { key: 0, label: '待确认' },
      { key: 1, label: '进行中' },
      { key: 3, label: '已完成' },
      { key: 4, label: '已取消' }
    ],
    currentStatus: null,
    list: [],
    page: 1,
    finished: false,
    loading: false
  },

  onLoad(options) {
    if (options.status !== undefined) {
      this.setData({ currentStatus: options.status === 'null' ? null : Number(options.status) });
    }
  },

  onShow() {
    if (!checkLogin()) {
      wx.navigateTo({ url: '/pages/login/login' });
      return;
    }
    this.refresh();
  },

  onPullDownRefresh() {
    this.refresh().then(() => wx.stopPullDownRefresh());
  },

  onReachBottom() {
    if (!this.data.finished) {
      this.loadList();
    }
  },

  async refresh() {
    this.setData({ page: 1, finished: false, list: [] });
    return this.loadList();
  },

  async loadList() {
    if (this.data.loading) return;
    this.setData({ loading: true });
    try {
      const res = await get('/order/page', {
        orderStatus: this.data.currentStatus,
        page: this.data.page,
        pageSize: 10
      });
      const records = (res.records || []).map(o => ({
        ...o,
        statusText: config.ORDER_STATUS[o.orderStatus] || '未知',
        payStatusText: config.PAY_STATUS[o.payStatus] || '',
        typeText: config.ORDER_TYPE[o.orderType] || '',
        timeLabel: formatDateTime(o.createTime),
        itemsPreview: (o.items || []).slice(0, 3)
      }));
      const list = this.data.page === 1 ? records : this.data.list.concat(records);
      this.setData({
        list,
        page: this.data.page + 1,
        finished: records.length < 10
      });
    } catch (e) {
    } finally {
      this.setData({ loading: false });
    }
  },

  onTabChange(e) {
    const status = e.currentTarget.dataset.status;
    this.setData({ currentStatus: status });
    this.refresh();
  },

  goDetail(e) {
    const id = e.currentTarget.dataset.id;
    wx.navigateTo({ url: `/pages/order-detail/order-detail?id=${id}` });
  },

  onPay(e) {
    const id = e.currentTarget.dataset.id;
    post(`/order/pay?id=${id}`).then(() => {
      wx.showToast({ title: '支付成功', icon: 'success' });
      this.refresh();
    });
  },

  onCancel(e) {
    const id = e.currentTarget.dataset.id;
    wx.showModal({
      title: '取消订单',
      content: '确定取消该订单吗？',
      confirmColor: '#E5553D',
      success: (res) => {
        if (res.confirm) {
          post(`/order/cancel?id=${id}&reason=用户取消`).then(() => {
            wx.showToast({ title: '已取消', icon: 'none' });
            this.refresh();
          });
        }
      }
    });
  },

  goMenu() {
    wx.switchTab({ url: '/pages/menu/menu' });
  }
});

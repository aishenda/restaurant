const { get, post } = require('../../utils/request');
const { checkLogin } = require('../../utils/auth');
const { getDateList, formatDateTime } = require('../../utils/util');
const config = require('../../utils/config');

Page({
  data: {
    tab: 'create', // create | list
    dateList: [],
    selectedDate: '',
    selectedTime: '',
    timeSlots: [],
    peopleCount: 2,
    name: '',
    phone: '',
    remark: '',
    submitting: false,
    // 列表
    list: [],
    listStatus: null,
    page: 1,
    finished: false,
    listLoading: false
  },

  onLoad() {
    this.setData({
      dateList: getDateList(14),
      selectedDate: getDateList(14)[0].date
    });
    this.loadStoreInfo();
  },

  onShow() {
    if (this.data.tab === 'list' && checkLogin()) {
      this.refreshList();
    }
  },

  onPullDownRefresh() {
    if (this.data.tab === 'list') {
      this.refreshList().then(() => wx.stopPullDownRefresh());
    } else {
      wx.stopPullDownRefresh();
    }
  },

  onReachBottom() {
    if (this.data.tab === 'list' && !this.data.finished) {
      this.loadList();
    }
  },

  async loadStoreInfo() {
    try {
      const info = await get('/config/store');
      this.setData({ timeSlots: info.timeSlots || [] });
    } catch (e) {
      this.setData({
        timeSlots: ['11:00-11:30', '11:30-12:00', '12:00-12:30', '18:00-18:30', '18:30-19:00', '19:00-19:30']
      });
    }
  },

  onTabChange(e) {
    const tab = e.currentTarget.dataset.tab;
    this.setData({ tab });
    if (tab === 'list') {
      if (!checkLogin()) {
        wx.navigateTo({ url: '/pages/login/login' });
        return;
      }
      this.refreshList();
    }
  },

  onDateSelect(e) {
    this.setData({ selectedDate: e.currentTarget.dataset.date });
  },

  onTimeSelect(e) {
    this.setData({ selectedTime: e.currentTarget.dataset.time });
  },

  onPeopleChange(e) {
    this.setData({ peopleCount: e.currentTarget.dataset.count });
  },

  onInput(e) {
    const field = e.currentTarget.dataset.field;
    this.setData({ [field]: e.detail.value });
  },

  async onSubmit() {
    const { selectedDate, selectedTime, peopleCount, name, phone, remark, submitting } = this.data;
    if (submitting) return;

    if (!selectedTime) {
      return wx.showToast({ title: '请选择时间段', icon: 'none' });
    }
    if (!name.trim()) {
      return wx.showToast({ title: '请填写联系人', icon: 'none' });
    }
    if (!/^1[3-9]\d{9}$/.test(phone)) {
      return wx.showToast({ title: '请填写正确手机号', icon: 'none' });
    }

    if (!checkLogin()) {
      try { await require('../../utils/auth').silentLogin(); } catch (e) { return; }
    }

    this.setData({ submitting: true });
    try {
      const res = await post('/reservation/create', {
        name: name.trim(),
        phone,
        peopleCount,
        reservationDate: selectedDate,
        reservationTime: selectedTime,
        remark
      });
      wx.showToast({ title: '预约成功', icon: 'success' });
      this.setData({
        tab: 'list',
        name: '',
        phone: '',
        remark: '',
        selectedTime: ''
      });
      this.refreshList();
    } catch (e) {
    } finally {
      this.setData({ submitting: false });
    }
  },

  async refreshList() {
    this.setData({ page: 1, finished: false, list: [] });
    return this.loadList();
  },

  async loadList() {
    if (this.data.listLoading) return;
    this.setData({ listLoading: true });
    try {
      const res = await get('/reservation/page', {
        status: this.data.listStatus,
        page: this.data.page,
        pageSize: 10
      });
      const records = (res.records || []).map(item => ({
        ...item,
        statusText: config.RESV_STATUS[item.status] || '未知',
        timeLabel: `${item.reservationDate} ${item.reservationTime}`
      }));
      const list = this.data.page === 1 ? records : this.data.list.concat(records);
      this.setData({
        list,
        page: this.data.page + 1,
        finished: records.length < 10
      });
    } catch (e) {
    } finally {
      this.setData({ listLoading: false });
    }
  },

  onFilterStatus(e) {
    const status = e.currentTarget.dataset.status;
    this.setData({ listStatus: status === null ? null : status });
    this.refreshList();
  },

  onCancel(e) {
    const item = e.currentTarget.dataset.item;
    wx.showModal({
      title: '取消预约',
      content: '确定取消该预约吗？',
      confirmColor: '#E5553D',
      success: (res) => {
        if (res.confirm) {
          post(`/reservation/cancel?id=${item.id}&reason=用户取消`).then(() => {
            wx.showToast({ title: '已取消', icon: 'none' });
            this.refreshList();
          });
        }
      }
    });
  },

  goMenu() {
    wx.switchTab({ url: '/pages/menu/menu' });
  }
});

const { get, post } = require('../../utils/request');
const { checkLogin, silentLogin } = require('../../utils/auth');
const config = require('../../utils/config');

Page({
  data: {
    categories: [],
    currentCategory: null,
    dishes: [],
    cartMap: {},
    cartList: [],
    cartTotal: 0,
    cartCount: 0,
    showSpec: false,
    currentDish: null,
    currentSpec: null,
    specQuantity: 1,
    showCartPanel: false,
    loading: true
  },

  onLoad(options) {
    if (options.categoryId) {
      this.setData({ pendingCategory: options.categoryId });
    }
    this.init();
  },

  onPullDownRefresh() {
    this.init().then(() => wx.stopPullDownRefresh());
  },

  onShow() {
    const app = getApp();
    const storeName = app.globalData.storeName || '';
    if (this._lastStoreName !== storeName) {
      this._lastStoreName = storeName;
      this.init();
    } else {
      this.loadCart();
    }
  },

  async init() {
    this.setData({ loading: true });
    try {
      const categories = await get('/category/list');
      const currentCategory = this.data.pendingCategory
        ? (categories.find(c => String(c.id) === String(this.data.pendingCategory)) || categories[0])
        : categories[0];
      this.setData({
        categories,
        currentCategory,
        pendingCategory: null
      });
      await this.loadDishes(currentCategory ? currentCategory.id : null);
    } catch (e) {
      this.setData({ loading: false });
    }
  },

  async loadDishes(categoryId) {
    try {
      const dishes = await get('/dish/list', { categoryId });
      this.setData({ dishes, loading: false });
    } catch (e) {
      this.setData({ dishes: [], loading: false });
    }
  },

  async loadCart() {
    if (!checkLogin()) return;
    try {
      const list = await get('/cart/list');
      const cartMap = {};
      let total = 0, count = 0;
      list.forEach(item => {
        const key = `${item.dishId}_${item.specId || 0}`;
        cartMap[key] = item;
        total += item.subtotal;
        count += item.quantity;
      });
      this.setData({ cartMap, cartList: list, cartTotal: total.toFixed(2), cartCount: count });
    } catch (e) {}
  },

  onCategoryTap(e) {
    const id = e.currentTarget.dataset.id;
    const cat = this.data.categories.find(c => c.id === id);
    this.setData({ currentCategory: cat });
    this.loadDishes(id);
  },

  onDishTap(e) {
    const dish = e.detail.dish;
    // 有规格则弹窗选择，否则直接加
    if (dish.specs && dish.specs.length > 1) {
      this.setData({
        showSpec: true,
        currentDish: dish,
        currentSpec: dish.specs[0],
        specQuantity: 1
      });
    } else {
      const spec = dish.specs && dish.specs.length === 1 ? dish.specs[0] : null;
      this.addToCart(dish.id, spec ? spec.id : null, 1);
    }
  },

  onDishAdd(e) {
    this.onDishTap(e);
  },

  onSpecSelect(e) {
    const spec = e.currentTarget.dataset.spec;
    this.setData({ currentSpec: spec });
  },

  onSpecQtyChange(e) {
    this.setData({ specQuantity: e.detail.value });
  },

  onSpecConfirm() {
    const { currentDish, currentSpec, specQuantity } = this.data;
    this.addToCart(currentDish.id, currentSpec ? currentSpec.id : null, specQuantity);
    this.setData({ showSpec: false });
  },

  async addToCart(dishId, specId, quantity) {
    if (!checkLogin()) {
      try { await silentLogin(); } catch (e) { return; }
    }
    try {
      await post('/cart/add', { dishId, specId, quantity });
      wx.showToast({ title: '已加入', icon: 'none' });
      this.loadCart();
    } catch (e) {}
  },

  onDishChange(e) {
    const { dish, value } = e.detail;
    const key = `${dish.id}_0`;
    const item = this.data.cartMap[key];
    if (item) {
      this.updateCart(item.id, value);
    } else if (value > 0) {
      this.addToCart(dish.id, null, value);
    }
  },

  async updateCart(id, quantity) {
    try {
      await require('../../utils/request').put('/cart/update', { id, quantity });
      this.loadCart();
    } catch (e) {}
  },

  openCartPanel() {
    if (this.data.cartCount === 0) return;
    this.setData({ showCartPanel: true });
    this.loadCart();
  },

  closeCartPanel() {
    this.setData({ showCartPanel: false });
  },

  onCartItemChange(e) {
    const item = e.currentTarget.dataset.item;
    this.updateCart(item.id, e.detail.value);
  },

  clearCart() {
    wx.showModal({
      title: '清空购物车',
      content: '确定要清空购物车吗？',
      confirmColor: '#E5553D',
      success: (res) => {
        if (res.confirm) {
          const { del } = require('../../utils/request');
          del('/cart/clear').then(() => {
            this.loadCart();
            this.setData({ showCartPanel: false });
          });
        }
      }
    });
  },

  goCheckout() {
    if (this.data.cartCount === 0) return;
    this.setData({ showCartPanel: false });
    wx.navigateTo({ url: '/pages/order-confirm/order-confirm?from=cart' });
  }
});

/**
 * 菜品卡片组件
 */
Component({
  properties: {
    dish: { type: Object, value: {} },
    quantity: { type: Number, value: 0 }
  },

  methods: {
    onAdd() {
      this.triggerEvent('add', { dish: this.data.dish });
    },

    onChange(e) {
      this.triggerEvent('change', {
        dish: this.data.dish,
        value: e.detail.value
      });
    },

    onTap() {
      this.triggerEvent('tap', { dish: this.data.dish });
    }
  }
});

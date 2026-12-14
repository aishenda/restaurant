/**
 * 数量步进器组件
 */
Component({
  properties: {
    value: { type: Number, value: 1 },
    min: { type: Number, value: 0 },
    max: { type: Number, value: 99 },
    size: { type: String, value: 'normal' } // normal | small
  },

  methods: {
    onMinus() {
      if (this.data.value <= this.data.min) return;
      this.triggerEvent('change', { value: this.data.value - 1 });
    },

    onPlus() {
      if (this.data.value >= this.data.max) return;
      this.triggerEvent('change', { value: this.data.value + 1 });
    }
  }
});

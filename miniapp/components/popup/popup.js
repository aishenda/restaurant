/**
 * 弹窗 / 底部抽屉组件
 */
Component({
  properties: {
    show: { type: Boolean, value: false },
    title: { type: String, value: '' },
    type: { type: String, value: 'center' }, // center | bottom
    showClose: { type: Boolean, value: true }
  },

  methods: {
    onClose() {
      this.triggerEvent('close');
    },

    onMask() {
      this.triggerEvent('close');
    },

    noop() {}
  }
});

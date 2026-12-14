/**
 * 空状态组件
 */
Component({
  properties: {
    text: { type: String, value: '暂无数据' },
    btnText: { type: String, value: '' },
    icon: { type: String, value: 'empty' }
  },

  methods: {
    onAction() {
      this.triggerEvent('action');
    }
  }
});

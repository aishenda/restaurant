/**
 * 加载更多 / 没有更多组件
 */
Component({
  properties: {
    status: {
      type: String,
      value: 'more' // more | loading | nomore
    },
    text: {
      type: String,
      value: ''
    }
  }
});

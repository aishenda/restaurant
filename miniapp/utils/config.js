/**
 * 全局配置
 * 上线时请替换 BASE_URL 为你的后服域名（必须 HTTPS + 已在小程序后台配置 request 合法域名）
 */
const config = {
  // 后端接口地址
  BASE_URL: 'http://127.0.0.1:8080/api',

  // 图片默认占位
  DEFAULT_IMG: '/images/default-dish.png',

  // 分页大小
  PAGE_SIZE: 10,

  // 订单状态文案
  ORDER_STATUS: {
    0: '待确认',
    1: '已确认',
    2: '制作中',
    3: '已完成',
    4: '已取消'
  },

  // 支付状态文案
  PAY_STATUS: {
    0: '待支付',
    1: '已支付',
    2: '已退款'
  },

  // 预约状态文案
  RESV_STATUS: {
    0: '待确认',
    1: '已确认',
    2: '已取消',
    3: '已完成',
    4: '已拒绝'
  },

  // 订单类型
  ORDER_TYPE: {
    1: '堂食点单',
    2: '预点单'
  }
};

module.exports = config;

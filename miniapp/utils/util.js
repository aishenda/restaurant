/**
 * 通用工具函数
 */

/**
 * 金额格式化：分 -> 元 或 保留两位
 */
function formatPrice(price) {
  if (price === null || price === undefined) return '0.00';
  return Number(price).toFixed(2);
}

/**
 * 日期格式化 yyyy-MM-dd
 */
function formatDate(date) {
  const d = date ? new Date(date) : new Date();
  const y = d.getFullYear();
  const m = String(d.getMonth() + 1).padStart(2, '0');
  const day = String(d.getDate()).padStart(2, '0');
  return `${y}-${m}-${day}`;
}

/**
 * 日期时间格式化
 */
function formatDateTime(date) {
  if (!date) return '';
  const d = new Date(date);
  return `${formatDate(d)} ${String(d.getHours()).padStart(2, '0')}:${String(d.getMinutes()).padStart(2, '0')}`;
}

/**
 * 未来 N 天日期列表
 */
function getDateList(n) {
  const list = [];
  const today = new Date();
  for (let i = 0; i < n; i++) {
    const d = new Date(today.getTime() + i * 24 * 3600 * 1000);
    const week = ['日', '一', '二', '三', '四', '五', '六'][d.getDay()];
    list.push({
      date: formatDate(d),
      week: '周' + week,
      label: i === 0 ? '今天' : i === 1 ? '明天' : formatDate(d).slice(5),
      day: String(d.getDate()).padStart(2, '0')
    });
  }
  return list;
}

/**
 * 节流
 */
function throttle(fn, delay = 500) {
  let timer = null;
  return function (...args) {
    if (timer) return;
    timer = setTimeout(() => {
      timer = null;
    }, delay);
    fn.apply(this, args);
  };
}

module.exports = {
  formatPrice,
  formatDate,
  formatDateTime,
  getDateList,
  throttle
};

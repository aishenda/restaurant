/**
 * 统一请求封装
 * - 自动携带 token
 * - 统一处理业务 code
 * - silent=true 时不弹 toast、不跳转登录（用于后台静默请求）
 */
const config = require('./config');

let requestCount = 0;

function showLoading() {
  if (requestCount === 0) {
    wx.showLoading({ title: '加载中', mask: true });
  }
  requestCount++;
}

function hideLoading() {
  requestCount--;
  if (requestCount <= 0) {
    requestCount = 0;
    wx.hideLoading();
  }
}

/**
 * 发起请求
 * @param {Object} options { url, method, data, loading, silent }
 *   silent=true  → 不弹 toast、不跳转登录、不显示 loading
 * @returns {Promise}
 */
function request(options) {
  const {
    url,
    method = 'GET',
    data = {},
    loading = true,
    silent = false
  } = options;

  return new Promise((resolve, reject) => {
    if (loading && !silent) showLoading();

    wx.request({
      url: config.BASE_URL + url,
      method,
      data,
      header: {
        'Content-Type': 'application/json',
        'token': wx.getStorageSync('token') || '',
        'store-id': String(wx.getStorageSync('storeId') || '')
      },
      timeout: 15000,
      success(res) {
        if (loading && !silent) hideLoading();

        const body = res.data;
        if (body && body.code === 200) {
          resolve(body.data);
          return;
        }

        // 未登录
        if (body && body.code === 401) {
          wx.removeStorageSync('token');
          wx.removeStorageSync('userInfo');
          try {
            const app = getApp();
            if (app && app.globalData) app.globalData.token = '';
          } catch (e) {}
          if (!silent) {
            wx.showToast({ title: '请先登录', icon: 'none' });
            setTimeout(() => {
              try {
                wx.navigateTo({ url: '/pages/login/login' });
              } catch (e) {}
            }, 600);
          }
          reject(body);
          return;
        }

        // 其他业务错误
        if (!silent) {
          const msg = (body && body.msg) || '请求失败';
          wx.showToast({ title: msg, icon: 'none' });
        }
        reject(body);
      },
      fail(err) {
        if (loading && !silent) hideLoading();
        if (!silent) {
          wx.showToast({ title: '网络异常，请稍后重试', icon: 'none' });
        }
        reject(err);
      }
    });
  });
}

/**
 * 静默请求：不弹 loading、不弹 toast、不跳转登录
 */
function silentRequest(url, method, data) {
  return request({ url, method, data, loading: false, silent: true });
}

/**
 * GET 静默请求
 */
function get(url, data) {
  return silentRequest(url, 'GET', data);
}

/**
 * POST（带 loading 和错误提示）
 */
function post(url, data) {
  return request({ url, method: 'POST', data });
}

/**
 * POST 静默
 */
function postSilent(url, data) {
  return silentRequest(url, 'POST', data);
}

function put(url, data) {
  return request({ url, method: 'PUT', data });
}

function del(url, data) {
  return request({ url, method: 'DELETE', data });
}

module.exports = { request, silentRequest, get, post, postSilent, put, del };

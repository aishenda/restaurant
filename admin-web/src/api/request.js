const BASE = '/api'

let token = localStorage.getItem('adminToken') || ''

export function setToken(t) {
  token = t
  localStorage.setItem('adminToken', t)
}

export function getToken() {
  return token
}

export function clearToken() {
  token = ''
  localStorage.removeItem('adminToken')
  localStorage.removeItem('adminRole')
}

export async function http(method, url, data) {
  const res = await fetch(BASE + url, {
    method,
    headers: {
      'Content-Type': 'application/json',
      'admin-token': token
    },
    body: data ? JSON.stringify(data) : undefined
  })
  const body = await res.json()
  if (body.code === 401) {
    clearToken()
    window.location.href = '/login'
    throw new Error('请先登录')
  }
  if (body.code !== 200) {
    throw new Error(body.msg || '请求失败')
  }
  return body.data
}

export const get = (url) => http('GET', url)
export const post = (url, data) => http('POST', url, data)
export const put = (url, data) => http('PUT', url, data)
export const del = (url) => http('DELETE', url)

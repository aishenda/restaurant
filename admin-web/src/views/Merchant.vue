<template>
  <div>
    <div class="page-header">
      <div><div class="page-title">商户管理</div><div class="page-desc">管理平台入驻商户</div></div>
      <button class="btn btn-primary btn-sm" @click="openEdit()">+ 新增商户</button>
    </div>
    <div class="card">
      <div class="toolbar">
        <input class="form-control" v-model="keyword" placeholder="搜索商户名称" @keyup.enter="load" />
        <button class="btn btn-primary btn-sm" @click="load">查询</button>
        <button class="btn btn-outline btn-sm" @click="keyword=''; load()">重置</button>
      </div>
      <div class="table-wrap">
        <table>
          <thead><tr><th>ID</th><th>账号</th><th>商户名称</th><th>电话</th><th>AppID</th><th>到期</th><th>状态</th><th>操作</th></tr></thead>
          <tbody>
            <tr v-for="r in list" :key="r.id">
              <td>{{ r.id }}</td>
              <td>{{ r.username }}</td>
              <td><strong>{{ r.name }}</strong></td>
              <td>{{ r.phone || '-' }}</td>
              <td style="font-size:12px;">{{ r.appId || '-' }}</td>
              <td>{{ r.expireAt ? r.expireAt.slice(0,10) : '长期' }}</td>
              <td><span class="tag" :class="r.status==1?'tag-green':'tag-red'">{{ r.status==1?'启用':'禁用' }}</span></td>
              <td class="flex">
                <button class="btn btn-outline btn-sm" @click="openEdit(r)">编辑</button>
                <button class="btn btn-danger btn-sm" @click="remove(r.id)">删除</button>
              </td>
            </tr>
          </tbody>
        </table>
        <div v-if="!list.length" class="empty">暂无数据</div>
        <Pagination :page="page" :page-size="pageSize" :total="total" @change="p => { page = p; load() }" @sizeChange="s => { pageSize = s; page = 1; load() }" />
      </div>
    </div>

    <!-- 弹窗 -->
    <div v-if="showModal" class="modal-mask" @click.self="showModal=false">
      <div class="modal">
        <div class="modal-title">{{ editData.id ? '编辑商户' : '新增商户' }}</div>
        <div class="form-row">
          <div class="form-group"><label>登录账号</label><input class="form-control" v-model="editData.username" /></div>
          <div class="form-group"><label>商户名称</label><input class="form-control" v-model="editData.name" /></div>
        </div>
        <div class="form-row">
          <div class="form-group"><label>电话</label><input class="form-control" v-model="editData.phone" /></div>
          <div class="form-group"><label>套餐到期</label><input class="form-control" type="date" v-model="editData.expireDate" /></div>
        </div>
        <div class="form-row">
          <div class="form-group"><label>微信 AppID</label><input class="form-control" v-model="editData.appId" /></div>
          <div class="form-group"><label>微信 AppSecret</label><input class="form-control" v-model="editData.appSecret" /></div>
        </div>
        <div class="form-group"><label>密码（留空不修改）</label><input class="form-control" v-model="editData.password" /></div>
        <div class="form-group"><label>状态</label>
          <select class="form-control" v-model="editData.status"><option :value="1">启用</option><option :value="0">禁用</option></select>
        </div>
        <div class="modal-footer">
          <button class="btn btn-outline" @click="showModal=false">取消</button>
          <button class="btn btn-primary" @click="save">保存</button>
        </div>
      </div>
    </div>
    <div v-if="toast" class="toast">{{ toast }}</div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { get, post, del } from '../api/request'
import Pagination from '../components/Pagination.vue'

const list = ref([])
const keyword = ref('')
const showModal = ref(false)
const toast = ref('')
const page = ref(1)
const pageSize = ref(10)
const total = ref(0)
const editData = ref({})

async function load() {
  try {
    const params = new URLSearchParams({ page: page.value, pageSize: pageSize.value })
    if (keyword.value) params.set('keyword', keyword.value)
    const d = await get('/admin/merchant/page?' + params)
    list.value = d.records || []
    total.value = d.total || 0
  } catch (e) { showToast(e.message) }
}

function openEdit(r) {
  editData.value = r ? { ...r, expireDate: r.expireAt ? r.expireAt.slice(0,10) : '', password: '' } : { status: 1, password: '' }
  showModal.value = true
}

async function save() {

  if (!d.username) return showToast('请输入账号')
  if (!d.name) return showToast('请输入商户名称')
  try {
    await post('/admin/merchant/save', {
      ...d,
      expireAt: d.expireDate ? d.expireDate + 'T00:00:00' : null
    })
    showToast('保存成功')
    showModal.value = false
    load()
  } catch (e) { showToast(e.message) }
}

async function remove(id) {
  if (!confirm('确定删除该商户？')) return
  try {
    await del('/admin/merchant/delete?id=' + id)
    showToast('已删除')
    load()
  } catch (e) { showToast(e.message) }
}

function showToast(msg) { toast.value = msg; setTimeout(() => toast.value = '', 2500) }
onMounted(load)
</script>

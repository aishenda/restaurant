<template>
  <div>
    <div class="page-header">
      <div><div class="page-title">员工管理</div><div class="page-desc">管理员工账号与角色</div></div>
      <button class="btn btn-primary btn-sm" @click="openEdit()">+ 新增员工</button>
    </div>
    <div class="card">
      <div class="table-wrap">
        <table>
          <thead><tr><th>ID</th><th>商户</th><th>门店</th><th>账号</th><th>姓名</th><th>电话</th><th>角色</th><th>状态</th><th>操作</th></tr></thead>
          <tbody>
            <tr v-for="r in list" :key="r.id">
              <td>{{ r.id }}</td>
              <td><span class="tag tag-gray">{{ getMerchantName(r.merchantId) }}</span></td>
              <td><span class="tag tag-gray">{{ getStoreName(r.storeId) }}</span></td>
              <td>{{ r.username }}</td>
              <td><strong>{{ r.realName || '-' }}</strong></td>
              <td>{{ r.phone || '-' }}</td>
              <td><span class="tag tag-orange">{{ r.role }}</span></td>
              <td><span class="tag" :class="r.status==1?'tag-green':'tag-red'">{{ r.status==1?'启用':'禁用' }}</span></td>
              <td class="flex">
                <button class="btn btn-outline btn-sm" @click="openEdit(r)">编辑</button>
                <button class="btn btn-danger btn-sm" @click="remove(r.id)">删除</button>
              </td>
            </tr>
          </tbody>
        </table>
        <Pagination :page="page" :page-size="10" :total="total" @change="p => { page = p; load() }" />
        <div v-if="!list.length" class="empty">暂无员工</div>
      </div>
    </div>
    <div v-if="showModal" class="modal-mask" @click.self="showModal=false">
      <div class="modal">
        <div class="modal-title">{{ editData.id ? '编辑员工' : '新增员工' }}</div>
        <div class="form-row">
          <div class="form-group"><label>账号</label><input class="form-control" v-model="editData.username" /></div>
          <div class="form-group"><label>姓名</label><input class="form-control" v-model="editData.realName" /></div>
        </div>
        <div class="form-row">
          <div class="form-group"><label>电话</label><input class="form-control" v-model="editData.phone" /></div>
          <div class="form-group"><label>角色</label>
            <select class="form-control" v-model="editData.role">
              <option value="store_manager">店长</option>
              <option value="cashier">收银员</option>
            </select>
          </div>
        </div>
        <div class="form-group"><label>门店</label>
          <select class="form-control" v-model="editData.storeId">
            <option v-for="s in stores" :key="s.id" :value="s.id">{{ s.name }}</option>
          </select>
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
const list = ref([]); const stores = ref([]); const storeMap = ref({})
const showModal = ref(false); const toast = ref('')
const page = ref(1)
const total = ref(0); const editData = ref({})
function getStoreName(id) { return storeMap.value[id] || ('门店' + id) }
function getMerchantName(id) { return merchantMap.value[id] || '-' }
async function load() {
  try {
    const d = await get('/admin/staff/page?page=' + page.value + '&pageSize=10')
    list.value = d.records || []
    total.value = d.total || 0
    stores.value = await get('/store/admin/list')
    stores.value.forEach(s => storeMap.value[s.id] = s.name)
  } catch (e) { showToast(e.message) }
}
function openEdit(r) { editData.value = r ? { ...r, password: '' } : { status: 1, role: 'cashier', password: '' }; showModal.value = true }
async function save() {
  if (!editData.value.username) return showToast('请输入账号')
  try { await post('/admin/staff/save', editData.value); showToast('保存成功'); showModal.value = false; load() } catch (e) { showToast(e.message) }
}
async function remove(id) {
  if (!confirm('确定删除？')) return
  try { await del('/admin/staff/delete?id=' + id); showToast('已删除'); load() } catch (e) { showToast(e.message) }
}
function showToast(msg) { toast.value = msg; setTimeout(() => toast.value = '', 2500) }
onMounted(load)
</script>

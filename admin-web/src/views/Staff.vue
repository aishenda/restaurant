<template>
  <div>
    <div class="page-header">
      <div><div class="page-title">员工管理</div><div class="page-desc">管理员工账号与角色</div></div>
      <button class="btn btn-primary btn-sm" @click="openEdit()">+ 新增员工</button>
    </div>
    <div class="card">
      <div class="toolbar">
        <SearchSelect :model-value="merchantId" :options="merchantOptions" placeholder="全部商户" @update:modelValue="onMerchantChange" style="width:180px" />
        <SearchSelect v-model="storeId" :options="storeOptions" placeholder="全部门店" style="width:180px" />
        <button class="btn btn-primary btn-sm" @click="page=1; load()">查询</button>
        <button class="btn btn-outline btn-sm" @click="merchantId='';storeId='';page=1; load()">重置</button>
      </div>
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
        <div v-if="!list.length" class="empty">暂无员工</div>
        <Pagination :page="page" :page-size="pageSize" :total="total" @change="p => { page = p; load() }" @sizeChange="s => { pageSize = s; page = 1; load() }" />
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
            <SearchSelect v-model="editData.role" :options="roleOptions" placeholder="选择角色" />
          </div>
        </div>
        <div class="form-group"><label>门店</label>
          <SearchSelect v-model="editData.storeId" :options="storeSelectOptions" placeholder="选择门店" />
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
import { ref, computed, onMounted } from 'vue'
import { get, post, del } from '../api/request'
import Pagination from '../components/Pagination.vue'
import SearchSelect from '../components/SearchSelect.vue'
const list = ref([]); const merchantId = ref(''); const storeId = ref(''); const merchants = ref([]); const stores = ref([]); const storeMap = ref({}); const merchantMap = ref({})
const showModal = ref(false); const toast = ref('')
const page = ref(1)
const pageSize = ref(10)
const total = ref(0); const editData = ref({})
const merchantOptions = computed(() => {
  return [{ label: '全部商户', value: '' }, ...(merchants.value || []).map(m => ({ label: m.name, value: m.id }))]
})
const storeOptions = computed(() => {
  return [{ label: '全部门店', value: '' }, ...(stores.value || []).map(s => ({ label: s.name, value: s.id }))]
})
const roleOptions = [{ label: '店长', value: 'store_manager' }, { label: '收银员', value: 'cashier' }]
const storeSelectOptions = computed(() => (stores.value || []).map(s => ({ label: s.name, value: s.id })))
function getStoreName(id) { return storeMap.value[id] || ('门店' + id) }
function getMerchantName(id) { return merchantMap.value[id] || '-' }
async function load() {
  try {
    const d = await get('/admin/staff/page?page=' + page.value + '&pageSize=10')
    list.value = d.records || []
    total.value = d.total || 0
    stores.value = await get('/store/admin/list')
    stores.value.forEach(s => storeMap.value[s.id] = s.name)
    merchants.value = await get('/admin/merchant/list') || []
    merchants.value.forEach(m => merchantMap.value[m.id] = m.name)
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
function onMerchantChange(val) { merchantId.value = val; storeId.value = ''; page.value = 1; load() }
function showToast(msg) { toast.value = msg; setTimeout(() => toast.value = '', 2500) }
onMounted(load)
</script>

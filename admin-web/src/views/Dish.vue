<template>
  <div>
    <div class="page-header">
      <div><div class="page-title">菜品管理</div><div class="page-desc">管理菜品上下架与信息</div></div>
      <button class="btn btn-primary btn-sm" @click="openEdit()">+ 新增菜品</button>
    </div>
    <div class="card">
      <div class="toolbar">
        <SearchSelect :model-value="merchantId" :options="merchantOptions" placeholder="全部商户" @update:modelValue="onMerchantChange" style="width:180px" />
        <SearchSelect v-model="storeId" :options="storeOptions" placeholder="全部门店" style="width:180px" />
        <input class="form-control" v-model="keyword" placeholder="搜索菜品" style="width:180px" />
        <SearchSelect v-model="categoryId" :options="categoryOptions" placeholder="全部分类" style="width:150px" />
        <SearchSelect v-model="status" :options="statusOptions" placeholder="全部状态" style="width:150px" />
        <button class="btn btn-primary btn-sm" @click="page=1; load()">查询</button>
        <button class="btn btn-outline btn-sm" @click="resetFilter">重置</button>
      </div>
      <div class="table-wrap">
        <table>
          <thead><tr><th>ID</th><th>菜品</th><th>商户</th><th>门店</th><th>价格</th><th>销量</th><th>状态</th><th>操作</th></tr></thead>
          <tbody>
            <tr v-for="r in list" :key="r.id">
              <td>{{ r.id }}</td>
              <td><strong>{{ r.name }}</strong></td>
              <td><span class="tag tag-gray">{{ getMerchantNameByStore(r.storeId) }}</span></td>
              <td><span class="tag tag-gray">{{ getStoreName(r.storeId) }}</span></td>
              <td>&yen;{{ r.price }}</td>
              <td>{{ r.sales || 0 }}</td>
              <td><span class="tag" :class="r.status==1?'tag-green':'tag-red'">{{ r.status==1?'上架':'下架' }}</span></td>
              <td class="flex">
                <button class="btn btn-outline btn-sm" @click="openEdit(r)">编辑</button>
                <button class="btn btn-sm" :class="r.status==1?'btn-warning':'btn-success'" @click="toggle(r)">{{ r.status==1?'下架':'上架' }}</button>
                <button class="btn btn-danger btn-sm" @click="remove(r.id)">删除</button>
              </td>
            </tr>
          </tbody>
        </table>
        <div v-if="!list.length" class="empty">暂无数据</div>
        <Pagination :page="page" :page-size="pageSize" :total="total" @change="p => { page = p; load() }" @sizeChange="s => { pageSize = s; page = 1; load() }" />
      </div>
    </div>
    <div v-if="showModal" class="modal-mask" @click.self="showModal=false">
      <div class="modal">
        <div class="modal-title">{{ editData.id ? '编辑菜品' : '新增菜品' }}</div>
        <div class="form-group"><label>菜品名称</label><input class="form-control" v-model="editData.name" /></div>
        <div class="form-row">
          <div class="form-group"><label>分类</label><SearchSelect v-model="editData.categoryId" :options="categorySelectOptions" placeholder="选择分类" /></div>
          <div class="form-group"><label>价格（元）</label><input class="form-control" type="number" v-model="editData.price" /></div>
        </div>
        <div class="form-group"><label>图片 URL</label><input class="form-control" v-model="editData.image" /></div>
        <div class="form-group"><label>描述</label><textarea class="form-control" v-model="editData.description"></textarea></div>
        <div class="form-row">
          <div class="form-group"><label>排序</label><input class="form-control" type="number" v-model="editData.sort" /></div>
          <div class="form-group"><label>推荐</label><SearchSelect v-model="editData.isRecommend" :options="recommendOptions" /></div>
          <div class="form-group"><label>状态</label><SearchSelect v-model="editData.status" :options="editStatusOptions" /></div>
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
import { get, post, put, del } from '../api/request'
import Pagination from '../components/Pagination.vue'
import SearchSelect from '../components/SearchSelect.vue'

const list = ref([])
const categories = ref([])
const stores = ref([])
const merchants = ref([])
const storeMap = ref({})
const merchantMap = ref({})
const keyword = ref('')
const categoryId = ref('')
const status = ref('')
const merchantId = ref('')
const storeId = ref('')
const showModal = ref(false)
const toast = ref('')
const page = ref(1)
const pageSize = ref(10)
const total = ref(0)
const editData = ref({})

const merchantOptions = computed(() => [
  { label: '全部商户', value: '' },
  ...merchants.value.map(m => ({ label: m.name, value: m.id }))
])
const storeOptions = computed(() => {
  const storeList = merchantId.value ? stores.value.filter(s => s.merchantId == merchantId.value) : stores.value
  return [{ label: '全部门店', value: '' }, ...storeList.map(s => ({ label: s.name, value: s.id }))]
})
const categoryOptions = computed(() => [
  { label: '全部分类', value: '' },
  ...categories.value.map(c => ({ label: c.name, value: c.id }))
])
const categorySelectOptions = computed(() =>
  categories.value.map(c => ({ label: c.name, value: c.id }))
)
const statusOptions = [
  { label: '全部状态', value: '' },
  { label: '上架', value: 1 },
  { label: '下架', value: 0 }
]
const editStatusOptions = [
  { label: '上架', value: 1 },
  { label: '下架', value: 0 }
]
const recommendOptions = [
  { label: '否', value: 0 },
  { label: '是', value: 1 }
]

function getStoreName(id) { return storeMap.value[id] || ('门店' + id) }
function getMerchantNameByStore(sid) {
  const mid = storeMap.value[sid + '_merchant']
  return merchantMap.value[mid] || '-'
}
function onMerchantChange(val) {
  merchantId.value = val
  storeId.value = ''
  page.value = 1
  load()
}
function resetFilter() {
  keyword.value = ''
  categoryId.value = ''
  status.value = ''
  merchantId.value = ''
  storeId.value = ''
  page.value = 1
  load()
}
async function load() {
  try {
    const params = new URLSearchParams({ page: page.value, pageSize: pageSize.value })
    if (keyword.value) params.set('keyword', keyword.value)
    if (categoryId.value !== '' && categoryId.value !== null) params.set('categoryId', categoryId.value)
    if (status.value !== '' && status.value !== null) params.set('status', status.value)
    if (storeId.value !== '' && storeId.value !== null) params.set('storeId', storeId.value)
    if (merchantId.value !== '' && merchantId.value !== null) params.set('merchantId', merchantId.value)
    const d = await get('/admin/dish/page?' + params)
    list.value = d.records || []
    total.value = d.total || 0
  } catch (e) { showToast(e.message) }
}
async function loadCategories() {
  try {
    categories.value = await get('/admin/category/list') || []
    stores.value = await get('/store/admin/list') || []
    stores.value.forEach(s => {
      storeMap.value[s.id] = s.name
      storeMap.value[s.id + '_merchant'] = s.merchantId
    })
    merchants.value = await get('/admin/merchant/list') || []
    merchants.value.forEach(m => merchantMap.value[m.id] = m.name)
  } catch (e) { console.warn('loadCategories:', e) }
}
function openEdit(r) {
  editData.value = r ? { ...r } : { sort: 0, status: 1, isRecommend: 0 }
  showModal.value = true
}
async function save() {
  if (!editData.value.name) return showToast('请输入菜品名称')
  try {
    await post('/admin/dish/save', editData.value)
    showToast('保存成功')
    showModal.value = false
    load()
  } catch (e) { showToast(e.message) }
}
async function toggle(r) {
  try {
    await put('/admin/dish/status?id=' + r.id + '&status=' + (r.status == 1 ? 0 : 1))
    load()
  } catch (e) { showToast(e.message) }
}
async function remove(id) {
  if (!confirm('确定删除？')) return
  try {
    await del('/admin/dish/delete?id=' + id)
    showToast('已删除')
    load()
  } catch (e) { showToast(e.message) }
}
function showToast(msg) {
  toast.value = msg
  setTimeout(() => toast.value = '', 2500)
}
onMounted(() => { loadCategories(); load() })
</script>

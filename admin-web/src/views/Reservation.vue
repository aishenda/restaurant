<template>
  <div>
    <div class="page-header"><div><div class="page-title">预约管理</div><div class="page-desc">处理顾客预约</div></div></div>
    <div class="card">
      <div class="toolbar">
        <SearchSelect :model-value="merchantId" :options="merchantOptions" placeholder="全部商户" @update:modelValue="onMerchantChange" style="width:180px" />
        <SearchSelect v-model="storeId" :options="storeOptions" placeholder="全部门店" style="width:180px" />
        <input class="form-control" v-model="phone" placeholder="搜索手机号" @keyup.enter="load" />
        <SearchSelect v-model="status" :options="statusOptions" placeholder="全部状态" style="width:150px" />
        <button class="btn btn-primary btn-sm" @click="load">查询</button>
        <button class="btn btn-outline btn-sm" @click="phone='';status='';load()">重置</button>
      </div>
      <div class="table-wrap">
        <table>
          <thead><tr><th>预约号</th><th>商户</th><th>门店</th><th>联系人</th><th>电话</th><th>人数</th><th>日期</th><th>时段</th><th>状态</th><th>操作</th></tr></thead>
          <tbody>
            <tr v-for="r in list" :key="r.id">
              <td style="font-family:monospace;font-size:12px;">{{ r.reservationNo }}</td>
              <td><span class="tag tag-gray">{{ getMerchantNameByStore(r.storeId) }}</span></td>
              <td><span class="tag tag-gray">{{ getStoreName(r.storeId) }}</span></td>
              <td>{{ r.name }}</td><td>{{ r.phone }}</td><td>{{ r.peopleCount }}人</td>
              <td>{{ r.reservationDate }}</td><td>{{ r.reservationTime }}</td>
              <td><span class="tag" :class="r.status==1?'tag-green':r.status==0?'tag-orange':'tag-gray'">{{ RESV_ST[r.status] }}</span></td>
              <td class="flex">
                <template v-if="r.status==0">
                  <button class="btn btn-success btn-sm" @click="setStatus(r.id,1)">确认</button>
                  <button class="btn btn-danger btn-sm" @click="setStatus(r.id,4)">拒绝</button>
                </template>
                <template v-if="r.status==1">
                  <button class="btn btn-success btn-sm" @click="setStatus(r.id,3)">完成</button>
                  <button class="btn btn-danger btn-sm" @click="setStatus(r.id,2)">取消</button>
                </template>
              </td>
            </tr>
          </tbody>
        </table>
        <div v-if="!list.length" class="empty">暂无数据</div>
        <Pagination :page="page" :page-size="pageSize" :total="total" @change="p => { page = p; load() }" @sizeChange="s => { pageSize = s; page = 1; load() }" />
      </div>
    </div>
    <div v-if="toast" class="toast">{{ toast }}</div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { get, put } from '../api/request'
import Pagination from '../components/Pagination.vue'
import SearchSelect from '../components/SearchSelect.vue'
const RESV_ST = {0:'待确认',1:'已确认',2:'已取消',3:'已完成',4:'已拒绝'}
const list = ref([]); const merchantId = ref(''); const storeId = ref(''); const merchants = ref([]); const stores = ref([]); const phone = ref(''); const status = ref(''); const toast = ref('')
const page = ref(1)
const pageSize = ref(10)
const total = ref(0); const storeMap = ref({}); const merchantMap = ref({})
const merchantOptions = computed(() => {
  return [{ label: '全部商户', value: '' }, ...(merchants.value || []).map(m => ({ label: m.name, value: m.id }))]
})
const storeOptions = computed(() => {
  return [{ label: '全部门店', value: '' }, ...(stores.value || []).map(s => ({ label: s.name, value: s.id }))]
})
const statusOptions = [{ label: '全部状态', value: '' }, { label: '待确认', value: 0 }, { label: '已确认', value: 1 }, { label: '已取消', value: 2 }, { label: '已完成', value: 3 }, { label: '已拒绝', value: 4 }]
function getStoreName(id) { return storeMap.value[id] || ('门店'+id) }
async function load() {
  try {
    const params = new URLSearchParams({page:page.value,pageSize:10})
    if (phone.value) params.set('phone', phone.value)
    if (status.value !== '') params.set('status', status.value)
    if (storeId.value) params.set('storeId', storeId.value)
    if (merchantId.value) params.set('merchantId', merchantId.value)
    const d = await get('/admin/reservation/page?'+params)
    list.value = d.records || []
    total.value = d.total || 0
    stores.value = await get('/store/admin/list') || []
    stores.value.forEach(s => storeMap.value[s.id] = s.name)
    merchants.value = await get('/admin/merchant/list') || []
    merchants.value.forEach(m => merchantMap.value[m.id] = m.name)
    stores.value.forEach(s => { storeMap.value[s.id] = s.name; storeMap.value[s.id + '_merchant'] = s.merchantId })

    merchants.value.forEach(m => merchantMap.value[m.id] = m.name)
  } catch(e){ showToast(e.message) }
}
async function setStatus(id, st) {
  try { await put(`/admin/reservation/status?id=${id}&status=${st}`); showToast('操作成功'); load() } catch(e){ showToast(e.message) }
}
function onMerchantChange(val) { merchantId.value = val; storeId.value = ''; page.value = 1; load() }
function getMerchantNameByStore(sid) {
  const mid = storeMap.value[sid + '_merchant']
  return merchantMap.value[mid] || '-'
}
function showToast(msg) { toast.value=msg; setTimeout(()=>toast.value='',2500) }
onMounted(load)
</script>

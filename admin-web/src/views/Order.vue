<template>
  <div>
    <div class="page-header"><div><div class="page-title">订单管理</div><div class="page-desc">查看与处理订单</div></div></div>
    <div class="card">
      <div class="toolbar">
        <SearchSelect :model-value="merchantId" :options="merchantOptions" placeholder="全部商户" @update:modelValue="onMerchantChange" style="width:180px" />
        <SearchSelect v-model="storeId" :options="storeOptions" placeholder="全部门店" style="width:180px" />
        <input class="form-control" v-model="keyword" placeholder="搜索订单号" @keyup.enter="load" />
        <SearchSelect v-model="status" :options="statusOptions" placeholder="全部状态" style="width:150px" />
        <button class="btn btn-primary btn-sm" @click="load">查询</button>
        <button class="btn btn-outline btn-sm" @click="keyword='';status='';load()">重置</button>
      </div>
      <div class="table-wrap">
        <table>
          <thead><tr><th>订单号</th><th>商户</th><th>门店</th><th>金额</th><th>支付</th><th>状态</th><th>时间</th><th>操作</th></tr></thead>
          <tbody>
            <tr v-for="r in list" :key="r.id">
              <td style="font-family:monospace;font-size:12px;">{{ r.orderNo }}</td>
              <td><span class="tag tag-gray">{{ getMerchantNameByStore(r.storeId) }}</span></td>
              <td><span class="tag tag-gray">{{ getStoreName(r.storeId) }}</span></td>
              <td><strong>&yen;{{ r.payAmount }}</strong></td>
              <td>{{ r.payStatus==1?'已支付':'待支付' }}</td>
              <td><span class="tag" :class="r.orderStatus==3?'tag-green':r.orderStatus==4?'tag-red':'tag-orange'">{{ ORDER_ST[r.orderStatus] }}</span></td>
              <td style="font-size:12px;">{{ (r.createTime||'').replace('T',' ').slice(0,16) }}</td>
              <td class="flex">
                <button v-if="r.orderStatus==0" class="btn btn-success btn-sm" @click="setStatus(r.id,1)">确认</button>
                <button v-if="r.orderStatus==1" class="btn btn-warning btn-sm" @click="setStatus(r.id,2)">制作中</button>
                <button v-if="r.orderStatus==2" class="btn btn-success btn-sm" @click="setStatus(r.id,3)">完成</button>
                <button v-if="r.orderStatus<=1" class="btn btn-danger btn-sm" @click="setStatus(r.id,4)">取消</button>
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
const ORDER_ST = {0:'待确认',1:'已确认',2:'制作中',3:'已完成',4:'已取消'}
const list = ref([]); const merchantId = ref(''); const storeId = ref(''); const merchants = ref([]); const stores = ref([]); const keyword = ref(''); const status = ref(''); const toast = ref('')
const page = ref(1)
const pageSize = ref(10)
const total = ref(0); const storeMap = ref({}); const merchantMap = ref({})
const merchantOptions = computed(() => {
  return [{ label: '全部商户', value: '' }, ...(merchants.value || []).map(m => ({ label: m.name, value: m.id }))]
})
const storeOptions = computed(() => {
  return [{ label: '全部门店', value: '' }, ...(stores.value || []).map(s => ({ label: s.name, value: s.id }))]
})
const statusOptions = [{ label: '全部状态', value: '' }, { label: '待确认', value: 0 }, { label: '已确认', value: 1 }, { label: '制作中', value: 2 }, { label: '已完成', value: 3 }, { label: '已取消', value: 4 }]
function getStoreName(id) { return storeMap.value[id] || ('门店'+id) }
async function load() {
  try {
    const params = new URLSearchParams({page:page.value,pageSize:10})
    if (keyword.value) params.set('orderNo', keyword.value)
    if (status.value !== '') params.set('orderStatus', status.value)
    if (storeId.value) params.set('storeId', storeId.value)
    if (merchantId.value) params.set('merchantId', merchantId.value)
    const d = await get('/admin/order/page?'+params)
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
  if (st==4 && !confirm('确定取消该订单？')) return
  try { await put(`/admin/order/status?id=${id}&status=${st}`); showToast('操作成功'); load() } catch(e){ showToast(e.message) }
}
function onMerchantChange(val) { merchantId.value = val; storeId.value = ''; page.value = 1; load() }
function getMerchantNameByStore(sid) {
  const mid = storeMap.value[sid + '_merchant']
  return merchantMap.value[mid] || '-'
}
function showToast(msg) { toast.value=msg; setTimeout(()=>toast.value='',2500) }
onMounted(load)
</script>

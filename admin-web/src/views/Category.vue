<template>
  <div>
    <div class="page-header">
      <div><div class="page-title">分类管理</div><div class="page-desc">管理菜品分类</div></div>
      <button class="btn btn-primary btn-sm" @click="openEdit()">+ 新增分类</button>
    </div>
    <div class="card">
      <div class="table-wrap">
        <table>
          <thead><tr><th>ID</th><th>门店</th><th>名称</th><th>排序</th><th>状态</th><th>操作</th></tr></thead>
          <tbody>
            <tr v-for="r in list" :key="r.id">
              <td>{{ r.id }}</td><td><span class="tag tag-gray">{{ getStoreName(r.storeId) }}</span></td>
              <td><strong>{{ r.name }}</strong></td><td>{{ r.sort||0 }}</td>
              <td><span class="tag" :class="r.status==1?'tag-green':'tag-red'">{{ r.status==1?'启用':'禁用' }}</span></td>
              <td class="flex">
                <button class="btn btn-outline btn-sm" @click="openEdit(r)">编辑</button>
                <button class="btn btn-danger btn-sm" @click="remove(r.id)">删除</button>
              </td>
            </tr>
          </tbody>
        </table>
        <div v-if="!list.length" class="empty">暂无数据</div>
      </div>
    </div>
    <div v-if="showModal" class="modal-mask" @click.self="showModal=false">
      <div class="modal" style="width:400px">
        <div class="modal-title">{{ editData.id?'编辑分类':'新增分类' }}</div>
        <div class="form-group"><label>分类名称</label><input class="form-control" v-model="editData.name" /></div>
        <div class="form-row">
          <div class="form-group"><label>排序</label><input class="form-control" type="number" v-model="editData.sort" /></div>
          <div class="form-group"><label>状态</label>
            <select class="form-control" v-model="editData.status"><option :value="1">启用</option><option :value="0">禁用</option></select>
          </div>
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
const list = ref([]); const showModal = ref(false); const toast = ref(''); const editData = ref({}); const storeMap = ref({}); const merchantMap = ref({})
function getStoreName(id) { return storeMap.value[id] || ('门店'+id) }
async function load() {
  try {
    list.value = await get('/admin/category/list')
    const stores = await get('/store/admin/list')
    stores.forEach(s => { storeMap.value[s.id] = s.name; storeMap.value[s.id + '_merchant'] = s.merchantId })
    const merchants = await get('/admin/merchant/list')
    merchants.forEach(m => merchantMap.value[m.id] = m.name)
  } catch(e){ showToast(e.message) }
}
function openEdit(r) { editData.value = r ? {...r} : { sort:0, status:1 }; showModal.value = true }
async function save() {
  if (!editData.value.name) return showToast('请输入分类名称')
  try { await post('/admin/category/save', editData.value); showToast('保存成功'); showModal.value=false; load() } catch(e){ showToast(e.message) }
}
async function remove(id) { if(!confirm('确定删除？'))return; try{ await del('/admin/category/delete?id='+id); showToast('已删除'); load() }catch(e){ showToast(e.message) } }
function showToast(msg) { toast.value=msg; setTimeout(()=>toast.value='',2500) }
onMounted(load)
</script>

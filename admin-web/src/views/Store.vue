<template>
  <div>
    <div class="page-header">
      <div><div class="page-title">门店管理</div><div class="page-desc">管理门店信息</div></div>
      <button class="btn btn-primary btn-sm" @click="openEdit()">+ 新增门店</button>
    </div>
    <div class="card">
      <div class="toolbar">
        <select class="form-control" v-model="merchantId" @change="load" style="width:160px">
          <option value="">全部商户</option>
          <option v-for="m in merchants" :key="m.id" :value="m.id">{{ m.name }}</option>
        </select>
        <button class="btn btn-primary btn-sm" @click="load">查询</button>
        <button class="btn btn-outline btn-sm" @click="merchantId=''; load()">重置</button>
      </div>
      <div class="table-wrap">
        <table>
          <thead><tr><th>ID</th><th>商户</th><th>门店名称</th><th>电话</th><th>地址</th><th>营业时间</th><th>状态</th><th>操作</th></tr></thead>
          <tbody>
            <tr v-for="r in list" :key="r.id">
              <td>{{ r.id }}</td><td><span class="tag tag-gray">{{ getMerchantName(r.merchantId) }}</span></td><td><strong>{{ r.name }}</strong></td><td>{{ r.phone||'-' }}</td>
              <td>{{ r.address||'-' }}</td><td>{{ r.businessHours||'-' }}</td>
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
      <div class="modal">
        <div class="modal-title">{{ editData.id?'编辑门店':'新增门店' }}</div>
        <div class="form-row">
          <div class="form-group"><label>门店名称</label><input class="form-control" v-model="editData.name" /></div>
          <div class="form-group"><label>电话</label><input class="form-control" v-model="editData.phone" /></div>
        </div>
        <div class="form-group"><label>地址</label><input class="form-control" v-model="editData.address" /></div>
        <div class="form-row">
          <div class="form-group"><label>纬度</label><input class="form-control" v-model="editData.lat" /></div>
          <div class="form-group"><label>经度</label><input class="form-control" v-model="editData.lng" /></div>
        </div>
        <div class="form-row">
          <div class="form-group"><label>营业时间</label><input class="form-control" v-model="editData.businessHours" /></div>
          <div class="form-group"><label>公告</label><input class="form-control" v-model="editData.notice" /></div>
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
const list = ref([]); const showModal = ref(false); const toast = ref(''); const editData = ref({})
const merchantId = ref(''); const merchants = ref([]); const merchantMap = ref({})
async function load() { try { list.value = await get('/store/admin/list') } catch(e){ showToast(e.message) } }
function openEdit(r) { editData.value = r ? {...r} : { status:1 }; showModal.value = true }
async function save() {
  if (!editData.value.name) return showToast('请输入门店名称')
  try { await post('/store/admin/save', editData.value); showToast('保存成功'); showModal.value=false; load() } catch(e){ showToast(e.message) }
}
async function remove(id) { if(!confirm('确定删除？'))return; try{ await del('/store/admin/delete?id='+id); showToast('已删除'); load() }catch(e){ showToast(e.message) } }
function showToast(msg) { toast.value=msg; setTimeout(()=>toast.value='',2500) }
onMounted(load)
</script>

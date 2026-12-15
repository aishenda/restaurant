<template>
  <div>
    <div class="page-header">
      <div><div class="page-title">角色管理</div><div class="page-desc">管理自定义角色</div></div>
      <button class="btn btn-primary btn-sm" @click="openEdit()">+ 新增角色</button>
    </div>
    <div class="card">
      <div class="table-wrap">
        <table>
          <thead><tr><th>ID</th><th>角色标识</th><th>角色名称</th><th>状态</th><th>操作</th></tr></thead>
          <tbody>
            <tr v-for="r in list" :key="r.id">
              <td>{{ r.id }}</td>
              <td><code>{{ r.roleKey }}</code></td>
              <td><strong>{{ r.roleName }}</strong></td>
              <td><span class="tag" :class="r.status==1?'tag-green':'tag-red'">{{ r.status==1?'启用':'禁用' }}</span></td>
              <td class="flex">
                <button class="btn btn-outline btn-sm" @click="openEdit(r)">编辑</button>
                <button class="btn btn-danger btn-sm" @click="remove(r.id)">删除</button>
              </td>
            </tr>
          </tbody>
        </table>
        <div v-if="!list.length" class="empty">暂无角色</div>
        <Pagination :page="page" :page-size="pageSize" :total="total" @change="p => { page = p; load() }" @sizeChange="s => { pageSize = s; page = 1; load() }" />
      </div>
    </div>
    <div v-if="showModal" class="modal-mask" @click.self="showModal=false">
      <div class="modal" style="width:400px">
        <div class="modal-title">{{ editData.id ? '编辑角色' : '新增角色' }}</div>
        <div class="form-row">
          <div class="form-group"><label>角色标识</label><input class="form-control" v-model="editData.roleKey" /></div>
          <div class="form-group"><label>角色名称</label><input class="form-control" v-model="editData.roleName" /></div>
        </div>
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
const list = ref([]); const showModal = ref(false); const toast = ref('')
const page = ref(1)
const total = ref(0)
const pageSize = ref(10); const editData = ref({})
async function load() { try { const data = await get('/admin/role/list')
    renderPage() } catch (e) { showToast(e.message) } }
function openEdit(r) { editData.value = r ? { ...r } : { status: 1, permissions: '[]' }; showModal.value = true }
async function save() {
  if (!editData.value.roleKey) return showToast('请输入角色标识')
  if (!editData.value.roleName) return showToast('请输入角色名称')
  try { await post('/admin/role/save', editData.value); showToast('保存成功'); showModal.value = false; load() } catch (e) { showToast(e.message) }
}
async function remove(id) {
  if (!confirm('确定删除？')) return
  try { await del('/admin/role/delete?id=' + id); showToast('已删除'); load() } catch (e) { showToast(e.message) }
}
const allData = ref([])
function renderPage() {
  total.value = (allData.value || []).length
  list.value = (allData.value || []).slice((page.value - 1) * pageSize, page.value * pageSize.value)
}
function showToast(msg) { toast.value = msg; setTimeout(() => toast.value = '', 2500) }
onMounted(load)
</script>

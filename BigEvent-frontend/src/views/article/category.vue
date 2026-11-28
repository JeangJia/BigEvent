<script setup lang="ts">
import { computed, onMounted, reactive, ref, watch } from 'vue'
import { useRouter } from 'vue-router'

import { ElMessage, ElMessageBox, type FormInstance } from 'element-plus'

import { articleListService } from '@/api/article'
import {
    categoryAddService,
    categoryDeleteService,
    categoryDetailService,
    categoryListService,
    categoryUpdateService,
    type Category,
} from '@/api/category'

const router = useRouter()

const list = ref<Category[]>([])
const loading = ref(false)
const saving = ref(false)
const dialogVisible = ref(false)
const formRef = ref<FormInstance>()

const form = reactive<Category>({
    categoryName: '',
    categoryAlias: '',
})

const isEdit = computed(() => form.id !== undefined)

// 新增时：别名单向跟随分类名称（编辑模式不跟，避免把已有别名覆盖掉）
watch(
    () => form.categoryName,
    (val) => {
        if (!isEdit.value) form.categoryAlias = val
    },
)

const rules = {
    categoryName: [{ required: true, message: '请输入分类名称', trigger: 'blur' }],
    categoryAlias: [{ required: true, message: '请输入分类别名', trigger: 'blur' }],
}

const load = async () => {
    loading.value = true
    try {
        const res = await categoryListService()
        list.value = res.data.data
    } finally {
        loading.value = false
    }
}

const resetForm = () => {
    form.id = undefined
    form.categoryName = ''
    form.categoryAlias = ''
    formRef.value?.clearValidate()
}

const openAdd = () => {
    resetForm()
    dialogVisible.value = true
}

// 编辑前先查一次详情，保证拿到的是最新数据
const openEdit = async (row: Category) => {
    const res = await categoryDetailService(row.id as number)
    Object.assign(form, res.data.data)
    dialogVisible.value = true
    formRef.value?.clearValidate()
}

const submit = async () => {
    if (!formRef.value) return
    try {
        await formRef.value.validate()
    } catch {
        return
    }
    saving.value = true
    try {
        if (isEdit.value) {
            await categoryUpdateService({ ...form })
            ElMessage.success('修改成功')
        } else {
            await categoryAddService({ categoryName: form.categoryName, categoryAlias: form.categoryAlias })
            ElMessage.success('添加成功')
        }
        dialogVisible.value = false
        load()
    } finally {
        saving.value = false
    }
}

const remove = async (row: Category) => {
    // 先查这个分类下还有多少文章（pageSize=1，只要 total）
    const countRes = await articleListService({
        pageNum: 1,
        pageSize: 1,
        categoryId: row.id,
    })
    const count = countRes.data.data.total

    if (count > 0) {
        try {
            await ElMessageBox.confirm(
                `「${row.categoryName}」下还有 ${count} 篇文章，需要先处理这些文章才能删除分类。`,
                '无法删除',
                {
                    type: 'warning',
                    confirmButtonText: '去文章管理',
                    cancelButtonText: '知道了',
                },
            )
        } catch {
            return
        }
        router.push({ path: '/article/manage', query: { categoryId: String(row.id) } })
        return
    }

    try {
        await ElMessageBox.confirm(`确定删除分类「${row.categoryName}」吗？`, '提示', {
            type: 'warning',
        })
    } catch {
        return
    }

    try {
        await categoryDeleteService(row.id as number)
        ElMessage.success('删除成功')
        load()
    } catch {
        // 失败提示（如"该分类下还有文章"）已由响应拦截器统一弹出，这里不再重复提示
    }
}

onMounted(load)
</script>

<template>
    <el-card shadow="never">
        <div class="toolbar">
            <span class="card-title">文章分类</span>
            <el-button type="primary" @click="openAdd">添加分类</el-button>
        </div>

        <el-table v-loading="loading" :data="list" border stripe>
            <el-table-column prop="categoryName" label="分类名称" min-width="160" />
            <el-table-column prop="categoryAlias" label="分类别名" min-width="160" />
            <el-table-column prop="createTime" label="创建时间" width="180" />
            <el-table-column label="操作" width="160" fixed="right">
                <template #default="{ row }">
                    <el-button link type="primary" @click="openEdit(row as Category)">编辑</el-button>
                    <el-button link type="danger" @click="remove(row as Category)">删除</el-button>
                </template>
            </el-table-column>
            <template #empty>暂无分类，先添加一个吧</template>
        </el-table>
    </el-card>

    <el-dialog
        v-model="dialogVisible"
        :title="isEdit ? '编辑分类' : '添加分类'"
        width="420px"
        @closed="resetForm"
    >
        <el-form ref="formRef" :model="form" :rules="rules" label-width="88px">
            <el-form-item label="分类名称" prop="categoryName">
                <el-input v-model="form.categoryName" placeholder="如：前端" clearable />
            </el-form-item>
            <el-form-item label="分类别名" prop="categoryAlias">
                <el-input v-model="form.categoryAlias" placeholder="如：frontend" clearable />
            </el-form-item>
        </el-form>
        <template #footer>
            <el-button @click="dialogVisible = false">取消</el-button>
            <el-button type="primary" :loading="saving" @click="submit">确定</el-button>
        </template>
    </el-dialog>
</template>

<style scoped>
.toolbar {
    display: flex;
    align-items: center;
    justify-content: space-between;
    margin-bottom: 16px;
}

.card-title {
    font-size: 16px;
    font-weight: 600;
    color: #303133;
}
</style>

<script setup lang="ts">
import { computed, onMounted, reactive, ref } from 'vue'
import { useRoute } from 'vue-router'

import { ElMessage, ElMessageBox, type FormInstance } from 'element-plus'

import {
    articleAddService,
    articleDeleteService,
    articleDetailService,
    articleListService,
    articleUpdateService,
    type Article,
} from '@/api/article'
import { categoryListService, type Category } from '@/api/category'

// 模板里直接写 https:// 会让 vue-tsc 把 // 当成行注释，进而误报一堆类型错误
const IMG_PLACEHOLDER = 'https://...'

const list = ref<Article[]>([])
const categories = ref<Category[]>([])
const loading = ref(false)
const saving = ref(false)
const dialogVisible = ref(false)
const formRef = ref<FormInstance>()

// 详情弹窗
const detailVisible = ref(false)
const detailLoading = ref(false)
const detail = ref<Article | null>(null)

const query = reactive({
    pageNum: 1,
    pageSize: 10,
    categoryId: undefined as number | undefined,
    state: '',
})

const total = ref(0)

const articleForm = reactive({
    id: undefined as number | undefined,
    title: '',
    content: '',
    coverImg: '',
    state: '已发布',
    categoryId: undefined as number | undefined,
})

const isEdit = computed(() => articleForm.id !== undefined)

const rules = {
    title: [
        { required: true, message: '请输入文章标题', trigger: 'blur' },
        // 与后端 Rule.ARTICLE_TITLE_REGEX 保持一致：1-20 位且不含空格
        { pattern: /^\S{1,20}$/, message: '标题 1-20 位且不能包含空格', trigger: 'blur' },
    ],
    categoryId: [{ required: true, message: '请选择文章分类', trigger: 'change' }],
    // 封面选填：空值不校验，填了才要求是合法链接
    coverImg: [{ type: 'url', message: '请输入合法的图片链接', trigger: 'blur' }],
    content: [{ required: true, message: '请输入文章内容', trigger: 'blur' }],
    state: [{ required: true, message: '请选择发布状态', trigger: 'change' }],
}

const categoryName = (id?: number) =>
    categories.value.find((item) => item.id === id)?.categoryName || '-'

const load = async () => {
    loading.value = true
    try {
        const res = await articleListService({
            pageNum: query.pageNum,
            pageSize: query.pageSize,
            categoryId: query.categoryId,
            state: query.state || undefined,
        })
        list.value = res.data.data.records
        total.value = res.data.data.total
    } finally {
        loading.value = false
    }
}

const loadCategories = async () => {
    const res = await categoryListService()
    categories.value = res.data.data
}

const search = () => {
    query.pageNum = 1
    load()
}

const resetQuery = () => {
    query.categoryId = undefined
    query.state = ''
    search()
}

const resetForm = () => {
    articleForm.id = undefined
    articleForm.title = ''
    articleForm.content = ''
    articleForm.coverImg = ''
    articleForm.state = '已发布'
    articleForm.categoryId = undefined
    formRef.value?.clearValidate()
}

const openAdd = () => {
    resetForm()
    dialogVisible.value = true
}

const openEdit = (row: Article) => {
    Object.assign(articleForm, row)
    dialogVisible.value = true
    formRef.value?.clearValidate()
}

// 查看详情：列表里只有摘要字段，正文和封面要走详情接口拿
const openDetail = async (row: Article) => {
    detailVisible.value = true
    detailLoading.value = true
    detail.value = null
    try {
        const res = await articleDetailService(row.id as number)
        detail.value = res.data.data
    } finally {
        detailLoading.value = false
    }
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
            await articleUpdateService({ ...articleForm })
            ElMessage.success('修改成功')
        } else {
            await articleAddService({ ...articleForm })
            ElMessage.success('添加成功')
        }
        dialogVisible.value = false
        load()
    } finally {
        saving.value = false
    }
}

const remove = async (row: Article) => {
    try {
        await ElMessageBox.confirm(`确定删除文章「${row.title}」吗？`, '提示', { type: 'warning' })
    } catch {
        return
    }
    await articleDeleteService(row.id as number)
    ElMessage.success('删除成功')
    // 删掉当前页最后一条时回退一页，避免停在空列表
    if (list.value.length === 1 && query.pageNum > 1) {
        query.pageNum -= 1
    }
    load()
}

const route = useRoute()

onMounted(() => {
    // 从分类页跳过来时带上 categoryId，直接按该分类筛选
    const cid = Number(route.query.categoryId)
    if (cid) query.categoryId = cid
    loadCategories()
    load()
})
</script>

<template>
    <el-card shadow="never">
        <div class="toolbar">
            <div class="filters">
                <el-select
                    v-model="query.categoryId"
                    placeholder="全部分类"
                    clearable
                    style="width: 160px"
                    @change="search"
                >
                    <el-option
                        v-for="item in categories"
                        :key="item.id"
                        :label="item.categoryName"
                        :value="item.id as number"
                    />
                </el-select>
                <el-select
                    v-model="query.state"
                    placeholder="全部状态"
                    clearable
                    style="width: 140px"
                    @change="search"
                >
                    <el-option label="已发布" value="已发布" />
                    <el-option label="草稿" value="草稿" />
                </el-select>
                <el-button type="primary" @click="search">搜索</el-button>
                <el-button @click="resetQuery">重置</el-button>
            </div>
            <el-button type="primary" @click="openAdd">发布文章</el-button>
        </div>

        <el-table v-loading="loading" :data="list" border stripe>
            <el-table-column prop="title" label="文章标题" min-width="180" show-overflow-tooltip />
            <el-table-column label="分类" width="120">
                <template #default="{ row }">{{ categoryName(row.categoryId) }}</template>
            </el-table-column>
            <el-table-column label="状态" width="100">
                <template #default="{ row }">
                    <el-tag :type="row.state === '已发布' ? 'success' : 'warning'" effect="light">
                        {{ row.state }}
                    </el-tag>
                </template>
            </el-table-column>
            <el-table-column prop="createTime" label="创建时间" width="180" />
            <el-table-column prop="updateTime" label="更新时间" width="180" />
            <el-table-column label="操作" width="190" fixed="right">
                <template #default="{ row }">
                    <el-button link type="primary" @click="openDetail(row as Article)">查看</el-button>
                    <el-button link type="primary" @click="openEdit(row as Article)">编辑</el-button>
                    <el-button link type="danger" @click="remove(row as Article)">删除</el-button>
                </template>
            </el-table-column>
            <template #empty>暂无文章，点右上角发布一篇</template>
        </el-table>

        <el-pagination
            v-model:current-page="query.pageNum"
            v-model:page-size="query.pageSize"
            class="pager"
            background
            layout="total, sizes, prev, pager, next"
            :page-sizes="[5, 10, 20, 50]"
            :total="total"
            @current-change="load"
            @size-change="search"
        />
    </el-card>

    <el-dialog
        v-model="dialogVisible"
        :title="isEdit ? '编辑文章' : '发布文章'"
        width="640px"
        @closed="resetForm"
    >
        <el-form ref="formRef" :model="articleForm" :rules="rules" label-width="88px">
            <el-form-item label="文章标题" prop="title">
                <el-input
                    v-model="articleForm.title"
                    maxlength="20"
                    show-word-limit
                    placeholder="1-20 位"
                />
            </el-form-item>
            <el-form-item label="文章分类" prop="categoryId">
                <el-select
                    v-model="articleForm.categoryId"
                    placeholder="请选择分类"
                    style="width: 100%"
                >
                    <el-option
                        v-for="item in categories"
                        :key="item.id"
                        :label="item.categoryName"
                        :value="item.id as number"
                    />
                </el-select>
            </el-form-item>
            <el-form-item label="封面图片" prop="coverImg">
                <el-input
                    v-model="articleForm.coverImg"
                    :placeholder="IMG_PLACEHOLDER"
                    clearable
                />
            </el-form-item>
            <el-form-item label="文章状态" prop="state">
                <el-radio-group v-model="articleForm.state">
                    <el-radio value="已发布">已发布</el-radio>
                    <el-radio value="草稿">草稿</el-radio>
                </el-radio-group>
            </el-form-item>
            <el-form-item label="文章内容" prop="content">
                <el-input
                    v-model="articleForm.content"
                    type="textarea"
                    :rows="6"
                    placeholder="写点什么…"
                />
            </el-form-item>
        </el-form>
        <template #footer>
            <el-button @click="dialogVisible = false">取消</el-button>
            <el-button type="primary" :loading="saving" @click="submit">确定</el-button>
        </template>
    </el-dialog>

    <el-dialog v-model="detailVisible" title="文章详情" width="640px">
        <div v-loading="detailLoading" class="detail">
            <el-descriptions v-if="detail" :column="2" border>
                <el-descriptions-item label="标题">
                    {{ detail.title }}
                </el-descriptions-item>
                <el-descriptions-item label="分类">
                    {{ categoryName(detail.categoryId) }}
                </el-descriptions-item>
                <el-descriptions-item label="状态">
                    <el-tag :type="detail.state === '已发布' ? 'success' : 'warning'" effect="light">
                        {{ detail.state }}
                    </el-tag>
                </el-descriptions-item>
                <el-descriptions-item label="创建时间">
                    {{ detail.createTime }}
                </el-descriptions-item>
                <el-descriptions-item label="更新时间" :span="2">
                    {{ detail.updateTime }}
                </el-descriptions-item>
                <el-descriptions-item label="封面" :span="2">
                    <el-image
                        v-if="detail.coverImg"
                        :src="detail.coverImg"
                        fit="cover"
                        class="cover"
                        :preview-src-list="[detail.coverImg]"
                        preview-teleported
                    />
                    <span v-else>-</span>
                </el-descriptions-item>
                <el-descriptions-item label="内容" :span="2">
                    <div class="content">{{ detail.content }}</div>
                </el-descriptions-item>
            </el-descriptions>
        </div>
        <template #footer>
            <el-button @click="detailVisible = false">关闭</el-button>
        </template>
    </el-dialog>
</template>

<style scoped>
.toolbar {
    display: flex;
    align-items: center;
    justify-content: space-between;
    gap: 12px;
    margin-bottom: 16px;
    flex-wrap: wrap;
}

.filters {
    display: flex;
    align-items: center;
    gap: 12px;
    flex-wrap: wrap;
}

.pager {
    margin-top: 16px;
    justify-content: flex-end;
}

.detail {
    min-height: 140px;
}

.cover {
    width: 160px;
    height: 100px;
    border-radius: 6px;
}

.content {
    white-space: pre-wrap;
    line-height: 1.7;
}
</style>

<script setup lang="ts">
import { computed, onMounted, ref, watch } from 'vue'

import { Refresh, Search } from '@element-plus/icons-vue'

import { articleListAllService, type Article } from '@/api/article'

const list = ref<Article[]>([])
const loading = ref(false)
const keyword = ref('')

const viewVisible = ref(false)
const current = ref<Article | null>(null)

const pageNum = ref(1)
const pageSize = ref(10)

// 更新时间倒序（后端已排过，这里再兜一层，避免旧接口返回顺序不一致）
const sorted = computed(() =>
    [...list.value].sort((a, b) => (b.updateTime || '').localeCompare(a.updateTime || '')),
)

// 接口一次返回全量，搜索和分页都放在前端做
const filtered = computed(() => {
    const kw = keyword.value.trim()
    if (!kw) return sorted.value
    return sorted.value.filter(
        (item) =>
            item.title.includes(kw) ||
            item.content.includes(kw) ||
            (item.createUserName || '').includes(kw),
    )
})

const paged = computed(() => {
    const start = (pageNum.value - 1) * pageSize.value
    return filtered.value.slice(start, start + pageSize.value)
})

watch(keyword, () => {
    pageNum.value = 1
})

// 切换每页条数后，当前页可能超出总页数，拉回到最后一页
watch([pageSize, () => filtered.value.length], () => {
    const maxPage = Math.max(1, Math.ceil(filtered.value.length / pageSize.value))
    if (pageNum.value > maxPage) pageNum.value = maxPage
})

const load = async () => {
    loading.value = true
    try {
        const res = await articleListAllService()
        list.value = res.data.data
    } finally {
        loading.value = false
    }
}

const openView = (row: Article) => {
    current.value = row
    viewVisible.value = true
}

onMounted(load)
</script>

<template>
    <el-card shadow="never">
        <div class="toolbar">
            <div class="filters">
                <el-input
                    v-model="keyword"
                    :prefix-icon="Search"
                    placeholder="搜索标题、内容或作者"
                    clearable
                    style="width: 240px"
                />
                <el-button :icon="Refresh" @click="load">刷新</el-button>
            </div>
            <span class="count">仅展示已发布 · 共 {{ filtered.length }} 篇</span>
        </div>

        <el-table v-loading="loading" :data="paged" border stripe>
            <el-table-column prop="title" label="文章标题" min-width="180" show-overflow-tooltip />
            <el-table-column prop="content" label="内容" min-width="260" show-overflow-tooltip />
            <el-table-column label="作者" width="120">
                <template #default="{ row }">{{ row.createUserName || '-' }}</template>
            </el-table-column>
            <el-table-column prop="createTime" label="创建时间" width="180" />
            <el-table-column prop="updateTime" label="更新时间" width="180" />
            <el-table-column label="操作" width="90" fixed="right">
                <template #default="{ row }">
                    <el-button link type="primary" @click="openView(row as Article)">查看</el-button>
                </template>
            </el-table-column>
            <template #empty>暂无已发布文章</template>
        </el-table>

        <el-pagination
            v-model:current-page="pageNum"
            v-model:page-size="pageSize"
            class="pager"
            background
            layout="total, sizes, prev, pager, next"
            :page-sizes="[5, 10, 20, 50]"
            :total="filtered.length"
        />
    </el-card>

    <el-dialog v-model="viewVisible" :title="current?.title" width="720px">
        <div v-if="current" class="detail">
            <div class="meta">
                <span>作者：{{ current.createUserName || '-' }}</span>
                <span>发布时间：{{ current.createTime }}</span>
                <span>更新时间：{{ current.updateTime }}</span>
            </div>
            <el-image
                v-if="current.coverImg"
                :src="current.coverImg"
                fit="cover"
                class="cover"
                :preview-src-list="[current.coverImg]"
                preview-teleported
            />
            <div class="content">{{ current.content }}</div>
        </div>
        <template #footer>
            <el-button @click="viewVisible = false">关闭</el-button>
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

.count {
    font-size: 13px;
    color: #909399;
}

.pager {
    margin-top: 16px;
    justify-content: flex-end;
}

.meta {
    display: flex;
    gap: 20px;
    flex-wrap: wrap;
    font-size: 13px;
    color: #909399;
    margin-bottom: 16px;
}

.cover {
    width: 100%;
    max-height: 260px;
    border-radius: 8px;
    margin-bottom: 16px;
}

.content {
    white-space: pre-wrap;
    line-height: 1.8;
    color: #303133;
}
</style>

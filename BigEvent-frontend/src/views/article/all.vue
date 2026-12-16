<script setup lang="ts">
import { onMounted, reactive, ref } from 'vue'

import { Refresh, Search } from '@element-plus/icons-vue'

import { articleListAllService, type Article } from '@/api/article'

const list = ref<Article[]>([])
const loading = ref(false)
const keyword = ref('')
const total = ref(0)

const viewVisible = ref(false)
const current = ref<Article | null>(null)

// 搜索与分页都交给后端，避免一次拉全量
const query = reactive({
    pageNum: 1,
    pageSize: 10,
})

const load = async () => {
    loading.value = true
    try {
        const res = await articleListAllService({
            pageNum: query.pageNum,
            pageSize: query.pageSize,
            keyword: keyword.value.trim() || undefined,
        })
        list.value = res.data.data.records
        total.value = res.data.data.total
    } finally {
        loading.value = false
    }
}

const search = () => {
    query.pageNum = 1
    load()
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
                    @keyup.enter="search"
                    @clear="search"
                />
                <el-button type="primary" @click="search">搜索</el-button>
                <el-button :icon="Refresh" @click="load">刷新</el-button>
            </div>
            <span class="count">仅展示已发布 · 共 {{ total }} 篇</span>
        </div>

        <el-table v-loading="loading" :data="list" border stripe>
            <el-table-column prop="title" label="文章标题" min-width="180" show-overflow-tooltip />
            <el-table-column prop="content" label="内容" min-width="260" show-overflow-tooltip />
            <el-table-column label="作者" width="120">
                <template #default="{ row }">{{ row.authorName || '-' }}</template>
            </el-table-column>
            <el-table-column prop="categoryName" label="分类" width="120" show-overflow-tooltip />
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

    <el-dialog v-model="viewVisible" :title="current?.title" width="720px">
        <div v-if="current" class="detail">
            <div class="meta">
                <span>作者：{{ current.authorName || '-' }}</span>
                <span>分类：{{ current.categoryName || '-' }}</span>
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

<script setup lang="ts">
import { useRouter } from 'vue-router'

const router = useRouter()
</script>

<template>
    <div class="page">
        <el-result icon="warning" title="404" sub-title="页面不存在，可能是地址输错了">
            <template #extra>
                <el-button type="primary" @click="router.replace('/')">回到首页</el-button>
            </template>
        </el-result>
    </div>
</template>

<style scoped>
.page {
    min-height: 100vh;
    display: flex;
    align-items: center;
    justify-content: center;
    background: #f7f8fa;
}
</style>

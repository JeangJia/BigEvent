<script setup lang="ts">
import { computed, onMounted, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'

import { ArrowDown, Files, Grid, Lock, Picture, Promotion, User } from '@element-plus/icons-vue'
import { ElMessage, ElMessageBox } from 'element-plus'

import { userDeleteService } from '@/api/user'
import { useUserStore } from '@/stores/user'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()

const nickname = computed(() => userStore.info?.nickname || userStore.info?.username || '未登录')
const avatar = computed(() => userStore.info?.userPic || '')

// 侧边栏宽度：拖到 140 以下自动收起成图标模式，松手吸附到 64
const sidebarSize = ref(200)
const collapsed = computed(() => sidebarSize.value < 140)

const onResizeEnd = () => {
    if (sidebarSize.value < 140) {
        sidebarSize.value = 64
    }
}

onMounted(() => {
    // 布局只在有 token 时请求，避免登录页闪烁请求
    if (localStorage.getItem('token')) {
        userStore.load().catch(() => {})
    }
})

const handleCommand = async (command: string) => {
    if (command === 'logout') {
        // 先确认，点取消就什么都不做
        try {
            await ElMessageBox.confirm('确定要退出登录吗？', '提示', {
                type: 'warning',
                confirmButtonText: '退出登录',
                cancelButtonText: '取消',
            })
        } catch {
            return
        }
        localStorage.removeItem('token')
        userStore.clear()
        ElMessage.success('已退出登录')
        router.push('/login')
        return
    }

    if (command === 'delete') {
        const username = userStore.info?.username || ''
        // 不可恢复的操作，要求手动输入用户名确认
        try {
            const { value } = await ElMessageBox.prompt(
                `将永久删除账号「${username}」及其名下全部文章和分类，且无法恢复。请输入用户名确认：`,
                '注销账号',
                {
                    type: 'error',
                    confirmButtonText: '确认注销',
                    cancelButtonText: '取消',
                    inputPlaceholder: username,
                },
            )
            if ((value || '').trim() !== username) {
                ElMessage.warning('用户名不一致，已取消注销')
                return
            }
        } catch {
            return
        }

        try {
            await userDeleteService()
        } catch {
            return
        }
        localStorage.removeItem('token')
        userStore.clear()
        ElMessage.success('账号已注销')
        router.push('/login')
        return
    }

    router.push(command)
}
</script>

<template>
    <el-splitter class="layout" layout="horizontal" @resize-end="onResizeEnd">
        <el-splitter-panel v-model:size="sidebarSize" :min="64" :max="360" class="sidebar-panel">
            <div class="sidebar">
                <div class="logo">{{ collapsed ? '大' : '大事件' }}</div>
                <el-menu
                    :default-active="route.path"
                    :collapse="collapsed"
                    :collapse-transition="false"
                    router
                    class="menu"
                >
                    <el-menu-item index="/article/all">
                        <el-icon><Files /></el-icon>
                        <span>所有文章</span>
                    </el-menu-item>
                    <el-menu-item index="/article/category">
                        <el-icon><Grid /></el-icon>
                        <span>文章分类</span>
                    </el-menu-item>
                    <el-menu-item index="/article/manage">
                        <el-icon><Promotion /></el-icon>
                        <span>文章管理</span>
                    </el-menu-item>

                    <el-sub-menu index="user">
                        <template #title>
                            <el-icon><User /></el-icon>
                            <span>个人中心</span>
                        </template>
                        <el-menu-item index="/user/info"> 基本资料 </el-menu-item>
                        <el-menu-item index="/user/avatar"> 更换头像 </el-menu-item>
                        <el-menu-item index="/user/password"> 重置密码 </el-menu-item>
                    </el-sub-menu>
                </el-menu>
            </div>
        </el-splitter-panel>

        <el-splitter-panel>
            <el-container class="right">
                <el-header class="header">
                    <div class="title">大事件后台：{{ nickname }}</div>
                    <el-dropdown trigger="click" @command="handleCommand">
                        <span class="user">
                            <el-avatar :size="36" :src="avatar">
                                <el-icon><User /></el-icon>
                            </el-avatar>
                            <el-icon class="arrow"><ArrowDown /></el-icon>
                        </span>
                        <template #dropdown>
                            <el-dropdown-menu>
                                <el-dropdown-item command="/user/info">
                                    <el-icon><User /></el-icon> 基本资料
                                </el-dropdown-item>
                                <el-dropdown-item command="/user/avatar">
                                    <el-icon><Picture /></el-icon> 更换头像
                                </el-dropdown-item>
                                <el-dropdown-item command="/user/password">
                                    <el-icon><Lock /></el-icon> 重置密码
                                </el-dropdown-item>
                                <el-dropdown-item command="logout" divided>
                                    退出登录
                                </el-dropdown-item>
                                <el-dropdown-item command="delete">
                                    <span style="color: var(--el-color-danger)">注销账号</span>
                                </el-dropdown-item>
                            </el-dropdown-menu>
                        </template>
                    </el-dropdown>
                </el-header>

                <el-main class="main">
                    <router-view />
                </el-main>

                <el-footer class="footer"> 大事件 ©2024 Created by jeang </el-footer>
            </el-container>
        </el-splitter-panel>
    </el-splitter>
</template>

<style scoped>
.layout {
    height: 100vh;
}

.sidebar-panel {
    overflow: hidden;
}

.sidebar {
    height: 100%;
    display: flex;
    flex-direction: column;
    background: #232333;
}

.logo {
    height: 64px;
    flex: none;
    display: flex;
    align-items: center;
    justify-content: center;
    color: #fff;
    font-size: 20px;
    font-weight: 600;
    letter-spacing: 2px;
    background: #1c1c28;
    white-space: nowrap;
}

.menu {
    flex: 1;
    overflow-y: auto;
    border-right: none;
    --el-menu-bg-color: #232333;
    --el-menu-text-color: #b8bac6;
    --el-menu-hover-bg-color: #2c2c3f;
    --el-menu-active-color: #ffffff;
}

.menu :deep(.el-menu-item.is-active) {
    background: #3d3d5c;
}

.menu :deep(.el-sub-menu .el-menu-item) {
    background: #1c1c28;
}

.right {
    height: 100%;
}

.header {
    display: flex;
    align-items: center;
    justify-content: space-between;
    height: 64px;
    flex: none;
    background: #fff;
    border-bottom: 1px solid #e8e8e8;
}

.title {
    font-size: 16px;
    color: #333;
}

.user {
    display: flex;
    align-items: center;
    gap: 4px;
    cursor: pointer;
}

.arrow {
    color: #909399;
    font-size: 12px;
}

.main {
    background: #f7f8fa;
    padding: 16px;
}

.footer {
    height: 40px;
    flex: none;
    display: flex;
    align-items: center;
    justify-content: center;
    font-size: 12px;
    color: #909399;
    background: #fff;
}
</style>

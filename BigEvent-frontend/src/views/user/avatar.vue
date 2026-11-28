<script setup lang="ts">
import { computed, onMounted, ref } from 'vue'

import { ElMessage, type FormInstance } from 'element-plus'

import { userAvatarService } from '@/api/user'
import { useUserStore } from '@/stores/user'

// 模板里直接写 https:// 会触发 vue-tsc 的注释解析问题
const IMG_PLACEHOLDER = 'https://...'

const userStore = useUserStore()
const formRef = ref<FormInstance>()
const saving = ref(false)
const avatarUrl = ref('')

const preview = computed(() => avatarUrl.value || userStore.info?.userPic || '')

const rules = {
    avatarUrl: [
        { required: true, message: '请输入图片地址', trigger: 'blur' },
        { type: 'url', message: '请输入合法的图片链接', trigger: 'blur' },
    ],
}

onMounted(async () => {
    if (!userStore.info) await userStore.load()
    avatarUrl.value = userStore.info?.userPic || ''
})

const submit = async () => {
    if (!formRef.value) return
    try {
        await formRef.value.validate()
    } catch {
        return
    }
    saving.value = true
    try {
        await userAvatarService(avatarUrl.value)
        await userStore.load()
        ElMessage.success('头像已更新')
    } finally {
        saving.value = false
    }
}
</script>

<template>
    <el-card shadow="never" class="card">
        <template #header>
            <span class="card-title">更换头像</span>
        </template>

        <el-alert
            type="info"
            :closable="false"
            show-icon
            title="后端没有文件上传接口，这里直接填图片地址（PATCH /user/updateAvatar）"
            class="tip"
        />

        <el-form ref="formRef" :model="{ avatarUrl }" :rules="rules" label-width="88px" class="form">
            <el-form-item label="当前头像">
                <el-avatar :size="72" :src="preview">
                    <span>暂无</span>
                </el-avatar>
            </el-form-item>
            <el-form-item label="图片地址" prop="avatarUrl">
                <el-input v-model="avatarUrl" :placeholder="IMG_PLACEHOLDER" clearable />
            </el-form-item>
            <el-form-item>
                <el-button type="primary" :loading="saving" @click="submit">保存</el-button>
            </el-form-item>
        </el-form>
    </el-card>
</template>

<style scoped>
.card-title {
    font-size: 16px;
    font-weight: 600;
    color: #303133;
}

.tip {
    margin-bottom: 20px;
}

.form {
    max-width: 520px;
}
</style>

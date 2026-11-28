<script setup lang="ts">
import { onMounted, reactive, ref } from 'vue'

import { ElMessage, type FormInstance } from 'element-plus'

import { userUpdateService } from '@/api/user'
import { useUserStore } from '@/stores/user'

const userStore = useUserStore()
const formRef = ref<FormInstance>()
const saving = ref(false)

const form = reactive({
    username: '',
    nickname: '',
    email: '',
})

const rules = {
    nickname: [
        { required: true, message: '请输入昵称', trigger: 'blur' },
        { min: 1, max: 10, message: '昵称长度为 1-10 位', trigger: 'blur' },
    ],
    email: [{ type: 'email', message: '邮箱格式不正确', trigger: 'blur' }],
}

const fill = () => {
    const info = userStore.info
    if (!info) return
    form.username = info.username
    form.nickname = info.nickname
    form.email = info.email
}

onMounted(async () => {
    if (!userStore.info) await userStore.load()
    fill()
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
        await userUpdateService({ ...form, id: userStore.info?.id })
        await userStore.load()
        fill()
        ElMessage.success('保存成功')
    } finally {
        saving.value = false
    }
}
</script>

<template>
    <el-card shadow="never" class="card">
        <template #header>
            <span class="card-title">基本资料</span>
        </template>

        <el-form ref="formRef" :model="form" :rules="rules" label-width="88px" class="form">
            <el-form-item label="用户名">
                <el-input v-model="form.username" disabled />
            </el-form-item>
            <el-form-item label="昵称" prop="nickname">
                <el-input v-model="form.nickname" maxlength="10" show-word-limit />
            </el-form-item>
            <el-form-item label="邮箱" prop="email">
                <el-input v-model="form.email" placeholder="选填" />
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

.form {
    max-width: 420px;
}
</style>

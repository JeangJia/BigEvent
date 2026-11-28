<script setup lang="ts">
import { reactive, ref } from 'vue'

import { ElMessage, type FormInstance } from 'element-plus'

import { userPwdService } from '@/api/user'

const formRef = ref<FormInstance>()
const saving = ref(false)

const form = reactive({
    old_pwd: '',
    new_pwd: '',
    re_pwd: '',
})

const checkRePwd = (rule: unknown, value: string, callback: (error?: Error) => void) => {
    if (value !== form.new_pwd) {
        callback(new Error('两次输入的密码不一致'))
    } else {
        callback()
    }
}

const rules = {
    old_pwd: [{ required: true, message: '请输入旧密码', trigger: 'blur' }],
    new_pwd: [
        { required: true, message: '请输入新密码', trigger: 'blur' },
        { min: 5, max: 16, message: '密码长度为 5-16 位', trigger: 'blur' },
    ],
    re_pwd: [
        { required: true, message: '请再次输入新密码', trigger: 'blur' },
        { validator: checkRePwd, trigger: 'blur' },
    ],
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
        await userPwdService({ ...form })
        ElMessage.success('密码修改成功')
        formRef.value.resetFields()
    } finally {
        saving.value = false
    }
}
</script>

<template>
    <el-card shadow="never" class="card">
        <template #header>
            <span class="card-title">重置密码</span>
        </template>

        <el-form ref="formRef" :model="form" :rules="rules" label-width="88px" class="form">
            <el-form-item label="旧密码" prop="old_pwd">
                <el-input v-model="form.old_pwd" type="password" show-password />
            </el-form-item>
            <el-form-item label="新密码" prop="new_pwd">
                <el-input v-model="form.new_pwd" type="password" show-password placeholder="5-16 位" />
            </el-form-item>
            <el-form-item label="确认密码" prop="re_pwd">
                <el-input v-model="form.re_pwd" type="password" show-password />
            </el-form-item>
            <el-form-item>
                <el-button type="primary" :loading="saving" @click="submit">确认修改</el-button>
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

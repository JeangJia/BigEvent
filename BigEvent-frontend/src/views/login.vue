<script setup lang="ts">
import { reactive, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'

import { userLoginService, userRegisterService } from '@/api/user'
import { Lock, User } from '@element-plus/icons-vue'
import { ElMessage, type FormInstance } from 'element-plus'

const router = useRouter()
const route = useRoute()

// 登录成功后回到被拦截的页面，没有就进文章管理
const redirectTo = () => {
    const target = route.query.redirect
    router.push(typeof target === 'string' && target.startsWith('/') ? target : '/article/manage')
}

const formRef = ref<FormInstance>()

const formLabelAlign = reactive({
    username: '',
    password: '',
    rePassword: '',
})

// 确认密码校验
const checkRePassword = (rule: any, value: string, callback: (error?: Error) => void) => {
    if (value !== formLabelAlign.password) {
        callback(new Error('确认密码不一致'))
    } else {
        callback()
    }
}
// 注册表单校验规则
const rules = reactive({
    username: [
        { required: true, message: '请输入用户名', trigger: ['change'] },
        {
            min: 5,
            max: 16,
            message: '用户名长度在5-16之间',
            trigger: ['change'],
        },
    ],
    password: [
        { required: true, message: '请输入密码', trigger: ['change'] },
        {
            min: 5,
            max: 16,
            message: '密码长度在5-16之间',
            trigger: ['change'],
        },
    ],
    rePassword: [
        {
            required: true,
            message: '请输入确认密码',
            trigger: ['change'],
        },
        {
            validator: checkRePassword,
            message: '确认密码不一致',
            trigger: ['change'],
        },
    ],
})

const showLogin = ref(true)

// 切换登录 / 注册：清掉上一次的校验状态和确认密码
const toggleMode = () => {
    showLogin.value = !showLogin.value
    formLabelAlign.username = ''
    formLabelAlign.password = ''
    formLabelAlign.rePassword = ''
    formRef.value?.clearValidate()
}

// 提交表单
const loading = ref(false)

// 登录：拿 token 存起来再跳转
const submitLogin = async () => {
    const { username, password } = formLabelAlign
    const res = await userLoginService({ username, password })
    const token = res.data?.data
    if (!token) {
        ElMessage.error('登录失败：服务端没有返回 token')
        return
    }
    localStorage.setItem('token', token)
    ElMessage.success('登录成功')
    redirectTo()
}

// 注册：接口只返回操作结果，注册完自动登录一次
const submitRegister = async () => {
    const { username, password } = formLabelAlign
    await userRegisterService({ username, password })
    ElMessage.success('注册成功，正在为你登录…')

    const res = await userLoginService({ username, password })
    const token = res.data?.data
    if (!token) {
        // 极少数情况：注册成功但自动登录失败，退回登录态让用户手动登
        showLogin.value = true
        formLabelAlign.password = ''
        formLabelAlign.rePassword = ''
        formRef.value?.clearValidate()
        return
    }
    localStorage.setItem('token', token)
    redirectTo()
}

const handleSubmit = async () => {
    if (!formRef.value || loading.value) return

    // 1. 校验，不通过直接返回（错误提示由 el-form 自己渲染）
    try {
        await formRef.value.validate()
    } catch {
        return
    }

    // 2. 按当前模式走登录或注册
    loading.value = true
    try {
        if (showLogin.value) {
            await submitLogin()
        } else {
            await submitRegister()
        }
    } catch (err) {
        // 接口的业务错误已由响应拦截器弹出提示，这里只把非预期异常留在控制台
        console.error('submit failed:', err)
    } finally {
        loading.value = false
    }
}
</script>

<template>
    <el-row>
        <el-col :span="12">
            <div class="bg"></div>
        </el-col>
        <el-col :span="12">
            <div class="form-panel">
                <header class="form-head">
                    <h2>{{ showLogin ? '欢迎回来' : '创建账号' }}</h2>
                    <p>{{ showLogin ? '登录后继续管理你的文章' : '注册后即可发布和管理文章' }}</p>
                </header>

                <el-form
                    ref="formRef"
                    label-position="top"
                    label-width="auto"
                    size="large"
                    :model="formLabelAlign"
                    :rules="rules"
                    @keyup.enter="handleSubmit"
                >
                    <el-form-item label="用户名" prop="username">
                        <el-input
                            v-model="formLabelAlign.username"
                            :prefix-icon="User"
                            placeholder="5-16 位字符"
                            clearable
                        />
                    </el-form-item>
                    <el-form-item label="密码" prop="password">
                        <el-input
                            v-model="formLabelAlign.password"
                            :prefix-icon="Lock"
                            type="password"
                            placeholder="5-16 位字符"
                            show-password
                        />
                    </el-form-item>
                    <el-form-item v-if="!showLogin" label="确认密码" prop="rePassword">
                        <el-input
                            v-model="formLabelAlign.rePassword"
                            :prefix-icon="Lock"
                            type="password"
                            placeholder="请再次输入密码"
                            show-password
                        />
                    </el-form-item>

                    <el-form-item>
                        <el-button
                            type="primary"
                            class="submit-btn"
                            size="large"
                            :loading="loading"
                            @click="handleSubmit"
                        >
                            {{ showLogin ? '登 录' : '注 册' }}
                        </el-button>
                    </el-form-item>
                </el-form>

                <div class="switch-line">
                    <span>{{ showLogin ? '还没有账号？' : '已有账号？' }}</span>
                    <span class="switch-link" @click="toggleMode">
                        {{ showLogin ? '立即注册' : '去登录' }}
                    </span>
                </div>
            </div>
        </el-col>
    </el-row>
</template>

<style scoped lang="scss">
.el-row {
    background-color: #f5f5f5;
    min-height: 100vh;
    box-sizing: border-box;
}

.el-row:last-child {
    margin-bottom: 0;
}

.el-col {
    border-radius: 4px;
    display: flex;
}

.bg {
    background: url('../assets/bg.png') no-repeat center;
    background-size: cover;
    flex: 1;
    min-height: 100%;
}

.el-col:last-child {
    align-items: center;
    justify-content: center;
    padding: 48px;
}

.form-panel {
    width: 100%;
    /* 标签在左侧会占掉一部分宽度，面板适当放宽 */
    max-width: 400px;
}

.form-head {
    margin-bottom: 28px;

    h2 {
        margin: 0 0 8px;
        font-size: 26px;
        font-weight: 600;
        letter-spacing: 0.5px;
        color: #111827;
    }

    p {
        margin: 0;
        font-size: 14px;
        color: #6b7280;
    }
}

.submit-btn {
    width: 100%;
    margin-top: 8px;
    letter-spacing: 2px;
}

.switch-line {
    display: flex;
    align-items: center;
    justify-content: center;
    gap: 6px;
    margin-top: 18px;
    font-size: 14px;
    color: #6b7280;
}

.switch-link {
    color: var(--el-color-primary);
    cursor: pointer;
    transition: opacity 0.15s ease;

    &:hover {
        opacity: 0.75;
        text-decoration: underline;
    }
}
</style>

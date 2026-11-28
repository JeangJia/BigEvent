import { createRouter, createWebHistory } from 'vue-router'

const router = createRouter({
    history: createWebHistory(import.meta.env.BASE_URL),
    routes: [
        {
            path: '/login',
            name: 'login',
            component: () => import('@/views/login.vue'),
            meta: { title: '登录' },
        },
        {
            path: '/',
            component: () => import('@/layout/index.vue'),
            redirect: '/article/manage',
            children: [
                {
                    path: 'article/manage',
                    name: 'articleManage',
                    component: () => import('@/views/article/manage.vue'),
                    meta: { title: '文章管理' },
                },
                {
                    path: 'article/category',
                    name: 'articleCategory',
                    component: () => import('@/views/article/category.vue'),
                    meta: { title: '文章分类' },
                },
                {
                    path: 'article/all',
                    name: 'articleAll',
                    component: () => import('@/views/article/all.vue'),
                    meta: { title: '所有文章' },
                },
                {
                    path: 'user/info',
                    name: 'userInfo',
                    component: () => import('@/views/user/info.vue'),
                    meta: { title: '基本资料' },
                },
                {
                    path: 'user/avatar',
                    name: 'userAvatar',
                    component: () => import('@/views/user/avatar.vue'),
                    meta: { title: '更换头像' },
                },
                {
                    path: 'user/password',
                    name: 'userPassword',
                    component: () => import('@/views/user/password.vue'),
                    meta: { title: '重置密码' },
                },
            ],
        },
        {
            path: '/:pathMatch(.*)*',
            name: 'notFound',
            component: () => import('@/views/not-found.vue'),
            meta: { title: '页面不存在' },
        },
    ],
})

// 未登录只能进登录页；已登录不再回登录页
router.beforeEach((to) => {
    const token = localStorage.getItem('token')
    if (!token && to.path !== '/login') {
        // 记住原地址，登录后跳回去
        return { path: '/login', query: { redirect: to.fullPath } }
    }
    if (token && to.path === '/login') {
        return { path: '/' }
    }
})

router.afterEach((to) => {
    const title = to.meta.title as string | undefined
    document.title = title ? `${title} - 大事件` : '大事件'
})

export default router

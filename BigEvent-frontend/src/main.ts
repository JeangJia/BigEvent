import './assets/main.scss'

import { createPinia } from 'pinia'
import { createApp } from 'vue'

import App from './App.vue'
import router from './router'

// Element Plus 组件与样式由 unplugin-vue-components 按需注入，
// 但 ElMessage / ElMessageBox 这类函数式调用不走模板解析，样式需显式引入。
import 'element-plus/es/components/message/style/css'
import 'element-plus/es/components/message-box/style/css'

const app = createApp(App)

app.use(createPinia())
app.use(router)

app.mount('#app')

import { defineStore } from 'pinia'
import { ref } from 'vue'

import { userInfoService, type UserInfo } from '@/api/user'

export const useUserStore = defineStore('user', () => {
    const info = ref<UserInfo | null>(null)

    const load = async () => {
        const res = await userInfoService()
        info.value = res.data.data
        return info.value
    }

    const clear = () => {
        info.value = null
    }

    return { info, load, clear }
})

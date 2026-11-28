/// <reference types="vite/client" />

interface ImportMetaEnv {
    /** 接口基础地址，开发环境走 vite 代理，默认 /api */
    readonly VITE_API_BASE_URL?: string
}

interface ImportMeta {
    readonly env: ImportMetaEnv
}

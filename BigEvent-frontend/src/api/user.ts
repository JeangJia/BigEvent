import request from '@/utils/request'

import type { Result } from '@/types/api'

export interface RegisterPayload {
    username: string
    password: string
}

export interface LoginPayload {
    username: string
    password: string
}

/** 用户信息，后端 password 是 write-only，不会返回 */
export interface UserInfo {
    id?: number
    username: string
    nickname: string
    email: string
    userPic?: string
    createTime?: string
    updateTime?: string
}

export interface UpdatePwdPayload {
    old_pwd: string
    new_pwd: string
    re_pwd: string
}

// 注册
export const userRegisterService = (registerData: RegisterPayload) =>
    request.post<Result<string>>('/user/register', registerData)

// 登录，返回 token
export const userLoginService = (loginData: LoginPayload) =>
    request.post<Result<string>>('/user/login', loginData)

// 当前登录用户信息（后端路径是 GET /user）
export const userInfoService = () => request.get<Result<UserInfo>>('/user')

// 更新基本资料
export const userUpdateService = (data: UserInfo) => request.put<Result<null>>('/user/update', data)

// 更新头像（后端只接受图片地址）
export const userAvatarService = (avatarUrl: string) =>
    request.patch<Result<null>>('/user/updateAvatar', null, { params: { avatarUrl } })

// 重置密码（后端字段是 oldPwd/newPwd/rePwd，这里做一次映射）
export const userPwdService = (data: UpdatePwdPayload) =>
    request.patch<Result<null>>('/user/updatePwd', {
        oldPwd: data.old_pwd,
        newPwd: data.new_pwd,
        rePwd: data.re_pwd,
    })

// 注销账号（连同名下文章与分类一起删除）
export const userDeleteService = () => request.delete<Result<string>>('/user/delete')

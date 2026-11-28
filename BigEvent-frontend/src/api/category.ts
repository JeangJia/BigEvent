import request from '@/utils/request'

import type { Result } from '@/types/api'

/** 文章分类，对应后端 com.jeang.bigeventbackend.pojo.Category */
export interface Category {
    id?: number
    categoryName: string
    categoryAlias: string
    createUser?: number
    createTime?: string
    updateTime?: string
}

/** 查询全部分类（不分页） */
export const categoryListService = () => request.get<Result<Category[]>>('/category')

/** 查询分类详情 */
export const categoryDetailService = (id: number) =>
    request.get<Result<Category>>('/category/detail', { params: { id } })

/** 新增分类 */
export const categoryAddService = (data: Category) => request.post<Result<string>>('/category', data)

/** 修改分类 */
export const categoryUpdateService = (data: Category) =>
    request.put<Result<string>>('/category', data)

/** 删除分类 */
export const categoryDeleteService = (id: number) =>
    request.delete<Result<string>>('/category', { params: { id } })

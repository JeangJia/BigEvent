import request from '@/utils/request'

import type { PageResult, Result } from '@/types/api'

/** 文章，对应后端 com.jeang.bigeventbackend.pojo.Article */
export interface Article {
    id?: number
    title: string
    content: string
    coverImg: string
    /** 已发布 | 草稿 */
    state: string
    categoryId?: number
    createUser?: number
    createTime?: string
    updateTime?: string
    /** 以下两个字段由 /article/listAll 的 join 查询返回 */
    categoryName?: string
    createUserName?: string
}

/** 分页查询参数，注意后端叫 pageNum 不是 page */
export interface ArticleQuery {
    pageNum?: number
    pageSize?: number
    categoryId?: number
    state?: string
}

/** 分页查询当前用户的文章 */
export const articleListService = (params: ArticleQuery) =>
    request.get<Result<PageResult<Article>>>('/article/list', { params })

/** 查询当前用户的全部文章（不分页） */
export const articleListAllService = () => request.get<Result<Article[]>>('/article/listAll')

/** 查询文章详情 */
export const articleDetailService = (id: number) =>
    request.get<Result<Article>>('/article', { params: { id } })

/** 新增文章 */
export const articleAddService = (data: Article) => request.post<Result<string>>('/article', data)

/** 修改文章 */
export const articleUpdateService = (data: Article) => request.put<Result<string>>('/article', data)

/** 删除文章 */
export const articleDeleteService = (id: number) =>
    request.delete<Result<string>>('/article', { params: { id } })

import request from '@/utils/request'

import type { PageResult, Result } from '@/types/api'

/** 文章，对应后端 com.jeang.pojo.vo.ArticleVO */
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
    /** 以下两个字段由后端补齐：分类名、作者名（昵称优先，没有昵称时为用户名） */
    categoryName?: string
    authorName?: string
}

/** 分页查询参数 */
export interface ArticleQuery {
    pageNum?: number
    pageSize?: number
    categoryId?: number
    state?: string
    /** 关键词，仅 /article/listAll 支持，匹配标题、内容或作者名 */
    keyword?: string
}

/** 分页查询当前用户的文章 */
export const articleListService = (params: ArticleQuery) =>
    request.get<Result<PageResult<Article>>>('/article', { params })

/** 分页查询所有已发布文章（广场） */
export const articleListAllService = (params: ArticleQuery) =>
    request.get<Result<PageResult<Article>>>('/article/listAll', { params })

/** 查询文章详情 */
export const articleDetailService = (id: number) =>
    request.get<Result<Article>>('/article/detail', { params: { id } })

/** 新增文章 */
export const articleAddService = (data: Article) => request.post<Result<string>>('/article', data)

/** 修改文章 */
export const articleUpdateService = (data: Article) => request.put<Result<string>>('/article', data)

/** 删除文章 */
export const articleDeleteService = (id: number) =>
    request.delete<Result<string>>('/article', { params: { id } })

-- MySQL dump 10.13  Distrib 8.0.46, for Win64 (x86_64)
--
-- Host: 127.0.0.1    Database: bigevent
-- ------------------------------------------------------
-- Server version	8.0.46

/*!40101 SET @OLD_CHARACTER_SET_CLIENT=@@CHARACTER_SET_CLIENT */;
/*!40101 SET @OLD_CHARACTER_SET_RESULTS=@@CHARACTER_SET_RESULTS */;
/*!40101 SET @OLD_COLLATION_CONNECTION=@@COLLATION_CONNECTION */;
/*!50503 SET NAMES utf8mb4 */;
/*!40103 SET @OLD_TIME_ZONE=@@TIME_ZONE */;
/*!40103 SET TIME_ZONE='+00:00' */;
/*!40014 SET @OLD_UNIQUE_CHECKS=@@UNIQUE_CHECKS, UNIQUE_CHECKS=0 */;
/*!40014 SET @OLD_FOREIGN_KEY_CHECKS=@@FOREIGN_KEY_CHECKS, FOREIGN_KEY_CHECKS=0 */;
/*!40101 SET @OLD_SQL_MODE=@@SQL_MODE, SQL_MODE='NO_AUTO_VALUE_ON_ZERO' */;
/*!40111 SET @OLD_SQL_NOTES=@@SQL_NOTES, SQL_NOTES=0 */;

--
-- Table structure for table `article`
--

DROP TABLE IF EXISTS `article`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `article` (
  `id` int unsigned NOT NULL AUTO_INCREMENT COMMENT 'ID',
  `title` varchar(30) COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '文章标题',
  `content` varchar(10000) COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '文章内容',
  `cover_img` varchar(1024) COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '文章封面',
  `state` varchar(3) COLLATE utf8mb4_unicode_ci DEFAULT '草稿' COMMENT '文章状态:只能是[已发布]或[草稿]',
  `view_count` int unsigned NOT NULL DEFAULT '0' COMMENT '浏览量',
  `category_id` int unsigned DEFAULT NULL COMMENT '文章分类ID',
  `create_user` int unsigned NOT NULL COMMENT '创建人ID',
  `create_time` datetime NOT NULL COMMENT '创建时间',
  `update_time` datetime NOT NULL COMMENT '修改时间',
  PRIMARY KEY (`id`),
  KEY `idx_article_category_id` (`category_id`),
  KEY `idx_article_create_user` (`create_user`),
  KEY `idx_article_state` (`state`),
  KEY `idx_article_view_count` (`view_count`),
  CONSTRAINT `fk_article_category` FOREIGN KEY (`category_id`) REFERENCES `category` (`id`),
  CONSTRAINT `fk_article_create_user` FOREIGN KEY (`create_user`) REFERENCES `user` (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=82 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='文章表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `article`
--

LOCK TABLES `article` WRITE;
/*!40000 ALTER TABLE `article` DISABLE KEYS */;
INSERT INTO `article` (`id`,`title`,`content`,`cover_img`,`state`,`category_id`,`create_user`,`create_time`,`update_time`) VALUES (1,'Java','Java studey path','https://th.bing.com/th/id/OIP.hoe2JaxOR6AffroHf0brxwHaHa?r=0&o=7rm=3&rs=1&pid=ImgDetMain&o=7&rm=3','草稿',2,4,'2026-11-26 22:30:56','2026-11-26 22:30:56'),(4,'Java','Java studey ','https://th.bing.com/th/id/OIP.hoe2JaxOR6AffroHf0brxwHaHa?r=0&o=7rm=3&rs=1&pid=ImgDetMain&o=7&rm=3','草稿',39,3,'2026-11-28 00:27:33','2026-11-28 23:09:04'),(5,'Java','Java studey ','https://th.bing.com/th/id/OIP.hoe2JaxOR6AffroHf0brxwHaHa?r=0&o=7rm=3&rs=1&pid=ImgDetMain&o=7&rm=3','草稿',39,3,'2026-11-28 00:33:05','2026-11-28 23:09:04'),(31,'Vue3组合式API入门','setup 里用 ref 和 reactive 管状态,computed 处理派生数据,onMounted 里发请求.相比选项式写法,逻辑按功能聚合,复用抽成组合函数即可,不用再被 this 绕晕.','https://picsum.photos/seed/zhangsan01Vue3%E7%BB%84%E5%90%88%E5%BC%8FAPI%E5%85%A5%E9%97%A8/640/400','已发布',12,27,'2026-11-28 23:01:39','2026-11-28 23:01:39'),(32,'SpringBoot三层架构实践','Controller 只做参数校验和响应封装,Service 承载业务规则,Mapper 负责 SQL.层与层之间用接口解耦,单元测试时更容易替换实现,也不会让 Controller 变成什么都干的上帝类.','https://picsum.photos/seed/zhangsan01SpringBoot%E4%B8%89%E5%B1%82%E6%9E%B6%E6%9E%84%E5%AE%9E%E8%B7%B5/640/400','已发布',13,27,'2026-11-28 23:01:39','2026-11-28 23:01:39'),(33,'MySQL索引优化笔记','联合索引遵守最左前缀;范围查询之后的列走不了索引;区分度低的列单独建索引收益很小.排查慢查询先用 explain 看 type 和 rows,再决定加不加覆盖索引减少回表.','https://picsum.photos/seed/zhangsan01MySQL%E7%B4%A2%E5%BC%95%E4%BC%98%E5%8C%96%E7%AC%94%E8%AE%B0/640/400','已发布',14,27,'2026-11-28 23:01:39','2026-11-28 23:01:39'),(34,'CSSGrid布局速查','grid-template-columns 定义列轨道,gap 控制间距,place-items 一行完成水平垂直居中.响应式用 repeat(auto-fit, minmax(240px, 1fr)) 基本能覆盖大部分卡片列表.','https://picsum.photos/seed/zhangsan01CSSGrid%E5%B8%83%E5%B1%80%E9%80%9F%E6%9F%A5/640/400','草稿',12,27,'2026-11-28 23:01:39','2026-11-28 23:01:39'),(35,'TypeScript泛型实战','泛型让函数在保持类型安全的前提下复用:function pick<T, K extends keyof T>(obj: T, key: K): T[K].约束用 extends,默认值用 =,推导不出来时再手动指定.','https://picsum.photos/seed/zhangsan01TypeScript%E6%B3%9B%E5%9E%8B%E5%AE%9E%E6%88%98/640/400','草稿',12,27,'2026-11-28 23:01:39','2026-11-28 23:01:39'),(36,'Redis缓存穿透与击穿','穿透用空值缓存或布隆过滤器挡住不存在的 key;击穿用互斥锁或逻辑过期;雪崩给过期时间加随机抖动,避免同一时刻大面积失效.','https://picsum.photos/seed/zhangsan01Redis%E7%BC%93%E5%AD%98%E7%A9%BF%E9%80%8F%E4%B8%8E%E5%87%BB%E7%A9%BF/640/400','已发布',14,27,'2026-11-28 23:01:39','2026-11-28 23:01:39'),(37,'ElementPlus表单校验','rules 的 trigger 选 blur 还是 change 取决于交互;自定义规则用 validator 回调;切换表单模式时记得 clearValidate,否则上一轮的红字会残留下来,很难查.','https://picsum.photos/seed/zhangsan01ElementPlus%E8%A1%A8%E5%8D%95%E6%A0%A1%E9%AA%8C/640/400','已发布',12,27,'2026-11-28 23:01:39','2026-11-28 23:01:39'),(38,'一次线上故障复盘','根因是连接池配置过小,高并发下请求排队超时.事后补了监控指标和压测流程,也把超时时间从默认值改成显式配置,避免下次再靠猜.','https://picsum.photos/seed/zhangsan01%E4%B8%80%E6%AC%A1%E7%BA%BF%E4%B8%8A%E6%95%85%E9%9A%9C%E5%A4%8D%E7%9B%98/640/400','草稿',15,27,'2026-11-28 23:01:39','2026-11-28 23:01:39'),(39,'Docker镜像瘦身技巧','多阶段构建把编译环境和运行环境分开,基础镜像换成 alpine 或 distroless,合并 RUN 减少层数,最后用 .dockerignore 把 target 和 node_modules 挡在外面.','https://picsum.photos/seed/zhangsan01Docker%E9%95%9C%E5%83%8F%E7%98%A6%E8%BA%AB%E6%8A%80%E5%B7%A7/640/400','已发布',29,27,'2026-11-28 23:01:39','2026-11-28 23:01:39'),(40,'Nginx反向代理配置','proxy_pass 末尾带不带斜杠会改变路径拼接结果;upstream 里配 keepalive 减少握手;静态资源单独 location 并设置长缓存,接口请求再加一层超时和重试.','https://picsum.photos/seed/zhangsan01Nginx%E5%8F%8D%E5%90%91%E4%BB%A3%E7%90%86%E9%85%8D%E7%BD%AE/640/400','草稿',13,27,'2026-11-28 23:01:39','2026-11-28 23:01:39'),(41,'Vue3组合式API入门','setup 里用 ref 和 reactive 管状态,computed 处理派生数据,onMounted 里发请求.相比选项式写法,逻辑按功能聚合,复用抽成组合函数即可,不用再被 this 绕晕.','https://picsum.photos/seed/lisi2026Vue3%E7%BB%84%E5%90%88%E5%BC%8FAPI%E5%85%A5%E9%97%A8/640/400','已发布',16,28,'2026-11-28 23:01:39','2026-11-28 23:01:39'),(42,'SpringBoot三层架构实践','Controller 只做参数校验和响应封装,Service 承载业务规则,Mapper 负责 SQL.层与层之间用接口解耦,单元测试时更容易替换实现,也不会让 Controller 变成什么都干的上帝类.','https://picsum.photos/seed/lisi2026SpringBoot%E4%B8%89%E5%B1%82%E6%9E%B6%E6%9E%84%E5%AE%9E%E8%B7%B5/640/400','已发布',17,28,'2026-11-28 23:01:39','2026-11-28 23:01:39'),(43,'MySQL索引优化笔记','联合索引遵守最左前缀;范围查询之后的列走不了索引;区分度低的列单独建索引收益很小.排查慢查询先用 explain 看 type 和 rows,再决定加不加覆盖索引减少回表.','https://picsum.photos/seed/lisi2026MySQL%E7%B4%A2%E5%BC%95%E4%BC%98%E5%8C%96%E7%AC%94%E8%AE%B0/640/400','已发布',18,28,'2026-11-28 23:01:39','2026-11-28 23:01:39'),(44,'CSSGrid布局速查','grid-template-columns 定义列轨道,gap 控制间距,place-items 一行完成水平垂直居中.响应式用 repeat(auto-fit, minmax(240px, 1fr)) 基本能覆盖大部分卡片列表.','https://picsum.photos/seed/lisi2026CSSGrid%E5%B8%83%E5%B1%80%E9%80%9F%E6%9F%A5/640/400','草稿',16,28,'2026-11-28 23:01:39','2026-11-28 23:01:39'),(45,'TypeScript泛型实战','泛型让函数在保持类型安全的前提下复用:function pick<T, K extends keyof T>(obj: T, key: K): T[K].约束用 extends,默认值用 =,推导不出来时再手动指定.','https://picsum.photos/seed/lisi2026TypeScript%E6%B3%9B%E5%9E%8B%E5%AE%9E%E6%88%98/640/400','草稿',16,28,'2026-11-28 23:01:39','2026-11-28 23:01:39'),(46,'Redis缓存穿透与击穿','穿透用空值缓存或布隆过滤器挡住不存在的 key;击穿用互斥锁或逻辑过期;雪崩给过期时间加随机抖动,避免同一时刻大面积失效.','https://picsum.photos/seed/lisi2026Redis%E7%BC%93%E5%AD%98%E7%A9%BF%E9%80%8F%E4%B8%8E%E5%87%BB%E7%A9%BF/640/400','已发布',18,28,'2026-11-28 23:01:39','2026-11-28 23:01:39'),(47,'ElementPlus表单校验','rules 的 trigger 选 blur 还是 change 取决于交互;自定义规则用 validator 回调;切换表单模式时记得 clearValidate,否则上一轮的红字会残留下来,很难查.','https://picsum.photos/seed/lisi2026ElementPlus%E8%A1%A8%E5%8D%95%E6%A0%A1%E9%AA%8C/640/400','已发布',16,28,'2026-11-28 23:01:39','2026-11-28 23:01:39'),(48,'一次线上故障复盘','根因是连接池配置过小,高并发下请求排队超时.事后补了监控指标和压测流程,也把超时时间从默认值改成显式配置,避免下次再靠猜.','https://picsum.photos/seed/lisi2026%E4%B8%80%E6%AC%A1%E7%BA%BF%E4%B8%8A%E6%95%85%E9%9A%9C%E5%A4%8D%E7%9B%98/640/400','草稿',19,28,'2026-11-28 23:01:39','2026-11-28 23:01:39'),(49,'Docker镜像瘦身技巧','多阶段构建把编译环境和运行环境分开,基础镜像换成 alpine 或 distroless,合并 RUN 减少层数,最后用 .dockerignore 把 target 和 node_modules 挡在外面.','https://picsum.photos/seed/lisi2026Docker%E9%95%9C%E5%83%8F%E7%98%A6%E8%BA%AB%E6%8A%80%E5%B7%A7/640/400','已发布',31,28,'2026-11-28 23:01:39','2026-11-28 23:01:39'),(50,'Nginx反向代理配置','proxy_pass 末尾带不带斜杠会改变路径拼接结果;upstream 里配 keepalive 减少握手;静态资源单独 location 并设置长缓存,接口请求再加一层超时和重试.','https://picsum.photos/seed/lisi2026Nginx%E5%8F%8D%E5%90%91%E4%BB%A3%E7%90%86%E9%85%8D%E7%BD%AE/640/400','草稿',17,28,'2026-11-28 23:01:39','2026-11-28 23:01:39'),(51,'Vue3组合式API入门','setup 里用 ref 和 reactive 管状态,computed 处理派生数据,onMounted 里发请求.相比选项式写法,逻辑按功能聚合,复用抽成组合函数即可,不用再被 this 绕晕.','https://picsum.photos/seed/wangwu888Vue3%E7%BB%84%E5%90%88%E5%BC%8FAPI%E5%85%A5%E9%97%A8/640/400','已发布',20,29,'2026-11-28 23:01:39','2026-11-28 23:01:39'),(52,'SpringBoot三层架构实践','Controller 只做参数校验和响应封装,Service 承载业务规则,Mapper 负责 SQL.层与层之间用接口解耦,单元测试时更容易替换实现,也不会让 Controller 变成什么都干的上帝类.','https://picsum.photos/seed/wangwu888SpringBoot%E4%B8%89%E5%B1%82%E6%9E%B6%E6%9E%84%E5%AE%9E%E8%B7%B5/640/400','已发布',21,29,'2026-11-28 23:01:39','2026-11-28 23:01:39'),(53,'MySQL索引优化笔记','联合索引遵守最左前缀;范围查询之后的列走不了索引;区分度低的列单独建索引收益很小.排查慢查询先用 explain 看 type 和 rows,再决定加不加覆盖索引减少回表.','https://picsum.photos/seed/wangwu888MySQL%E7%B4%A2%E5%BC%95%E4%BC%98%E5%8C%96%E7%AC%94%E8%AE%B0/640/400','已发布',22,29,'2026-11-28 23:01:39','2026-11-28 23:01:39'),(54,'CSSGrid布局速查','grid-template-columns 定义列轨道,gap 控制间距,place-items 一行完成水平垂直居中.响应式用 repeat(auto-fit, minmax(240px, 1fr)) 基本能覆盖大部分卡片列表.','https://picsum.photos/seed/wangwu888CSSGrid%E5%B8%83%E5%B1%80%E9%80%9F%E6%9F%A5/640/400','草稿',20,29,'2026-11-28 23:01:39','2026-11-28 23:01:39'),(55,'TypeScript泛型实战','泛型让函数在保持类型安全的前提下复用:function pick<T, K extends keyof T>(obj: T, key: K): T[K].约束用 extends,默认值用 =,推导不出来时再手动指定.','https://picsum.photos/seed/wangwu888TypeScript%E6%B3%9B%E5%9E%8B%E5%AE%9E%E6%88%98/640/400','草稿',20,29,'2026-11-28 23:01:39','2026-11-28 23:01:39'),(56,'Redis缓存穿透与击穿','穿透用空值缓存或布隆过滤器挡住不存在的 key;击穿用互斥锁或逻辑过期;雪崩给过期时间加随机抖动,避免同一时刻大面积失效.','https://picsum.photos/seed/wangwu888Redis%E7%BC%93%E5%AD%98%E7%A9%BF%E9%80%8F%E4%B8%8E%E5%87%BB%E7%A9%BF/640/400','已发布',22,29,'2026-11-28 23:01:39','2026-11-28 23:01:39'),(57,'ElementPlus表单校验','rules 的 trigger 选 blur 还是 change 取决于交互;自定义规则用 validator 回调;切换表单模式时记得 clearValidate,否则上一轮的红字会残留下来,很难查.','https://picsum.photos/seed/wangwu888ElementPlus%E8%A1%A8%E5%8D%95%E6%A0%A1%E9%AA%8C/640/400','已发布',20,29,'2026-11-28 23:01:39','2026-11-28 23:01:39'),(58,'一次线上故障复盘','根因是连接池配置过小,高并发下请求排队超时.事后补了监控指标和压测流程,也把超时时间从默认值改成显式配置,避免下次再靠猜.','https://picsum.photos/seed/wangwu888%E4%B8%80%E6%AC%A1%E7%BA%BF%E4%B8%8A%E6%95%85%E9%9A%9C%E5%A4%8D%E7%9B%98/640/400','草稿',23,29,'2026-11-28 23:01:39','2026-11-28 23:01:39'),(59,'Docker镜像瘦身技巧','多阶段构建把编译环境和运行环境分开,基础镜像换成 alpine 或 distroless,合并 RUN 减少层数,最后用 .dockerignore 把 target 和 node_modules 挡在外面.','https://picsum.photos/seed/wangwu888Docker%E9%95%9C%E5%83%8F%E7%98%A6%E8%BA%AB%E6%8A%80%E5%B7%A7/640/400','已发布',33,29,'2026-11-28 23:01:39','2026-11-28 23:01:39'),(60,'Nginx反向代理配置','proxy_pass 末尾带不带斜杠会改变路径拼接结果;upstream 里配 keepalive 减少握手;静态资源单独 location 并设置长缓存,接口请求再加一层超时和重试.','https://picsum.photos/seed/wangwu888Nginx%E5%8F%8D%E5%90%91%E4%BB%A3%E7%90%86%E9%85%8D%E7%BD%AE/640/400','草稿',21,29,'2026-11-28 23:01:39','2026-11-28 23:01:39'),(61,'Vue3组合式API入门','setup 里用 ref 和 reactive 管状态,computed 处理派生数据,onMounted 里发请求.相比选项式写法,逻辑按功能聚合,复用抽成组合函数即可,不用再被 this 绕晕.','https://picsum.photos/seed/testuser001Vue3%E7%BB%84%E5%90%88%E5%BC%8FAPI%E5%85%A5%E9%97%A8/640/400','已发布',24,26,'2026-11-28 23:01:39','2026-11-28 23:01:39'),(62,'SpringBoot三层架构实践','Controller 只做参数校验和响应封装,Service 承载业务规则,Mapper 负责 SQL.层与层之间用接口解耦,单元测试时更容易替换实现,也不会让 Controller 变成什么都干的上帝类.','https://picsum.photos/seed/testuser001SpringBoot%E4%B8%89%E5%B1%82%E6%9E%B6%E6%9E%84%E5%AE%9E%E8%B7%B5/640/400','已发布',25,26,'2026-11-28 23:01:39','2026-11-28 23:01:39'),(63,'MySQL索引优化笔记','联合索引遵守最左前缀;范围查询之后的列走不了索引;区分度低的列单独建索引收益很小.排查慢查询先用 explain 看 type 和 rows,再决定加不加覆盖索引减少回表.','https://picsum.photos/seed/testuser001MySQL%E7%B4%A2%E5%BC%95%E4%BC%98%E5%8C%96%E7%AC%94%E8%AE%B0/640/400','已发布',26,26,'2026-11-28 23:01:39','2026-11-28 23:01:39'),(64,'CSSGrid布局速查','grid-template-columns 定义列轨道,gap 控制间距,place-items 一行完成水平垂直居中.响应式用 repeat(auto-fit, minmax(240px, 1fr)) 基本能覆盖大部分卡片列表.','https://picsum.photos/seed/testuser001CSSGrid%E5%B8%83%E5%B1%80%E9%80%9F%E6%9F%A5/640/400','草稿',24,26,'2026-11-28 23:01:39','2026-11-28 23:01:39'),(65,'TypeScript泛型实战','泛型让函数在保持类型安全的前提下复用:function pick<T, K extends keyof T>(obj: T, key: K): T[K].约束用 extends,默认值用 =,推导不出来时再手动指定.','https://picsum.photos/seed/testuser001TypeScript%E6%B3%9B%E5%9E%8B%E5%AE%9E%E6%88%98/640/400','草稿',24,26,'2026-11-28 23:01:39','2026-11-28 23:01:39'),(66,'Redis缓存穿透与击穿','穿透用空值缓存或布隆过滤器挡住不存在的 key;击穿用互斥锁或逻辑过期;雪崩给过期时间加随机抖动,避免同一时刻大面积失效.','https://picsum.photos/seed/testuser001Redis%E7%BC%93%E5%AD%98%E7%A9%BF%E9%80%8F%E4%B8%8E%E5%87%BB%E7%A9%BF/640/400','已发布',26,26,'2026-11-28 23:01:39','2026-11-28 23:01:39'),(67,'ElementPlus表单校验','rules 的 trigger 选 blur 还是 change 取决于交互;自定义规则用 validator 回调;切换表单模式时记得 clearValidate,否则上一轮的红字会残留下来,很难查.','https://picsum.photos/seed/testuser001ElementPlus%E8%A1%A8%E5%8D%95%E6%A0%A1%E9%AA%8C/640/400','已发布',24,26,'2026-11-28 23:01:39','2026-11-28 23:01:39'),(68,'一次线上故障复盘','根因是连接池配置过小,高并发下请求排队超时.事后补了监控指标和压测流程,也把超时时间从默认值改成显式配置,避免下次再靠猜.','https://picsum.photos/seed/testuser001%E4%B8%80%E6%AC%A1%E7%BA%BF%E4%B8%8A%E6%95%85%E9%9A%9C%E5%A4%8D%E7%9B%98/640/400','草稿',27,26,'2026-11-28 23:01:39','2026-11-28 23:01:39'),(69,'Docker镜像瘦身技巧','多阶段构建把编译环境和运行环境分开,基础镜像换成 alpine 或 distroless,合并 RUN 减少层数,最后用 .dockerignore 把 target 和 node_modules 挡在外面.','https://picsum.photos/seed/testuser001Docker%E9%95%9C%E5%83%8F%E7%98%A6%E8%BA%AB%E6%8A%80%E5%B7%A7/640/400','已发布',35,26,'2026-11-28 23:01:39','2026-11-28 23:01:39'),(70,'Nginx反向代理配置','proxy_pass 末尾带不带斜杠会改变路径拼接结果;upstream 里配 keepalive 减少握手;静态资源单独 location 并设置长缓存,接口请求再加一层超时和重试.','https://picsum.photos/seed/testuser001Nginx%E5%8F%8D%E5%90%91%E4%BB%A3%E7%90%86%E9%85%8D%E7%BD%AE/640/400','草稿',25,26,'2026-11-28 23:01:39','2026-11-28 23:01:39'),(71,'Vue3组合式API入门','setup 里用 ref 和 reactive 管状态,computed 处理派生数据,onMounted 里发请求.相比选项式写法,逻辑按功能聚合,复用抽成组合函数即可,不用再被 this 绕晕.','https://picsum.photos/seed/jeangVue3%E7%BB%84%E5%90%88%E5%BC%8FAPI%E5%85%A5%E9%97%A8/640/400','草稿',36,3,'2026-11-28 23:09:04','2026-11-28 23:23:29'),(72,'SpringBoot三层架构实践','Controller 只做参数校验和响应封装,Service 承载业务规则,Mapper 负责 SQL.层与层之间用接口解耦,单元测试时更容易替换实现,也不会让 Controller 变成什么都干的上帝类.','https://picsum.photos/seed/jeangSpringBoot%E4%B8%89%E5%B1%82%E6%9E%B6%E6%9E%84%E5%AE%9E%E8%B7%B5/640/400','已发布',37,3,'2026-11-28 23:09:04','2026-11-28 23:09:04'),(73,'MySQL索引优化笔记','联合索引遵守最左前缀;范围查询之后的列走不了索引;区分度低的列单独建索引收益很小.排查慢查询先用 explain 看 type 和 rows,再决定加不加覆盖索引减少回表.','https://picsum.photos/seed/jeangMySQL%E7%B4%A2%E5%BC%95%E4%BC%98%E5%8C%96%E7%AC%94%E8%AE%B0/640/400','已发布',38,3,'2026-11-28 23:09:04','2026-11-28 23:11:28'),(74,'CSSGrid布局速查','grid-template-columns 定义列轨道,gap 控制间距,place-items 一行完成水平垂直居中.响应式用 repeat(auto-fit, minmax(240px, 1fr)) 基本能覆盖大部分卡片列表.','https://picsum.photos/seed/jeangCSSGrid%E5%B8%83%E5%B1%80%E9%80%9F%E6%9F%A5/640/400','已发布',36,3,'2026-11-28 23:09:04','2026-11-28 23:13:32'),(75,'TypeScript泛型实战','泛型让函数在保持类型安全的前提下复用:function pick<T, K extends keyof T>(obj: T, key: K): T[K].约束用 extends,默认值用 =,推导不出来时再手动指定.','https://picsum.photos/seed/jeangTypeScript%E6%B3%9B%E5%9E%8B%E5%AE%9E%E6%88%98/640/400','已发布',36,3,'2026-11-28 23:09:04','2026-11-28 23:14:18'),(76,'Redis缓存穿透与击穿','穿透用空值缓存或布隆过滤器挡住不存在的 key;击穿用互斥锁或逻辑过期;雪崩给过期时间加随机抖动,避免同一时刻大面积失效.','https://picsum.photos/seed/jeangRedis%E7%BC%93%E5%AD%98%E7%A9%BF%E9%80%8F%E4%B8%8E%E5%87%BB%E7%A9%BF/640/400','已发布',38,3,'2026-11-28 23:09:04','2026-11-28 23:09:04'),(77,'ElementPlus表单校验','rules 的 trigger 选 blur 还是 change 取决于交互;自定义规则用 validator 回调;切换表单模式时记得 clearValidate,否则上一轮的红字会残留下来,很难查.','https://picsum.photos/seed/jeangElementPlus%E8%A1%A8%E5%8D%95%E6%A0%A1%E9%AA%8C/640/400','已发布',36,3,'2026-11-28 23:09:04','2026-11-28 23:09:04'),(78,'一次线上故障复盘','根因是连接池配置过小,高并发下请求排队超时.事后补了监控指标和压测流程,也把超时时间从默认值改成显式配置,避免下次再靠猜.','https://picsum.photos/seed/jeang%E4%B8%80%E6%AC%A1%E7%BA%BF%E4%B8%8A%E6%95%85%E9%9A%9C%E5%A4%8D%E7%9B%98/640/400','已发布',39,3,'2026-11-28 23:09:04','2026-11-28 23:14:32'),(80,'Nginx反向代理配置','proxy_pass 末尾带不带斜杠会改变路径拼接结果;upstream 里配 keepalive 减少握手;静态资源单独 location 并设置长缓存,接口请求再加一层超时和重试.','https://picsum.photos/seed/jeangNginx%E5%8F%8D%E5%90%91%E4%BB%A3%E7%90%86%E9%85%8D%E7%BD%AE/640/400','草稿',37,3,'2026-11-28 23:09:04','2026-11-28 23:15:52');
/*!40000 ALTER TABLE `article` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `category`
--

DROP TABLE IF EXISTS `category`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `category` (
  `id` int unsigned NOT NULL AUTO_INCREMENT COMMENT 'ID',
  `category_name` varchar(32) COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '分类名称',
  `category_alias` varchar(32) COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '分类别名',
  `create_user` int unsigned NOT NULL COMMENT '创建人ID',
  `create_time` datetime NOT NULL COMMENT '创建时间',
  `update_time` datetime NOT NULL COMMENT '修改时间',
  PRIMARY KEY (`id`),
  KEY `idx_category_create_user` (`create_user`),
  CONSTRAINT `fk_category_create_user` FOREIGN KEY (`create_user`) REFERENCES `user` (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=44 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='分类表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `category`
--

LOCK TABLES `category` WRITE;
/*!40000 ALTER TABLE `category` DISABLE KEYS */;
INSERT INTO `category` VALUES (2,'demo','as',4,'2026-11-25 23:50:23','2026-11-25 23:50:23'),(8,'xiaoyan','doudi',4,'2026-11-26 20:29:55','2026-11-26 20:29:55'),(12,'前端','frontend',27,'2026-11-28 22:54:33','2026-11-28 22:54:33'),(13,'后端','backend',27,'2026-11-28 22:54:33','2026-11-28 22:54:33'),(14,'数据库','database',27,'2026-11-28 22:54:33','2026-11-28 22:54:33'),(15,'随笔','essay',27,'2026-11-28 22:54:33','2026-11-28 22:54:33'),(16,'前端','frontend',28,'2026-11-28 22:54:33','2026-11-28 22:54:33'),(17,'后端','backend',28,'2026-11-28 22:54:33','2026-11-28 22:54:33'),(18,'数据库','database',28,'2026-11-28 22:54:33','2026-11-28 22:54:33'),(19,'随笔','essay',28,'2026-11-28 22:54:33','2026-11-28 22:54:33'),(20,'前端','frontend',29,'2026-11-28 22:54:33','2026-11-28 22:54:33'),(21,'后端','backend',29,'2026-11-28 22:54:33','2026-11-28 22:54:33'),(22,'数据库','database',29,'2026-11-28 22:54:33','2026-11-28 22:54:33'),(23,'随笔','essay',29,'2026-11-28 22:54:33','2026-11-28 22:54:33'),(24,'前端','frontend',26,'2026-11-28 22:54:33','2026-11-28 22:54:33'),(25,'后端','backend',26,'2026-11-28 22:54:33','2026-11-28 22:54:33'),(26,'数据库','database',26,'2026-11-28 22:54:33','2026-11-28 22:54:33'),(27,'随笔','essay',26,'2026-11-28 22:54:33','2026-11-28 22:54:33'),(28,'算法','algorithm',27,'2026-11-28 23:01:39','2026-11-28 23:01:39'),(29,'工具','tooling',27,'2026-11-28 23:01:39','2026-11-28 23:01:39'),(30,'算法','algorithm',28,'2026-11-28 23:01:39','2026-11-28 23:01:39'),(31,'工具','tooling',28,'2026-11-28 23:01:39','2026-11-28 23:01:39'),(32,'算法','algorithm',29,'2026-11-28 23:01:39','2026-11-28 23:01:39'),(33,'工具','tooling',29,'2026-11-28 23:01:39','2026-11-28 23:01:39'),(34,'算法','algorithm',26,'2026-11-28 23:01:39','2026-11-28 23:01:39'),(35,'工具','tooling',26,'2026-11-28 23:01:39','2026-11-28 23:01:39'),(36,'前端','frontend',3,'2026-11-28 23:09:04','2026-11-28 23:09:04'),(37,'后端','backend',3,'2026-11-28 23:09:04','2026-11-28 23:09:04'),(38,'数据库','database',3,'2026-11-28 23:09:04','2026-11-28 23:09:04'),(39,'随笔','essay',3,'2026-11-28 23:09:04','2026-11-28 23:09:04'),(40,'算法','algorithm',3,'2026-11-28 23:09:04','2026-11-28 23:09:04');
/*!40000 ALTER TABLE `category` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `user`
--

DROP TABLE IF EXISTS `user`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `user` (
  `id` int unsigned NOT NULL AUTO_INCREMENT COMMENT 'ID',
  `username` varchar(20) COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '用户名',
  `password` varchar(100) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `nickname` varchar(10) COLLATE utf8mb4_unicode_ci DEFAULT '' COMMENT '昵称',
  `email` varchar(128) COLLATE utf8mb4_unicode_ci DEFAULT '' COMMENT '邮箱',
  `user_pic` varchar(1024) COLLATE utf8mb4_unicode_ci DEFAULT '' COMMENT '头像',
  `create_time` datetime NOT NULL COMMENT '创建时间',
  `update_time` datetime NOT NULL COMMENT '修改时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_user_username` (`username`)
) ENGINE=InnoDB AUTO_INCREMENT=32 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='用户表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `user`
--

LOCK TABLES `user` WRITE;
/*!40000 ALTER TABLE `user` DISABLE KEYS */;
INSERT INTO `user` VALUES (3,'jeang','6f4c4b67ce90198e6a0fcdb3650119eb','JeangJia','2609231566@qq.com','https://i0.hdslb.com/bfs/new_dyn/4a9bda3c4cb3a0fd8ff0c70dfc393b733546966858401857.jpg','2026-11-24 23:24:29','2026-11-28 23:23:21'),(4,'jeangjia','db167d82705cf043d15892dec08d5f8e','','','https://www.baidu.com/img/PCtm_d9c8750bed0b3c7d089fa7d55720d6cf.png','2026-11-25 12:45:09','2026-11-25 21:52:49'),(26,'testuser001','e10adc3949ba59abbe56e057f20f883e','测试号','testuser001@example.com','','2026-11-28 21:44:05','2026-11-28 22:55:01'),(27,'zhangsan01','e10adc3949ba59abbe56e057f20f883e','张三','zhangsan01@example.com','','2026-11-28 22:54:33','2026-11-28 22:55:00'),(28,'lisi2026','e10adc3949ba59abbe56e057f20f883e','李四','lisi2026@example.com','','2026-11-28 22:54:33','2026-11-28 22:55:00'),(29,'wangwu888','e10adc3949ba59abbe56e057f20f883e','王五','wangwu888@example.com','','2026-11-28 22:54:33','2026-11-28 22:55:00');
/*!40000 ALTER TABLE `user` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `comment`
--

DROP TABLE IF EXISTS `comment`;
CREATE TABLE `comment` (
  `id` int unsigned NOT NULL AUTO_INCREMENT COMMENT 'ID',
  `article_id` int unsigned NOT NULL COMMENT '文章ID',
  `user_id` int unsigned NOT NULL COMMENT '评论人ID',
  `parent_id` int unsigned DEFAULT NULL COMMENT '父评论ID,NULL 表示一级评论',
  `content` varchar(500) COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '评论内容',
  `create_time` datetime NOT NULL COMMENT '创建时间',
  PRIMARY KEY (`id`),
  KEY `idx_comment_article` (`article_id`, `create_time`),
  KEY `idx_comment_user` (`user_id`),
  KEY `idx_comment_parent` (`parent_id`),
  CONSTRAINT `fk_comment_article` FOREIGN KEY (`article_id`) REFERENCES `article` (`id`) ON DELETE CASCADE,
  CONSTRAINT `fk_comment_user` FOREIGN KEY (`user_id`) REFERENCES `user` (`id`) ON DELETE CASCADE,
  CONSTRAINT `fk_comment_parent` FOREIGN KEY (`parent_id`) REFERENCES `comment` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='文章评论表';

--
-- Table structure for table `article_like`
--

DROP TABLE IF EXISTS `article_like`;
CREATE TABLE `article_like` (
  `id` int unsigned NOT NULL AUTO_INCREMENT COMMENT 'ID',
  `article_id` int unsigned NOT NULL COMMENT '文章ID',
  `user_id` int unsigned NOT NULL COMMENT '点赞人ID',
  `create_time` datetime NOT NULL COMMENT '点赞时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_like_article_user` (`article_id`, `user_id`),
  KEY `idx_like_user` (`user_id`),
  CONSTRAINT `fk_like_article` FOREIGN KEY (`article_id`) REFERENCES `article` (`id`) ON DELETE CASCADE,
  CONSTRAINT `fk_like_user` FOREIGN KEY (`user_id`) REFERENCES `user` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='文章点赞表';

--
-- Table structure for table `article_favorite`
--

DROP TABLE IF EXISTS `article_favorite`;
CREATE TABLE `article_favorite` (
  `id` int unsigned NOT NULL AUTO_INCREMENT COMMENT 'ID',
  `article_id` int unsigned NOT NULL COMMENT '文章ID',
  `user_id` int unsigned NOT NULL COMMENT '收藏人ID',
  `create_time` datetime NOT NULL COMMENT '收藏时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_fav_article_user` (`article_id`, `user_id`),
  KEY `idx_fav_user` (`user_id`),
  CONSTRAINT `fk_fav_article` FOREIGN KEY (`article_id`) REFERENCES `article` (`id`) ON DELETE CASCADE,
  CONSTRAINT `fk_fav_user` FOREIGN KEY (`user_id`) REFERENCES `user` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='文章收藏表';

/*!40103 SET TIME_ZONE=@OLD_TIME_ZONE */;

/*!40101 SET SQL_MODE=@OLD_SQL_MODE */;
/*!40014 SET FOREIGN_KEY_CHECKS=@OLD_FOREIGN_KEY_CHECKS */;
/*!40014 SET UNIQUE_CHECKS=@OLD_UNIQUE_CHECKS */;
/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
/*!40111 SET SQL_NOTES=@OLD_SQL_NOTES */;

-- Dump completed on 2026-11-28 23:58:49

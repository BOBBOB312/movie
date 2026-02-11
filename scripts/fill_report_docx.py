#!/usr/bin/env python3

from __future__ import annotations

from pathlib import Path

from docx import Document


SRC = Path(
    "/Users/zzz/project/movie/docs/学号-姓名-软件开发与网络实践综合设计报告(25秋).docx"
)
OUT = Path(
    "/Users/zzz/project/movie/docs/学号-姓名-软件开发与网络实践综合设计报告(25秋)-已填写.docx"
)


def replace_paragraph_text(doc) -> None:
    interface_titles = [
        "接口1：POST /api/v1/auth/register（用户注册）",
        "接口2：POST /api/v1/auth/login（用户登录）",
        "接口3：GET /api/v1/movies（电影列表查询）",
        "接口4：GET /api/v1/movies/{id}（电影详情）",
        "接口5：POST /api/v1/movies/{id}/ratings（电影评分）",
        "接口6：POST /api/v1/movies/{movieId}/reviews（发布影评）",
    ]
    interface_title_idx = 0

    replacements = {
        "JDK：": "JDK：17",
        "中间件类型及版本：": "中间件类型及版本：Spring Boot 3.3.2、Spring Cloud Gateway（网关）、Maven 3.9.8",
        "数据库类型及版本：": "数据库类型及版本：PostgreSQL 16、MongoDB 7、Redis 7",
        "内存：": "内存：8GB（建议，最低4GB）",
        "浏览器：": "浏览器：Chrome 120+ / Edge 120+",
        "IDE：": "IDE：IntelliJ IDEA 2023.x、VS Code",
        "版本控制：": "版本控制：Git + GitHub",
        "数据库设计工具：": "数据库设计工具：DBeaver、MongoDB Compass、RedisInsight",
        "开发技术": "开发技术：Java 17、Spring Boot、Spring Data JPA、Spring Data MongoDB、Spring Data Redis、JWT、Bootstrap 5",
        "……": "操作系统：macOS / Windows / Linux；容器化：Docker + Docker Compose",
        "【使用的Web框架，版本，简要介绍。】": "后端采用 Spring Boot 3.3.2 构建 RESTful 微服务，网关采用 Spring Cloud Gateway 统一路由转发与跨域处理；前端采用 Bootstrap 5.3.3 构建响应式页面。",
        "【包括Postgresql、 MongoDB、Neo4j等数据库的简要介绍，不用太多，基本描述即可，不要大篇幅复制粘贴。】": "系统采用多数据库架构：PostgreSQL 存储结构化核心业务数据（用户、电影、评分、收藏等）；MongoDB 存储影评与评论等文档数据；Redis 用于缓存、登录状态与接口限流。",
        "【自行补充URL，如/api/v1/xxxxxxx】": "见本节各接口标题（统一前缀 /api/v1）",
        "【自行补充功能描述】": "提供标准 REST 接口完成对应业务操作，并返回统一 CommonResponse 结构。",
        "【自行补充参数类型，如application/json】": "application/json",
        "【自行补充下表内容】": "详见下表，按“参数名称-说明-是否必填-数据类型”进行定义。",
        "【自行补充示例参数】": '{"username":"testuser","password":"password123"}',
        "【自行补充示例响应】": '{"code":0,"message":"success","data":{}}',
        "描述通过该接口的调用实现何种功能，与用户的交互是什么等等，": "该接口用于支撑前端页面的核心交互流程，用户在页面发起操作后，后端返回结构化数据并驱动页面更新。",
        "【描述通过该接口的调用实现何种功能，与用户的交互是什么等等】": "该接口用于完成对应业务动作（查询/提交/评分/评论），前端根据响应结果进行提示与渲染。",
        "【描述通过该接口的调用实现何种功能，与用户的交互是什么等等。】": "该接口用于完成对应业务动作（查询/提交/评分/评论），前端根据响应结果进行提示与渲染。",
        "【前端调用接口的关键代码】": "前端通过 fetch/axios 调用网关接口，例如：fetch('/api/v1/movies?page=0&size=10').then(r=>r.json()).then(setData)。",
        "【实现或运行效果的截图（不要太多，关键截图）】": "关键效果截图建议包括：登录成功页、电影列表页、电影详情页、评分提交成功提示、影评发布成功提示。",
        "【实现或运行效果的截图（不要太多，关键截图": "关键效果截图建议包括：登录成功页、电影列表页、电影详情页、评分提交成功提示、影评发布成功提示。",
    }

    for p in doc.paragraphs:
        t = p.text.strip()
        if not t:
            continue

        if t == "XXX接口" and interface_title_idx < len(interface_titles):
            p.text = interface_titles[interface_title_idx]
            interface_title_idx += 1
            continue

        for old, new in replacements.items():
            if t == old:
                p.text = new
                break
            if old in t and "【" in t:
                p.text = t.replace(old, new)
                break


def fill_tables(doc) -> None:
    for tbl in doc.tables:
        if not tbl.rows:
            continue
        headers = [c.text.strip() for c in tbl.rows[0].cells]

        if (
            headers == ["参数名称", "参数说明", "请求类型", "必须", "数据类型"]
            and len(tbl.rows) >= 2
        ):
            tbl.rows[1].cells[0].text = "userId"
            tbl.rows[1].cells[1].text = "当前用户ID"
            tbl.rows[1].cells[2].text = "query/body"
            tbl.rows[1].cells[3].text = "是"
            tbl.rows[1].cells[4].text = "Long"
            if len(tbl.rows) >= 3:
                tbl.rows[2].cells[0].text = "keyword"
                tbl.rows[2].cells[1].text = "搜索关键词"
                tbl.rows[2].cells[2].text = "query"
                tbl.rows[2].cells[3].text = "否"
                tbl.rows[2].cells[4].text = "String"

        if headers == ["参数名称", "参数说明", "数据类型"] and len(tbl.rows) >= 2:
            tbl.rows[1].cells[0].text = "code"
            tbl.rows[1].cells[1].text = "业务状态码，0表示成功"
            tbl.rows[1].cells[2].text = "Integer"
            if len(tbl.rows) >= 3:
                tbl.rows[2].cells[0].text = "message"
                tbl.rows[2].cells[1].text = "响应消息"
                tbl.rows[2].cells[2].text = "String"


def main() -> None:
    doc = Document(str(SRC))
    replace_paragraph_text(doc)
    fill_tables(doc)
    doc.save(str(OUT))
    print(f"generated: {OUT}")


if __name__ == "__main__":
    main()

# 百分考开放平台 Java SDK

[![CI](https://github.com/baifenkao/baifenkao-open-sdk-java/actions/workflows/ci.yml/badge.svg)](https://github.com/baifenkao/baifenkao-open-sdk-java/actions/workflows/ci.yml)
[![Maven Central](https://img.shields.io/maven-central/v/com.baifenkao/baifenkao-open-sdk)](https://central.sonatype.com/artifact/com.baifenkao/baifenkao-open-sdk)
[![Java 8+](https://img.shields.io/badge/Java-8%2B-blue)](#maven-依赖)
[![MIT License](https://img.shields.io/badge/License-MIT-green)](LICENSE)

这是[百分考](https://www.baifenkao.com)在线考试系统官方开放平台 Java SDK，面向企业 OA、HR 和 ERP 系统集成，支持应用鉴权、企业单点登录（SSO）以及组织架构中的部门和学员同步。

## 核心特性

- 核心 SDK 兼容 JDK 8 及以上版本，零 Spring 依赖。Spring Boot 2.7、3.x 和 4.x 应用可选用对应的 Starter。
- 自动缓存应用 Token，默认提前 120 秒刷新。业务调用收到 HTTP 401 且业务码为 `UNAUTHENTICATED` 时，自动刷新 Token 并重试一次。
- 部门批量同步、学员批量同步和删除可按每 100 条自动分片，并将结果下标映射回原始列表。
- `PatchField` 区分省略、显式清空和设置新值。比如学员更新时省略邮箱可保留原值，调用 `clearEmail()` 会发送显式 `null`。
- SDK 日志对应用密钥、应用 Token、一次性登录码和手机号脱敏。可用响应中的 `traceId` 排查接口问题。

## Maven 依赖

按宿主环境任选一项（已发布至 Maven Central）。源码联调可在仓库根目录运行 `mvn -B clean install`。

| 宿主环境 | Maven 坐标 | Java |
| --- | --- | --- |
| 纯 Java | `com.baifenkao:baifenkao-open-sdk:1.0.0` | 8+ |
| Spring Boot 2.7.x | `com.baifenkao:baifenkao-open-spring-boot2-starter:1.0.0` | 8+ |
| Spring Boot 3.x / 4.x | `com.baifenkao:baifenkao-open-spring-boot-starter:1.0.0` | 17+ |

```xml
<dependency>
    <groupId>com.baifenkao</groupId>
    <artifactId>baifenkao-open-sdk</artifactId>
    <version>1.0.0</version>
</dependency>
```

两个 Starter 都传递引入核心 SDK。Spring Boot 版本由宿主项目管理。

## 3 分钟快速开始

在百分考管理后台「系统 → 开放平台 → 应用凭证」获取 AppID 和 AppSecret，并分别配置到进程环境变量 `BAIFENKAO_OPEN_APP_ID` 和 `BAIFENKAO_OPEN_APP_SECRET`。以下代码会同步一个部门并查询该部门，建议使用测试企业的凭证。

```java
import com.baifenkao.open.BaifenkaoOpenClient;
import com.baifenkao.open.BaifenkaoOpenConfig;
import com.baifenkao.open.model.department.DepartmentUpsertRequest;

public class QuickStart {
    public static void main(String[] args) {
        BaifenkaoOpenConfig config = BaifenkaoOpenConfig.builder()
                .appId(System.getenv("BAIFENKAO_OPEN_APP_ID"))
                .appSecret(System.getenv("BAIFENKAO_OPEN_APP_SECRET"))
                .build();

        try (BaifenkaoOpenClient client = new BaifenkaoOpenClient(config)) {
            client.departments().upsert(DepartmentUpsertRequest.builder("DEPT-001")
                    .name("示例部门")
                    .build());
            System.out.println(client.departments().get("DEPT-001").getDepartment().getName());
        }
    }
}
```

业务调用会自动获取应用 Token。服务端应用可复用同一个客户端，并在应用关闭时调用 `close()`。[接入示例](examples/README.md)包含学员同步、批量分片和企业 SSO 回跳。

## Spring Boot 配置

添加对应的 Starter 后，在 `application.yml` 中配置：

```yaml
baifenkao:
  open:
    app-id: "${BAIFENKAO_OPEN_APP_ID:}"
    app-secret: "${BAIFENKAO_OPEN_APP_SECRET:}"
    enabled: true
    base-url: https://api.baifenkao.com
    connect-timeout-millis: 5000
    read-timeout-millis: 15000
    token-refresh-ahead-seconds: 120
    max-rate-limit-retries: 0
```

两项凭证均有值时，Starter 自动注册可通过构造器注入的 `BaifenkaoOpenClient`，由 Spring 在容器关闭时调用 `close()`。设置 `enabled: false` 可关闭自动装配。应用也可以注册自己的 `BaifenkaoOpenClient` Bean 来接管配置和生命周期。示例中的其他配置均为默认值，其中 `max-rate-limit-retries` 大于零时启用 429 退避重试。

两个 Starter 都优先使用应用注册的 `HttpTransport` 和 `AccessTokenProvider` Bean，缺少任一 Bean 时使用对应的默认实现。自定义 Bean 的生命周期由 Spring 管理。多节点应用可以通过自定义 `AccessTokenProvider` 共享 Token，例如将 Token 缓存在 Redis 中。纯 Java 应用可通过 `BaifenkaoOpenClient(config, transport, tokenProvider)` 注入，此时客户端负责关闭传入的 `transport`。

## 接口能力

以下 13 个接口均使用 `POST` 和 JSON，请求路径以 `/api/integration/v1` 开头。

| 路径后缀 | SDK 方法 | 能力 |
| --- | --- | --- |
| `/auth/token` | `auth().issueAccessToken()` | 用应用凭证获取 Token |
| `/sso/code` | `sso().issueLoginCode(...)` | 为已认证且已关联的学员签发一次性登录码 |
| `/departments/upsert` | `departments().upsert(...)` | 按外部 ID 创建或更新部门 |
| `/departments/batch-upsert` | `departments().batchUpsert(...)` | 每批同步 1–100 个部门 |
| `/departments/delete` | `departments().delete(...)` | 删除满足删除条件的部门 |
| `/departments/get` | `departments().get(...)` | 查询部门及其上级 |
| `/departments/list` | `departments().list(...)` | 分页查询部门，可按上级筛选 |
| `/users/upsert` | `users().upsert(...)` | 按外部 ID 创建或更新学员 |
| `/users/batch-upsert` | `users().batchUpsert(...)` | 每批同步 1–100 名学员 |
| `/users/delete` | `users().delete(...)` | 删除满足删除条件的学员 |
| `/users/batch-delete` | `users().batchDelete(...)` | 每批删除 1–100 名学员 |
| `/users/get` | `users().get(...)` | 查询学员详情 |
| `/users/list` | `users().list(...)` | 分页查询学员，可按部门或状态筛选 |

超过 100 条时，可使用 `departments().batchUpsertAll(...)`、`users().batchUpsertAll(...)` 或 `users().batchDeleteAll(...)`。对返回的 `BatchResult`，分别检查 `getSucceeded()` 和 `getFailed()`。批次完成时，其请求级结果可以为 `OK`，同时包含逐条失败。

## 异常处理与业务码

HTTP 200 且响应 `code` 为 `OK` 表示请求成功。其他平台响应由 `BaifenkaoApiException` 报告，可通过 `getHttpStatus()`、`getCode()` 和 `getTraceId()` 分支处理及追踪问题。网络、IO 或反序列化失败由 `BaifenkaoTransportException` 报告。

使用 `com.baifenkao.open.model.ErrorCode` 中的常量判断业务结果。例如，遇到 `INVALID_CREDENTIALS` 时检查应用凭证，遇到 `RATE_LIMIT_EXCEEDED` 时降低请求频率并退避。批量操作的逐条失败从 `getFailed()` 读取业务码和原始输入下标。

[OpenAPI 3.0.3 规范](openapi/openapi.yaml)包含 13 个接口的请求和响应 Schema、字段可空语义及全部 20 个官方业务码。

## 构建与测试

构建完整 Maven reactor 需要 JDK 17 或以上版本。运行 `mvn -B clean verify` 可构建核心 SDK 和两个 Starter 并运行测试。CI 在 JDK 17 和 21 上执行此命令。

## 官方链接

- [百分考官网](https://www.baifenkao.com)
- [开放平台文档](https://docs.baifenkao.com/open-platform/overview.html)
- [百分考 MCP](https://github.com/baifenkao/baifenkao-mcp)
- [联系支持](https://docs.baifenkao.com/support/contact.html)

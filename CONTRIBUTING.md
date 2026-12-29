# 贡献指南

欢迎为百分考开放平台 Java SDK 提交 Issue 和 Pull Request。

## 本地构建与验证

仓库采用 Maven 多模块结构，本地完整构建需要 JDK 17 或以上版本：

```bash
mvn -B clean verify
```

## 开发约束

- **JDK 兼容基线**：`baifenkao-open-sdk` 与 `baifenkao-open-spring-boot2-starter` 必须保持 JDK 8（`--release 8`）兼容，不得引入 JDK 9+ API；`baifenkao-open-spring-boot-starter` 面向 Spring Boot 3.x / 4.x（JDK 17+）。
- **契约对齐**：接口路径、字段语义和错误码以[百分考开放平台文档](https://docs.baifenkao.com/open-platform/overview.html)及仓库内 [OpenAPI 规范](openapi/openapi.yaml) 为准。
- **敏感信息脱敏**：日志、异常与 `toString()` 中不得输出 `appSecret`、`accessToken`、一次性登录码或手机号原文。
- **测试覆盖**：修改协议、鉴权、重试、分片或自动装配逻辑时，请补充对应的单元测试或 MockWebServer 契约测试。

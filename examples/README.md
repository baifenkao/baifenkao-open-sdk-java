# 接入示例

示例可复制到独立 Maven 项目的 `src/main/java/com/baifenkao/open/examples/`。依赖坐标见 [SDK README](../README.md#maven-依赖)。

## 纯 Java 同步

1. 添加 `com.baifenkao:baifenkao-open-sdk`，在当前进程环境中设置 `BAIFENKAO_OPEN_APP_ID` 和 `BAIFENKAO_OPEN_APP_SECRET`。
2. 运行 [QuickStartExample](QuickStartExample.java) 的 `main`。它向配置凭证所属企业写入一个示例部门和一组示例学员，请使用测试企业。
3. 125 条学员记录通过 `users().batchUpsertAll(...)` 拆成两批。失败结果的 `index` 对应原始列表，可据此修正并补提。部门全量同步可用 `departments().batchUpsertAll(...)`，按上级先于下级的顺序组织输入。

## Spring Boot 企业单点登录

1. 在 Spring MVC 应用中添加与宿主 Spring Boot 版本匹配的 SDK Starter。Boot 2.7 使用 `baifenkao-open-spring-boot2-starter`，Boot 3.x / 4.x 使用 `baifenkao-open-spring-boot-starter`。
2. 将 [application-example.yml](application-example.yml) 复制到 `src/main/resources/`，用 `--spring.profiles.active=example` 启用。填写应用凭证，并将管理后台提供的电脑端和手机网页登录重定向完整地址分别写入 `BAIFENKAO_SSO_PC_REDIRECT_URL` 和 `BAIFENKAO_SSO_H5_REDIRECT_URL`。
3. 将 [SpringBootSsoControllerExample](SpringBootSsoControllerExample.java) 放在宿主组件扫描范围，在百分考管理后台将企业登录地址配置为 `https://sso.example.com/sso/baifenkao`（替换为实际 HTTPS 地址）。
4. 在企业身份验证流程中保留 `client=pc|h5`，认证后回到该控制器。示例直接使用已认证的 `Principal.getName()` 作为 `externalUserId`。如果企业登录名与同步标识不同，先按企业身份查询已同步的外部用户 ID。
5. 控制器签发一次性登录码，并按终端向配置的百分考地址返回 HTTP 302。记录 SSO 请求时应省略回跳 URL 中的 `code`。

Spring Boot 2.7 也可以仅添加核心包并手动注册 `@Bean(destroyMethod = "close")`。在 Bean 工厂方法中按纯 Java 示例构建 `BaifenkaoOpenClient`，控制器仍可通过构造器注入该客户端。

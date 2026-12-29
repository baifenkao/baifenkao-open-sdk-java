package com.baifenkao.open.examples;

import com.baifenkao.open.BaifenkaoOpenClient;
import com.baifenkao.open.BaifenkaoOpenConfig;
import com.baifenkao.open.model.BatchResult;
import com.baifenkao.open.model.department.DepartmentUpsertRequest;
import com.baifenkao.open.model.sso.LoginCode;
import com.baifenkao.open.model.user.StudentFailure;
import com.baifenkao.open.model.user.StudentUpsertRequest;
import com.baifenkao.open.model.user.StudentUpsertedRow;

import java.util.ArrayList;
import java.util.List;

public final class QuickStartExample {
    private QuickStartExample() {
    }

    public static void main(String[] args) {
        BaifenkaoOpenConfig config = BaifenkaoOpenConfig.builder()
                .appId(requireEnv("BAIFENKAO_OPEN_APP_ID"))
                .appSecret(requireEnv("BAIFENKAO_OPEN_APP_SECRET"))
                .build();

        try (BaifenkaoOpenClient client = new BaifenkaoOpenClient(config)) {
            String departmentId = "DEMO-DEPT";
            String userId = "DEMO-EMP-001";
            client.departments().upsert(DepartmentUpsertRequest.builder(departmentId)
                    .name("示例部门")
                    .build());
            client.users().upsert(StudentUpsertRequest.builder(userId)
                    .name("示例学员")
                    .externalDepartmentId(departmentId)
                    .build());

            List<StudentUpsertRequest> students = new ArrayList<>();
            for (int index = 1; index <= 125; index++) {
                students.add(StudentUpsertRequest.builder("DEMO-BATCH-" + index)
                        .name("示例学员 " + index)
                        .externalDepartmentId(departmentId)
                        .build());
            }
            BatchResult<StudentUpsertedRow, StudentFailure> result = client.users().batchUpsertAll(students);
            System.out.printf("批量同步成功 %d 条，失败 %d 条%n",
                    result.getSucceeded().size(), result.getFailed().size());
            for (StudentFailure failure : result.getFailed()) {
                System.err.printf("输入下标 %d，业务码 %s%n", failure.getIndex(), failure.getCode());
            }

            // 实际 SSO 接入从已认证的企业会话取得 userId，并将登录码用于浏览器回跳。
            LoginCode loginCode = client.sso().issueLoginCode(userId);
            System.out.printf("已签发一次性登录码，有效期 %d 秒%n", loginCode.getExpiresIn());
        }
    }

    private static String requireEnv(String name) {
        String value = System.getenv(name);
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalStateException("Missing environment variable " + name);
        }
        return value;
    }
}

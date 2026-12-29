package com.baifenkao.open.service;

import com.baifenkao.open.model.department.DepartmentListRequest;
import com.baifenkao.open.model.sso.LoginCode;
import com.baifenkao.open.model.sso.LoginCodeRequest;
import com.baifenkao.open.model.user.StudentListRequest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

class SsoServiceContractTest extends BusinessApiContract {
    @Test
    void issuesLoginCodesWithEitherOverload() throws Exception {
        enqueue("{\"code\":\"single-use-code-one\",\"expiresIn\":60}");
        enqueue("{\"code\":\"single-use-code-two\",\"expiresIn\":90}");

        LoginCode first = client.sso().issueLoginCode("learner-1");
        LoginCode second = client.sso().issueLoginCode(new LoginCodeRequest("learner-2"));
        assertEquals("single-use-code-one", first.getCode());
        assertEquals(60, first.getExpiresIn());
        assertFalse(first.toString().contains(first.getCode()));
        assertEquals("single-use-code-two", second.getCode());
        assertEquals(90, second.getExpiresIn());

        assertTokenRequest();
        assertRequest("/sso/code", "{\"externalUserId\":\"learner-1\"}");
        assertRequest("/sso/code", "{\"externalUserId\":\"learner-2\"}");
    }

    @ParameterizedTest
    @CsvSource({
            "https://example.com/sso, https://example.com/sso?code=a+b%2B%26%3D%2F%E4%B8%AD",
            "https://example.com/sso?next=%2Fhome, https://example.com/sso?next=%2Fhome&code=a+b%2B%26%3D%2F%E4%B8%AD",
            "https://example.com/sso#done?x=1, https://example.com/sso?code=a+b%2B%26%3D%2F%E4%B8%AD#done?x=1",
            "https://example.com/sso?#done, https://example.com/sso?code=a+b%2B%26%3D%2F%E4%B8%AD#done",
            "https://example.com/sso?next=%2Fhome&, https://example.com/sso?next=%2Fhome&code=a+b%2B%26%3D%2F%E4%B8%AD"
    })
    void appendsEncodedCodeBeforeFragment(String baseUrl, String expectedUrl) {
        assertEquals(expectedUrl, client.sso().buildRedirectUrl(baseUrl, "a b+&=/中"));
        assertRequestCount(0);
    }

    @Test
    void reusesBearerTokenAcrossAllBusinessServices() throws Exception {
        enqueue("{\"code\":\"single-use-code\",\"expiresIn\":60}");
        enqueue("{\"items\":[],\"totalCount\":0,\"pageNumber\":1,\"pageSize\":20,\"totalPages\":0}");
        enqueue("{\"items\":[],\"totalCount\":0,\"pageNumber\":1,\"pageSize\":20,\"totalPages\":0}");

        client.sso().issueLoginCode("learner-1");
        client.departments().list(DepartmentListRequest.builder().build());
        client.users().list(StudentListRequest.builder().build());

        assertTokenRequest();
        assertRequest("/sso/code", "{\"externalUserId\":\"learner-1\"}");
        assertRequest("/departments/list", "{}");
        assertRequest("/users/list", "{}");
        assertRequestCount(4);
    }
}

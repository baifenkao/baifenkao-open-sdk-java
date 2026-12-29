package com.baifenkao.open.examples;

import com.baifenkao.open.BaifenkaoOpenClient;
import com.baifenkao.open.model.sso.LoginCode;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.CacheControl;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.net.URI;
import java.security.Principal;

@RestController
public class SpringBootSsoControllerExample {
    private final BaifenkaoOpenClient client;
    private final String pcRedirectUrl;
    private final String h5RedirectUrl;

    public SpringBootSsoControllerExample(
            BaifenkaoOpenClient client,
            @Value("${example.baifenkao-sso.pc-redirect-url}") String pcRedirectUrl,
            @Value("${example.baifenkao-sso.h5-redirect-url}") String h5RedirectUrl) {
        this.client = client;
        this.pcRedirectUrl = pcRedirectUrl;
        this.h5RedirectUrl = h5RedirectUrl;
    }

    @GetMapping("/sso/baifenkao")
    public ResponseEntity<Void> callback(@RequestParam("client") String terminal, Principal principal) {
        if (principal == null) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED);
        }

        String redirectUrl;
        switch (terminal) {
            case "pc":
                redirectUrl = pcRedirectUrl;
                break;
            case "h5":
                redirectUrl = h5RedirectUrl;
                break;
            default:
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "client must be pc or h5");
        }

        // 此示例假定企业登录身份名就是同步学员时使用的 externalUserId。
        LoginCode loginCode = client.sso().issueLoginCode(principal.getName());
        URI location = URI.create(client.sso().buildRedirectUrl(redirectUrl, loginCode.getCode()));
        return ResponseEntity.status(HttpStatus.FOUND)
                .location(location)
                .cacheControl(CacheControl.noStore())
                .build();
    }
}

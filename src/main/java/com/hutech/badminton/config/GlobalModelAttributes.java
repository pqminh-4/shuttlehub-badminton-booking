package com.hutech.badminton.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

@ControllerAdvice
public class GlobalModelAttributes {

    @Value("${app.brand.name:ShuttleHub}")
    private String brandName;

    @Value("${app.brand.facility:Cụm sân cầu lông ShuttleHub Thủ Đức}")
    private String facilityName;

    @Value("${app.brand.address:128 Đường Võ Văn Ngân, TP. Thủ Đức, TP. Hồ Chí Minh}")
    private String facilityAddress;

    @Value("${app.brand.hotline:028 3896 8899}")
    private String hotline;

    @Value("${app.db-mode:MySQL}")
    private String dbMode;

    @ModelAttribute("brandName")
    public String brandName() {
        return brandName;
    }

    @ModelAttribute("facilityName")
    public String facilityName() {
        return facilityName;
    }

    @ModelAttribute("facilityAddress")
    public String facilityAddress() {
        return facilityAddress;
    }

    @ModelAttribute("hotline")
    public String hotline() {
        return hotline;
    }

    @ModelAttribute("dbMode")
    public String dbMode() {
        return dbMode;
    }

    @ModelAttribute("currentPrincipal")
    public CustomUserDetails currentPrincipal(@AuthenticationPrincipal CustomUserDetails principal) {
        return principal;
    }
}

package com.youlu.common.enums;

/**
 * 商城类型枚举
 *
 * @author water
 */
public enum MallTypeEnum {

    EXCHANGE("exchange", "星火商城", true, false),
    PLATFORM("platform", "财星优选", false, false),
    MEMBER("member", "会员商城", false, true),
    PURCHASE("purchase", "采购商城", false, true),
    TEAM("team", "团队商城", false, true);

    private final String code;
    private final String name;
    private final boolean exchangeMall;
    private final boolean auditRequired;

    MallTypeEnum(String code, String name, boolean exchangeMall, boolean auditRequired) {
        this.code = code;
        this.name = name;
        this.exchangeMall = exchangeMall;
        this.auditRequired = auditRequired;
    }

    public String getCode() {
        return code;
    }

    public String getName() {
        return name;
    }

    public boolean isExchangeMall() {
        return exchangeMall;
    }

    public boolean isAuditRequired() {
        return auditRequired;
    }

    public static MallTypeEnum fromCode(String code) {
        for (MallTypeEnum value : values()) {
            if (value.code.equals(code)) {
                return value;
            }
        }
        return null;
    }
}

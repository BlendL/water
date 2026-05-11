package com.youlu.client.dto;

import lombok.Data;

import javax.validation.constraints.DecimalMin;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.math.BigDecimal;

/**
 * 提现申请请求DTO
 *
 * @author water
 */
@Data
public class WithdrawApplyDTO {

    /** 申请提现金额（最低10元） */
    @NotNull(message = "提现金额不能为空")
    @DecimalMin(value = "10.0", message = "提现金额不能低于10元")
    private BigDecimal amount;

    /** 银行卡号 */
    @NotBlank(message = "银行卡号不能为空")
    private String bankAccount;

    /** 开户行 */
    @NotBlank(message = "开户行不能为空")
    private String bankName;

    /** 持卡人姓名 */
    @NotBlank(message = "持卡人姓名不能为空")
    private String accountName;
}

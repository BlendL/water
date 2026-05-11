ALTER TABLE `orders`
    ADD COLUMN `payment_method` varchar(32) DEFAULT NULL COMMENT '支付方式' AFTER `status`,
    ADD COLUMN `payment_receivable_no` varchar(64) DEFAULT NULL COMMENT '第三方支付流水号' AFTER `payment_method`,
    ADD COLUMN `stock_restored` tinyint(1) NOT NULL DEFAULT 0 COMMENT '库存是否已回补：0否1是' AFTER `payment_receivable_no`;

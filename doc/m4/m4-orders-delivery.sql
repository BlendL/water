ALTER TABLE `orders`
    ADD COLUMN `merchant_accept_status` varchar(16) DEFAULT NULL COMMENT '商家接单状态: pending, accepted, rejected（仅数量<10订单）' AFTER `status`,
    ADD COLUMN `delivery_user_id` bigint DEFAULT NULL COMMENT '配送员用户ID' AFTER `service_provider_id`,
    ADD COLUMN `event_distributed` tinyint(1) NOT NULL DEFAULT 0 COMMENT '是否已触发配送完成事件（0未触发1已触发）' AFTER `stock_restored`,
    ADD COLUMN `star_points_distributed` tinyint(1) NOT NULL DEFAULT 0 COMMENT '星火值是否已发放' AFTER `event_distributed`,
    ADD COLUMN `profit_distributed` tinyint(1) NOT NULL DEFAULT 0 COMMENT '分润是否已发放' AFTER `star_points_distributed`;

CREATE TABLE `grab_order_pool` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `order_id` bigint NOT NULL COMMENT '订单ID（关联orders.id）',
  `order_no` varchar(64) NOT NULL COMMENT '订单号（冗余，方便展示）',
  `expire_time` datetime NOT NULL COMMENT '过期时间',
  `status` char(1) DEFAULT '0' COMMENT '状态: 0待抢, 1已抢',
  `create_by` varchar(64) DEFAULT '' COMMENT '创建者',
  `create_time` datetime DEFAULT NULL COMMENT '创建时间',
  `update_by` varchar(64) DEFAULT '' COMMENT '更新者',
  `update_time` datetime DEFAULT NULL COMMENT '更新时间',
  `del_flag` char(1) DEFAULT '0' COMMENT '删除标志：0存在 2删除',
  `remark` varchar(500) DEFAULT NULL COMMENT '备注',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_grab_order_pool_order_id` (`order_id`),
  KEY `idx_grab_order_pool_status_expire` (`status`, `expire_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='抢单大厅表';

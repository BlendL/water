-- M2 商品管理权限点与菜单示例 SQL
-- 说明：以下 SQL 仅用于补齐 sys_menu 权限定义，前端路由/component 请按实际前端工程调整。

-- 一级菜单可挂在“系统管理”(menu_id=1) 下，也可按业务挂到独立目录。
insert into `sys_menu` (`menu_id`,`menu_name`,`parent_id`,`order_num`,`path`,`component`,`query`,`route_name`,`is_frame`,`is_cache`,`menu_type`,`visible`,`status`,`perms`,`icon`,`create_by`,`create_time`,`update_by`,`update_time`,`remark`) values
(2001,'商品管理',1,20,'product','mall/product/index','','',1,0,'C','0','0','system:product:list','shopping','admin',now(),'','', 'M2商品管理菜单');

insert into `sys_menu` (`menu_id`,`menu_name`,`parent_id`,`order_num`,`path`,`component`,`query`,`route_name`,`is_frame`,`is_cache`,`menu_type`,`visible`,`status`,`perms`,`icon`,`create_by`,`create_time`,`update_by`,`update_time`,`remark`) values
(2002,'商品查询',2001,1,'','','','',1,0,'F','0','0','system:product:query','#','admin',now(),'','', '商品列表查询权限'),
(2003,'商品新增',2001,2,'','','','',1,0,'F','0','0','system:product:add','#','admin',now(),'','', '商品新增权限'),
(2004,'商品修改',2001,3,'','','','',1,0,'F','0','0','system:product:edit','#','admin',now(),'','', '商品编辑权限'),
(2005,'商品删除',2001,4,'','','','',1,0,'F','0','0','system:product:remove','#','admin',now(),'','', '商品删除权限'),
(2006,'库存调整',2001,5,'','','','',1,0,'F','0','0','system:product:stock','#','admin',now(),'','', '商品库存调整权限'),
(2007,'上下架操作',2001,6,'','','','',1,0,'F','0','0','system:product:status','#','admin',now(),'','', '商品上下架权限'),
(2008,'商品审核',2001,7,'','','','',1,0,'F','0','0','system:product:audit','#','admin',now(),'','', '商品审核权限');

-- 若需直接赋予管理员角色，可按现有角色菜单关系表补充，例如：
-- insert into sys_role_menu(role_id, menu_id) values (1,2001),(1,2002),(1,2003),(1,2004),(1,2005),(1,2006),(1,2007),(1,2008);

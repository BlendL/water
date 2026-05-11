package com.youlu.system.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.youlu.system.domain.UserRoleRel;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 用户角色关系Mapper（业务员分销角色）
 *
 * @author water
 */
public interface UserRoleRelMapper extends BaseMapper<UserRoleRel> {

    /**
     * 查询指定角色的所有用户ID
     *
     * @param roleCode 角色代码
     * @return 用户ID列表
     */
    @Select("SELECT user_id FROM user_role_rel WHERE role_code = #{roleCode} AND del_flag = '0'")
    List<Long> selectUserIdsByRole(@Param("roleCode") String roleCode);

    /**
     * 查询用户的所有角色代码
     *
     * @param userId 用户ID
     * @return 角色代码列表
     */
    @Select("SELECT role_code FROM user_role_rel WHERE user_id = #{userId} AND del_flag = '0'")
    List<String> selectRoleCodesByUserId(@Param("userId") Long userId);
}

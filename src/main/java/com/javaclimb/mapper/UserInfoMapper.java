package com.javaclimb.mapper;

import com.javaclimb.entity.UserInfo;
import org.apache.ibatis.annotations.Param;
import org.springframework.stereotype.Repository;
import tk.mybatis.mapper.common.Mapper;

import java.util.List;
@Repository
public interface UserInfoMapper extends Mapper<UserInfo> {
    //根据用户名模糊查询
    List<UserInfo> findByName(@Param("name") String name);
    //根据用户名精确查询
    List<UserInfo> findByNameToLogin(@Param("name") String name);

    /**
     * 唯一性判断
     */
    int checkRepeat(@Param("column")String column,@Param("value")String value);
    //根据微信openid精确查询
    UserInfo findByOpenid(@Param("openid") String openid);
}
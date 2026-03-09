package com.javaclimb.mapper;

import com.javaclimb.entity.FocusRecord;
import com.javaclimb.entity.FocusRecordAdd;
import org.apache.ibatis.annotations.Param;
import org.springframework.stereotype.Repository;
import tk.mybatis.mapper.common.Mapper;

import java.util.List;

@Repository
public interface FocusRecordAddMapper extends Mapper<FocusRecordAdd> {

}
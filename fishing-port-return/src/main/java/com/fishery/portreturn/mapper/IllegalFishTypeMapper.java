package com.fishery.portreturn.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.fishery.portreturn.entity.IllegalFishType;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface IllegalFishTypeMapper extends BaseMapper<IllegalFishType> {

    List<IllegalFishType> selectAllActive();
}

package com.fishery.sea.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.fishery.sea.entity.SensitiveSeaArea;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface SensitiveSeaAreaMapper extends BaseMapper<SensitiveSeaArea> {

    List<SensitiveSeaArea> selectAllActive();
}

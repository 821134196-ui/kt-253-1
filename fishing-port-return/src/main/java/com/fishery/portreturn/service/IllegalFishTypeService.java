package com.fishery.portreturn.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.fishery.common.exception.BusinessException;
import com.fishery.common.util.PageQuery;
import com.fishery.common.util.PageResult;
import com.fishery.portreturn.entity.IllegalFishType;
import com.fishery.portreturn.mapper.IllegalFishTypeMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class IllegalFishTypeService {

    private final IllegalFishTypeMapper fishTypeMapper;

    public Long create(IllegalFishType fishType) {
        if (fishType.getStatus() == null) {
            fishType.setStatus(1);
        }
        fishTypeMapper.insert(fishType);
        return fishType.getId();
    }

    public void update(IllegalFishType fishType) {
        IllegalFishType exist = fishTypeMapper.selectById(fishType.getId());
        if (exist == null) {
            throw new BusinessException("非法渔品类不存在");
        }
        fishTypeMapper.updateById(fishType);
    }

    public IllegalFishType getById(Long id) {
        IllegalFishType fishType = fishTypeMapper.selectById(id);
        if (fishType == null) {
            throw new BusinessException("非法渔品类不存在");
        }
        return fishType;
    }

    public List<IllegalFishType> listAllActive() {
        return fishTypeMapper.selectAllActive();
    }

    public PageResult<IllegalFishType> page(PageQuery query, Integer status, Integer severity) {
        LambdaQueryWrapper<IllegalFishType> wrapper = new LambdaQueryWrapper<>();
        if (status != null) {
            wrapper.eq(IllegalFishType::getStatus, status);
        }
        if (severity != null) {
            wrapper.eq(IllegalFishType::getSeverity, severity);
        }
        wrapper.orderByDesc(IllegalFishType::getCreateTime);
        Page<IllegalFishType> page = fishTypeMapper.selectPage(Page.of(query.getCurrent(), query.getSize()), wrapper);
        return PageResult.of(page.getRecords(), page.getTotal(), page.getCurrent(), page.getSize());
    }
}

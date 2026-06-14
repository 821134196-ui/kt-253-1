package com.fishery.sea.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.fishery.common.exception.BusinessException;
import com.fishery.common.util.PageQuery;
import com.fishery.common.util.PageResult;
import com.fishery.sea.entity.SensitiveSeaArea;
import com.fishery.sea.mapper.SensitiveSeaAreaMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class SensitiveSeaAreaService {

    private final SensitiveSeaAreaMapper areaMapper;

    public Long createArea(SensitiveSeaArea area) {
        if (area.getStatus() == null) {
            area.setStatus(SensitiveSeaArea.STATUS_ACTIVE);
        }
        areaMapper.insert(area);
        return area.getId();
    }

    public void updateArea(SensitiveSeaArea area) {
        SensitiveSeaArea exist = areaMapper.selectById(area.getId());
        if (exist == null) {
            throw new BusinessException("敏感海域不存在");
        }
        areaMapper.updateById(area);
    }

    public SensitiveSeaArea getArea(Long id) {
        SensitiveSeaArea area = areaMapper.selectById(id);
        if (area == null) {
            throw new BusinessException("敏感海域不存在");
        }
        return area;
    }

    public List<SensitiveSeaArea> listAllActive() {
        return areaMapper.selectAllActive();
    }

    public PageResult<SensitiveSeaArea> pageAreas(PageQuery query, Integer areaType, Integer status) {
        LambdaQueryWrapper<SensitiveSeaArea> wrapper = new LambdaQueryWrapper<>();
        if (areaType != null) {
            wrapper.eq(SensitiveSeaArea::getAreaType, areaType);
        }
        if (status != null) {
            wrapper.eq(SensitiveSeaArea::getStatus, status);
        }
        wrapper.orderByDesc(SensitiveSeaArea::getCreateTime);
        Page<SensitiveSeaArea> page = areaMapper.selectPage(Page.of(query.getCurrent(), query.getSize()), wrapper);
        return PageResult.of(page.getRecords(), page.getTotal(), page.getCurrent(), page.getSize());
    }
}

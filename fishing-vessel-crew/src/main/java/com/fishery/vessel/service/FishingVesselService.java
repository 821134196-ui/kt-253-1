package com.fishery.vessel.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.fishery.common.exception.BusinessException;
import com.fishery.common.util.PageQuery;
import com.fishery.common.util.PageResult;
import com.fishery.vessel.entity.FishingVessel;
import com.fishery.vessel.mapper.FishingVesselMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.List;

@Service
@RequiredArgsConstructor
public class FishingVesselService {

    private final FishingVesselMapper vesselMapper;

    public Long createVessel(FishingVessel vessel) {
        LambdaQueryWrapper<FishingVessel> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(FishingVessel::getVesselNo, vessel.getVesselNo());
        if (vesselMapper.selectCount(wrapper) > 0) {
            throw new BusinessException("渔船编号已存在");
        }
        if (vessel.getCreditScore() == null) {
            vessel.setCreditScore(100);
        }
        if (vessel.getStatus() == null) {
            vessel.setStatus(1);
        }
        vesselMapper.insert(vessel);
        return vessel.getId();
    }

    public void updateVessel(FishingVessel vessel) {
        FishingVessel exist = vesselMapper.selectById(vessel.getId());
        if (exist == null) {
            throw new BusinessException("渔船不存在");
        }
        vesselMapper.updateById(vessel);
    }

    public FishingVessel getVessel(Long id) {
        FishingVessel vessel = vesselMapper.selectById(id);
        if (vessel == null) {
            throw new BusinessException("渔船不存在");
        }
        return vessel;
    }

    public FishingVessel getVesselByNo(String vesselNo) {
        LambdaQueryWrapper<FishingVessel> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(FishingVessel::getVesselNo, vesselNo);
        return vesselMapper.selectOne(wrapper);
    }

    public PageResult<FishingVessel> pageVessels(PageQuery query, String keyword, Integer status) {
        LambdaQueryWrapper<FishingVessel> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(keyword)) {
            wrapper.and(w -> w.like(FishingVessel::getVesselNo, keyword)
                    .or().like(FishingVessel::getVesselName, keyword)
                    .or().like(FishingVessel::getMmsi, keyword));
        }
        if (status != null) {
            wrapper.eq(FishingVessel::getStatus, status);
        }
        wrapper.orderByDesc(FishingVessel::getCreateTime);
        Page<FishingVessel> page = vesselMapper.selectPage(Page.of(query.getCurrent(), query.getSize()), wrapper);
        return PageResult.of(page.getRecords(), page.getTotal(), page.getCurrent(), page.getSize());
    }

    public List<FishingVessel> listAll() {
        return vesselMapper.selectList(null);
    }

    public void updateCreditScore(Long vesselId, int delta) {
        FishingVessel vessel = getVessel(vesselId);
        int newScore = Math.max(0, Math.min(100, vessel.getCreditScore() + delta));
        vessel.setCreditScore(newScore);
        vesselMapper.updateById(vessel);
    }

    public void updateStatus(Long vesselId, Integer status) {
        FishingVessel vessel = new FishingVessel();
        vessel.setId(vesselId);
        vessel.setStatus(status);
        vesselMapper.updateById(vessel);
    }
}

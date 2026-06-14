package com.fishery.vessel.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.fishery.common.exception.BusinessException;
import com.fishery.common.util.PageQuery;
import com.fishery.common.util.PageResult;
import com.fishery.vessel.entity.CrewMember;
import com.fishery.vessel.mapper.CrewMemberMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CrewMemberService {

    private final CrewMemberMapper crewMapper;

    public Long createCrew(CrewMember crew) {
        LambdaQueryWrapper<CrewMember> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(CrewMember::getIdCard, crew.getIdCard());
        if (crewMapper.selectCount(wrapper) > 0) {
            throw new BusinessException("该身份证号的船员已存在");
        }
        if (crew.getStatus() == null) {
            crew.setStatus(1);
        }
        crewMapper.insert(crew);
        return crew.getId();
    }

    public void updateCrew(CrewMember crew) {
        CrewMember exist = crewMapper.selectById(crew.getId());
        if (exist == null) {
            throw new BusinessException("船员不存在");
        }
        crewMapper.updateById(crew);
    }

    public CrewMember getCrew(Long id) {
        CrewMember crew = crewMapper.selectById(id);
        if (crew == null) {
            throw new BusinessException("船员不存在");
        }
        return crew;
    }

    public PageResult<CrewMember> pageCrews(PageQuery query, String keyword, String vesselNo, Integer positionLevel) {
        LambdaQueryWrapper<CrewMember> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(keyword)) {
            wrapper.and(w -> w.like(CrewMember::getName, keyword)
                    .or().like(CrewMember::getIdCard, keyword)
                    .or().like(CrewMember::getCrewNo, keyword));
        }
        if (StringUtils.hasText(vesselNo)) {
            wrapper.eq(CrewMember::getVesselNo, vesselNo);
        }
        if (positionLevel != null) {
            wrapper.eq(CrewMember::getPositionLevel, positionLevel);
        }
        wrapper.orderByDesc(CrewMember::getCreateTime);
        Page<CrewMember> page = crewMapper.selectPage(Page.of(query.getCurrent(), query.getSize()), wrapper);
        return PageResult.of(page.getRecords(), page.getTotal(), page.getCurrent(), page.getSize());
    }

    public List<CrewMember> listByVesselNo(String vesselNo) {
        LambdaQueryWrapper<CrewMember> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(CrewMember::getVesselNo, vesselNo);
        return crewMapper.selectList(wrapper);
    }

    public List<CrewMember> listByIds(List<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            return List.of();
        }
        return crewMapper.selectBatchIds(ids);
    }

    public void updateStatus(Long crewId, Integer status) {
        CrewMember crew = new CrewMember();
        crew.setId(crewId);
        crew.setStatus(status);
        crewMapper.updateById(crew);
    }
}

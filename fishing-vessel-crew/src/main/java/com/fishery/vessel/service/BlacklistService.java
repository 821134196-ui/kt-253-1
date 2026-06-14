package com.fishery.vessel.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.fishery.common.exception.BusinessException;
import com.fishery.common.util.PageQuery;
import com.fishery.common.util.PageResult;
import com.fishery.vessel.entity.Blacklist;
import com.fishery.vessel.mapper.BlacklistMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class BlacklistService {

    private final BlacklistMapper blacklistMapper;

    public Long addToBlacklist(Blacklist blacklist) {
        Blacklist active = blacklistMapper.selectActiveByTarget(blacklist.getBlackType(), blacklist.getTargetId());
        if (active != null && Blacklist.STATUS_ACTIVE == active.getStatus()) {
            throw new BusinessException("目标已在黑名单中");
        }
        if (blacklist.getStatus() == null) {
            blacklist.setStatus(Blacklist.STATUS_ACTIVE);
        }
        if (blacklist.getEffectiveTime() == null) {
            blacklist.setEffectiveTime(LocalDateTime.now());
        }
        blacklistMapper.insert(blacklist);
        return blacklist.getId();
    }

    public void removeFromBlacklist(Long id, String operatorName, String reason) {
        Blacklist blacklist = blacklistMapper.selectById(id);
        if (blacklist == null) {
            throw new BusinessException("黑名单记录不存在");
        }
        blacklist.setStatus(Blacklist.STATUS_REMOVED);
        blacklist.setOperatorName(operatorName);
        blacklist.setRemark(blacklist.getRemark() + "; 移除原因: " + reason);
        blacklistMapper.updateById(blacklist);
    }

    public boolean isBlacklisted(Integer type, Long targetId) {
        Blacklist active = blacklistMapper.selectActiveByTarget(type, targetId);
        if (active == null) {
            return false;
        }
        if (active.getExpireTime() != null && active.getExpireTime().isBefore(LocalDateTime.now())) {
            return false;
        }
        return Blacklist.STATUS_ACTIVE == active.getStatus();
    }

    public Blacklist getActiveBlacklist(Integer type, Long targetId) {
        Blacklist active = blacklistMapper.selectActiveByTarget(type, targetId);
        if (active != null && Blacklist.STATUS_ACTIVE == active.getStatus()) {
            if (active.getExpireTime() != null && active.getExpireTime().isBefore(LocalDateTime.now())) {
                return null;
            }
            return active;
        }
        return null;
    }

    public PageResult<Blacklist> pageBlacklist(PageQuery query, Integer type, Integer status, String keyword) {
        LambdaQueryWrapper<Blacklist> wrapper = new LambdaQueryWrapper<>();
        if (type != null) {
            wrapper.eq(Blacklist::getBlackType, type);
        }
        if (status != null) {
            wrapper.eq(Blacklist::getStatus, status);
        }
        if (keyword != null && !keyword.isEmpty()) {
            wrapper.and(w -> w.like(Blacklist::getTargetName, keyword)
                    .or().like(Blacklist::getTargetNo, keyword));
        }
        wrapper.orderByDesc(Blacklist::getCreateTime);
        Page<Blacklist> page = blacklistMapper.selectPage(Page.of(query.getCurrent(), query.getSize()), wrapper);
        return PageResult.of(page.getRecords(), page.getTotal(), page.getCurrent(), page.getSize());
    }
}

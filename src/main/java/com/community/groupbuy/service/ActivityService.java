package com.community.groupbuy.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.community.groupbuy.common.BizException;
import com.community.groupbuy.common.PageResult;
import com.community.groupbuy.domain.ActivityStateMachine;
import com.community.groupbuy.domain.ActivityStatus;
import com.community.groupbuy.dto.ActivityCreateRequest;
import com.community.groupbuy.mapper.GroupActivityMapper;
import com.community.groupbuy.model.GroupActivity;
import java.time.LocalDateTime;
import java.util.List;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import org.springframework.stereotype.Service;

@Service
public class ActivityService {
    private final ProductService productService;
    private final GroupActivityMapper activityMapper;

    public ActivityService(ProductService productService, GroupActivityMapper activityMapper) {
        this.productService = productService;
        this.activityMapper = activityMapper;
    }

    public GroupActivity create(ActivityCreateRequest request) {
        if (request.getProductId() == null) {
            throw new BizException("Product id is required");
        }
        if (request.getTitle() == null || request.getTitle().isBlank()) {
            throw new BizException("Activity title is required");
        }
        productService.getRequired(request.getProductId());

        LocalDateTime startAt = request.getStartAt() == null ? LocalDateTime.now() : request.getStartAt();
        LocalDateTime endAt = request.getEndAt() == null ? startAt.plusDays(7) : request.getEndAt();
        if (!endAt.isAfter(startAt)) {
            throw new BizException("Activity end time must be after start time");
        }
        if (request.getLimitPerUser() != null && request.getLimitPerUser() <= 0) {
            throw new BizException("Limit per user must be greater than 0");
        }
        if (request.getMinGroupSize() != null && request.getMinGroupSize() <= 0) {
            throw new BizException("Minimum group size must be greater than 0");
        }

        GroupActivity activity = new GroupActivity(
                null,
                request.getProductId(),
                request.getTitle(),
                request.getDescription(),
                startAt,
                endAt,
                request.getLimitPerUser(),
                request.getMinGroupSize(),
                ActivityStateMachine.statusAt(startAt, endAt, LocalDateTime.now())
        );
        activityMapper.insert(activity);
        return activity;
    }

    public PageResult<GroupActivity> list(int page, int size) {
        refreshStatuses();
        Page<GroupActivity> mpPage = new Page<>(page, size);
        activityMapper.selectPage(mpPage, Wrappers.<GroupActivity>lambdaQuery().orderByDesc(GroupActivity::getId));
        return PageResult.from(mpPage);
    }

    public PageResult<GroupActivity> listRunning(int page, int size) {
        refreshStatuses();
        Page<GroupActivity> mpPage = new Page<>(page, size);
        activityMapper.selectPage(mpPage, Wrappers.<GroupActivity>lambdaQuery()
                .eq(GroupActivity::getStatus, ActivityStatus.RUNNING)
                .orderByDesc(GroupActivity::getId));
        return PageResult.from(mpPage);
    }

    public GroupActivity getRequired(Long id) {
        GroupActivity activity = activityMapper.selectById(id);
        if (activity == null) {
            throw new BizException("Activity not found");
        }
        return activity;
    }

    public GroupActivity close(Long id) {
        GroupActivity activity = getRequired(id);
        activity.setStatus(ActivityStatus.CLOSED);
        activityMapper.updateById(activity);
        return activity;
    }

    private void refreshStatuses() {
        LocalDateTime now = LocalDateTime.now();
        List<GroupActivity> activities = activityMapper.selectList(null);
        for (GroupActivity activity : activities) {
            if (activity.getStatus() == ActivityStatus.SETTLED || activity.getStatus() == ActivityStatus.CLOSED) {
                continue;
            }
            ActivityStatus status = ActivityStateMachine.statusAt(activity.getStartAt(), activity.getEndAt(), now);
            if (activity.getStatus() != status) {
                activity.setStatus(status);
                activityMapper.updateById(activity);
            }
        }
    }
}

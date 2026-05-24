package com.community.groupbuy.model;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.community.groupbuy.domain.ActivityStatus;
import java.time.LocalDateTime;

@TableName("group_activity")
public class GroupActivity {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long productId;
    private String title;
    private String description;
    private LocalDateTime startAt;
    private LocalDateTime endAt;
    private Integer limitPerUser;
    private Integer minGroupSize;
    private ActivityStatus status;

    public GroupActivity() {
    }

    public GroupActivity(Long id, Long productId, String title, LocalDateTime startAt, LocalDateTime endAt) {
        this(id, productId, title, startAt, endAt, ActivityStatus.RUNNING);
    }

    public GroupActivity(
            Long id,
            Long productId,
            String title,
            LocalDateTime startAt,
            LocalDateTime endAt,
            ActivityStatus status
    ) {
        this(id, productId, title, null, startAt, endAt, null, null, status);
    }

    public GroupActivity(
            Long id,
            Long productId,
            String title,
            String description,
            LocalDateTime startAt,
            LocalDateTime endAt,
            Integer limitPerUser,
            Integer minGroupSize,
            ActivityStatus status
    ) {
        this.id = id;
        this.productId = productId;
        this.title = title;
        this.description = description;
        this.startAt = startAt;
        this.endAt = endAt;
        this.limitPerUser = limitPerUser;
        this.minGroupSize = minGroupSize;
        this.status = status;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getProductId() {
        return productId;
    }

    public void setProductId(Long productId) {
        this.productId = productId;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public LocalDateTime getStartAt() {
        return startAt;
    }

    public void setStartAt(LocalDateTime startAt) {
        this.startAt = startAt;
    }

    public LocalDateTime getEndAt() {
        return endAt;
    }

    public void setEndAt(LocalDateTime endAt) {
        this.endAt = endAt;
    }

    public Integer getLimitPerUser() {
        return limitPerUser;
    }

    public void setLimitPerUser(Integer limitPerUser) {
        this.limitPerUser = limitPerUser;
    }

    public Integer getMinGroupSize() {
        return minGroupSize;
    }

    public void setMinGroupSize(Integer minGroupSize) {
        this.minGroupSize = minGroupSize;
    }

    public ActivityStatus getStatus() {
        return status;
    }

    public void setStatus(ActivityStatus status) {
        this.status = status;
    }
}

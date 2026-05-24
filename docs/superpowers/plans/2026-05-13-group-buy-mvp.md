# Group Buy MVP Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Build the first runnable backend slice for a community group buying management system.

**Architecture:** Start with a Spring Boot REST API and in-memory services so the business flow can be demonstrated before adding database, WeChat login, real payment, and Quartz. The first slice covers admin product/activity setup, user order/payment, leader verification, and commission settlement.

**Tech Stack:** Java 17, Spring Boot 2.7.18, Maven, JUnit 5.

---

### Task 1: Backend Skeleton

**Files:**
- Create: `pom.xml`
- Create: `src/main/resources/application.yml`
- Create: `src/main/java/com/community/groupbuy/GroupBuyApplication.java`

- [x] Add Maven coordinates and Spring Boot web/test dependencies.
- [x] Configure server port `8080`.
- [x] Add the Spring Boot application entrypoint.

### Task 2: Shared API and Domain Types

**Files:**
- Create: `src/main/java/com/community/groupbuy/common/ApiResponse.java`
- Create: `src/main/java/com/community/groupbuy/common/BizException.java`
- Create: `src/main/java/com/community/groupbuy/common/GlobalExceptionHandler.java`
- Create: `src/main/java/com/community/groupbuy/domain/*.java`

- [x] Add a consistent response wrapper.
- [x] Add business exception handling.
- [x] Add enums for activity, order, payment, and commission status.

### Task 3: In-Memory Business Flow

**Files:**
- Create: `src/main/java/com/community/groupbuy/model/*.java`
- Create: `src/main/java/com/community/groupbuy/dto/*.java`
- Create: `src/main/java/com/community/groupbuy/service/*.java`

- [x] Add product and activity creation.
- [x] Add order creation with full payment and deposit-balance payment.
- [x] Add leader verification.
- [x] Add commission creation, settleable marking, and manual settlement.

### Task 4: REST Controllers

**Files:**
- Create: `src/main/java/com/community/groupbuy/controller/AdminController.java`
- Create: `src/main/java/com/community/groupbuy/controller/UserController.java`
- Create: `src/main/java/com/community/groupbuy/controller/LeaderController.java`

- [x] Add admin endpoints for products, activities, commission rules, and settlement.
- [x] Add user endpoints for activity listing, order creation, payment, and order listing.
- [x] Add leader endpoints for order verification and commission listing.

### Task 5: Verification

**Files:**
- Create: `src/test/java/com/community/groupbuy/service/OrderFlowTest.java`

- [x] Test full-payment order flow through settlement.
- [x] Test deposit-balance orders require two payments before commission is created.
- [ ] Run `mvn test`.
- [ ] Start the app with `mvn spring-boot:run`.

### Next Milestones

- [x] Advance the database persistence skeleton with MyBatis-Plus/MySQL dependencies, datasource configuration, mapper interfaces, and `schema.sql`.
- Replace in-memory maps with Mapper-backed service implementations.
- Add wx-java-mp login and persist WeChat `openid`.
- Add Quartz scheduled commission settlement.
- Add a formal state machine for order and group activity transitions.
- Add a web admin UI and WeChat mini program pages.

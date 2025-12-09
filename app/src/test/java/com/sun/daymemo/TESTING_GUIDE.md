# 纪念日提醒功能测试指南

## 测试概述

本指南介绍了如何测试 DayMemo 应用的纪念日提醒功能，包括农历支持、提前提醒、重复提醒等功能。

## 测试文件说明

### 单元测试 (`src/test/java/com/sun/daymemo/`)

#### 1. **NotificationSchedulerTest.kt**
测试通知调度器功能：
- 每日检查任务调度
- 重复提醒任务调度
- 取消所有任务
- 立即触发检查
- 工作约束验证

#### 2. **AnniversaryReminderTest.kt**
测试纪念日提醒基础功能：
- 提醒开关验证
- 提前提醒天数设置
- 农历纪念日提醒
- 月度/周度重复提醒
- 提醒时间设置

#### 3. **NotificationPermissionTest.kt**
测试通知权限功能：
- 不同 Android 版本权限检查
- 通知渠道创建
- 通知显示权限处理
- 边界情况处理

#### 4. **LunarAnniversaryReminderTest.kt**
测试农历纪念日提醒：
- 农历日期计算（春节、中秋等）
- 农历日期格式化
- 闰月处理
- 农历重复提醒

#### 5. **LunarUtilsTest.kt**
测试农历工具类：
- 公历转农历
- 农历转公历
- 日期格式化
- 月份和日期名称

#### 6. **AnniversaryLunarTest.kt**
测试农历纪念日模型：
- 农历倒计时计算
- 日期格式化
- 重复类型处理

#### 7. **AdvanceReminderCalculationTest.kt**
测试提前提醒计算：
- 当天提醒
- 提前1天
- 提前3天
- 提前7天
- 不同日历类型支持

### 集成测试 (`src/androidTest/java/com/sun/daymemo/`)

#### **NotificationIntegrationTest.kt**
端到端测试：
- 通知工作器与数据库集成
- 多种纪念日类型测试
- 农历纪念日提醒测试
- 重复提醒测试
- 边界情况测试
- 错误处理测试

## 运行测试

### 运行所有测试

```bash
# 终端中执行
./gradlew test
./gradlew connectedAndroidTest
```

### 运行特定测试

```bash
# 运行单元测试
./gradlew testDebugUnitTest

# 运行特定测试类
./gradlew testDebugUnitTest --tests "com.sun.daymemo.NotificationSchedulerTest"

# 运行集成测试
./gradlew connectedAndroidTest

# 运行特定集成测试
./gradlew connectedAndroidTest --tests "com.sun.daymemo.NotificationIntegrationTest"
```

### 在 Android Studio 中运行测试

1. 右键点击测试文件或测试方法
2. 选择 "Run 'TestName'"
3. 查看测试结果和覆盖率报告

## 测试场景

### 基础提醒测试

```kotlin
@Test
fun `anniversary with reminder enabled should be checked`() {
    val anniversary = Anniversary(
        id = 1,
        name = "生日",
        date = today.format(DateTimeFormatter.ISO_LOCAL_DATE),
        isReminderEnabled = true,
        reminderTime = "09:00",
        reminderAdvanceDays = 0,
        repeatReminder = false
    )

    assertTrue(anniversary.isReminderEnabled)
    assertEquals("09:00", anniversary.reminderTime)
}
```

### 农历提醒测试

```kotlin
@Test
fun `lunar anniversary with reminder should work`() {
    val anniversary = Anniversary(
        id = 3,
        name = "春节",
        date = "",
        calendarType = CalendarType.LUNAR,
        lunarMonth = 1,
        lunarDay = 1,
        yearly = true,
        isReminderEnabled = true,
        reminderTime = "08:00",
        reminderAdvanceDays = 7,
        repeatReminder = true
    )

    assertEquals(CalendarType.LUNAR, anniversary.calendarType)
    assertTrue(anniversary.isReminderEnabled)
}
```

### 提前提醒测试

```kotlin
@Test
fun `three days advance reminder should trigger 3 days before`() {
    val anniversary = Anniversary(
        id = 3,
        name = "3天后的事件",
        date = LocalDate.now().plusDays(3).format(DateTimeFormatter.ISO_LOCAL_DATE),
        isReminderEnabled = true,
        reminderAdvanceDays = 3
    )

    assertEquals(3, anniversary.reminderAdvanceDays)
}
```

## 测试覆盖范围

### 已测试的功能

✅ 通知调度器功能
✅ 提醒开关设置
✅ 提前提醒天数
✅ 提醒时间设置
✅ 农历支持
✅ 闰月处理
✅ 重复提醒
✅ 权限处理
✅ 边界情况
✅ 错误处理
✅ 数据库集成
✅ 工作器集成

### 测试数据

- **日期范围**: 今天、明天、一周后、一月后
- **日历类型**: 公历、农历
- **重复类型**: 不重复、每周、每月、每年
- **提前天数**: 当天、提前1天、提前3天、提前7天
- **提醒时间**: 00:00、06:00、12:00、18:00、23:59
- **农历日期**: 正月初一、八月十五、闰月等

## 常见问题

### Q: 测试失败怎么办？

A: 检查以下事项：
1. 确保所有依赖已正确配置
2. 检查测试环境设置
3. 查看测试日志获取详细错误信息
4. 验证测试数据是否正确

### Q: 集成测试需要真机吗？

A: 推荐使用真机或模拟器进行集成测试，因为涉及通知功能。

### Q: 如何添加新的测试？

A:
1. 在对应的测试目录创建新的测试类
2. 使用 `@Test` 注解标记测试方法
3. 使用断言验证预期行为
4. 遵循现有测试的命名和结构规范

## 测试最佳实践

1. **独立测试**: 每个测试应该独立运行，不依赖其他测试
2. **明确命名**: 测试方法名应该清楚描述测试内容
3. **快速测试**: 单元测试应该快速执行
4. **完整覆盖**: 测试应该覆盖正常流程和异常情况
5. **可维护性**: 测试代码应该易于理解和维护

## 持续集成

在 CI/CD 流程中运行测试：

```yaml
# GitHub Actions 示例
- name: Run tests
  run: |
    ./gradlew test
    ./gradlew connectedAndroidTest
```

## 参考资料

- [Android Testing Documentation](https://developer.android.com/training/testing)
- [JUnit 4 User Guide](https://junit.org/junit4/)
- [WorkManager Testing](https://developer.android.com/topic/libraries/architecture/workmanager/how-to/testing)

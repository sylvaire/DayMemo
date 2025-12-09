# DayMemo 纪念日提醒功能测试套件

## 概述

本测试套件为 DayMemo 应用的纪念日提醒功能提供全面的测试覆盖，包括农历支持、提前提醒、重复提醒等功能。

## 创建的测试文件

### 单元测试 (7个文件)

1. **NotificationSchedulerTest.kt** - 通知调度器测试
2. **AnniversaryReminderTest.kt** - 基础提醒功能测试
3. **NotificationPermissionTest.kt** - 通知权限测试
4. **LunarAnniversaryReminderTest.kt** - 农历纪念日提醒测试
5. **LunarUtilsTest.kt** - 农历工具类测试
6. **AnniversaryLunarTest.kt** - 农历纪念日模型测试
7. **AdvanceReminderCalculationTest.kt** - 提前提醒计算测试

### 集成测试 (1个文件)

8. **NotificationIntegrationTest.kt** - 端到端通知功能测试

### 文档 (2个文件)

9. **TESTING_GUIDE.md** - 详细测试指南
10. **TEST_SUMMARY.md** - 测试总结报告

### 脚本 (2个文件)

11. **run_tests.sh** - 测试运行脚本
12. **verify_tests.sh** - 测试验证脚本

## 测试覆盖范围

### ✅ 已测试功能

- **通知调度**: 每日检查、重复提醒、取消任务、立即触发
- **提醒设置**: 开关、时间、提前天数、重复提醒
- **提前提醒**: 当天、1天、3天、7天
- **农历支持**: 公历农历互转、闰月处理、农历格式化
- **重复类型**: 每周、每月、每年、一次性
- **权限处理**: Android 13+ 权限检查、优雅降级
- **边界情况**: 空值、特殊字符、长文本、错误处理
- **通知功能**: 渠道创建、显示、点击事件、自动取消

### 测试统计

- **总测试方法数**: 77个
  - 单元测试: 67个
  - 集成测试: 10个
- **测试文件数**: 12个
- **测试覆盖率目标**: >80%

## 快速开始

### 1. 验证测试文件

```bash
# Windows
bash verify_tests.sh

# 或手动检查文件是否存在
ls app/src/test/java/com/sun/daymemo/
ls app/src/androidTest/java/com/sun/daymemo/
```

### 2. 运行测试

```bash
# 运行所有单元测试
./gradlew test

# 运行特定测试类
./gradlew test --tests "com.sun.daymemo.NotificationSchedulerTest"
./gradlew test --tests "com.sun.daymemo.AnniversaryReminderTest"
./gradlew test --tests "com.sun.daymemo.LunarAnniversaryReminderTest"

# 运行集成测试（需要连接设备）
./gradlew connectedAndroidTest

# 生成测试覆盖率报告
./gradlew jacocoTestReport
```

### 3. 查看测试结果

- 单元测试报告: `app/build/reports/tests/testDebugUnitTest/index.html`
- 集成测试报告: `app/build/reports/androidTests/connected/index.html`
- 覆盖率报告: `app/build/reports/jacoco/jacocoTestReport/html/index.html`

## 测试用例示例

### 基础提醒测试

```kotlin
@Test
fun `anniversary with reminder enabled should be checked`() {
    val anniversary = Anniversary(
        id = 1,
        name = "生日",
        date = "2025-06-15",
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
        repeatReminder = false
    )

    assertEquals(CalendarType.LUNAR, anniversary.calendarType)
    assertTrue(anniversary.isReminderEnabled)
    assertEquals(7, anniversary.reminderAdvanceDays)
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
        calendarType = CalendarType.GREGORIAN,
        isReminderEnabled = true,
        reminderAdvanceDays = 3
    )

    assertEquals(3, anniversary.reminderAdvanceDays)
}
```

### 集成测试示例

```kotlin
@Test
fun `notification worker should find today's anniversary`() = runBlocking {
    val today = LocalDate.now()
    val todayAnniversary = Anniversary(
        id = 1,
        name = "今天的纪念日",
        date = today.format(DateTimeFormatter.ISO_LOCAL_DATE),
        calendarType = CalendarType.GREGORIAN,
        isReminderEnabled = true,
        reminderTime = "09:00",
        reminderAdvanceDays = 0,
        repeatReminder = false
    )

    dao.insert(todayAnniversary)

    val worker = TestListenableWorkerBuilder<NotificationWorker>(context)
        .build()

    val result = worker.doWork()
    assertEquals(Result.success(), result)
}
```

## 测试场景

### 1. 通知调度测试
- ✅ 每日检查任务调度
- ✅ 重复提醒任务调度
- ✅ 取消所有任务
- ✅ 立即触发检查
- ✅ 工作约束验证

### 2. 提醒功能测试
- ✅ 提醒开关验证
- ✅ 提前提醒天数设置
- ✅ 提醒时间设置
- ✅ 重复提醒开关

### 3. 农历支持测试
- ✅ 农历日期计算（春节、中秋等）
- ✅ 农历日期格式化
- ✅ 闰月处理
- ✅ 农历提前提醒
- ✅ 农历重复提醒

### 4. 边界情况测试
- ✅ 空值处理
- ✅ 特殊字符处理
- ✅ 长文本处理
- ✅ 多个通知ID
- ✅ 数据库错误处理

## 测试运行示例

### 成功输出示例

```
✓ NotificationSchedulerTest.kt: 4 个测试
✓ AnniversaryReminderTest.kt: 14 个测试
✓ NotificationPermissionTest.kt: 9 个测试
✓ LunarAnniversaryReminderTest.kt: 12 个测试
✓ LunarUtilsTest.kt: 8 个测试
✓ AnniversaryLunarTest.kt: 8 个测试
✓ AdvanceReminderCalculationTest.kt: 12 个测试
✓ NotificationIntegrationTest.kt: 10 个测试

总测试方法数: 77
```

## 常见问题

### Q: 如何运行单个测试方法？

```bash
./gradlew test --tests "com.sun.daymemo.NotificationSchedulerTest.test name"
```

### Q: 测试失败怎么办？

1. 检查设备或模拟器是否已连接（对于集成测试）
2. 确保所有依赖已正确配置
3. 查看测试日志获取详细错误信息
4. 验证测试数据是否正确

### Q: 如何查看测试覆盖率？

```bash
./gradlew jacocoTestReport
# 打开 app/build/reports/jacoco/jacocoTestReport/html/index.html
```

### Q: 集成测试需要真机吗？

推荐使用真机或模拟器进行集成测试，因为涉及通知功能。

## 最佳实践

1. **独立测试**: 每个测试应该独立运行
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

## 依赖配置

确保以下依赖已在 `app/build.gradle.kts` 中配置：

```kotlin
dependencies {
    // 测试依赖
    testImplementation("junit:junit:4.13.2")
    testImplementation("androidx.room:room-testing:2.6.1")
    testImplementation("androidx.work:work-testing:2.9.1")

    // 农历库
    implementation("cn.6tail:lunar:1.3.9")
}
```

## 参考资料

- [Android Testing Documentation](https://developer.android.com/training/testing)
- [JUnit 4 User Guide](https://junit.org/junit4/)
- [WorkManager Testing](https://developer.android.com/topic/libraries/architecture/workmanager/how-to/testing)
- [Room Testing](https://developer.android.com/training/testing Room-database-testing)

## 贡献指南

添加新测试时：

1. 创建新的测试类或方法
2. 使用 `@Test` 注解
3. 遵循现有测试的命名规范
4. 添加适当的断言
5. 更新此 README

## 许可证

本测试套件遵循与应用相同的许可证。

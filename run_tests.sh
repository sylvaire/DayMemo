#!/bin/bash

# DayMemo 纪念日提醒功能测试脚本
# 用于快速运行所有相关测试

echo "================================================"
echo "DayMemo 纪念日提醒功能测试"
echo "================================================"
echo ""

# 颜色定义
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
NC='\033[0m' # No Color

# 检查 Gradle 是否可用
if ! command -v ./gradlew &> /dev/null; then
    echo -e "${RED}错误: 未找到 gradlew 命令${NC}"
    echo "请确保在项目根目录运行此脚本"
    exit 1
fi

# 给 gradlew 执行权限
chmod +x ./gradlew

echo "开始运行测试..."
echo ""

# 步骤 1: 清理项目
echo -e "${YELLOW}[1/5] 清理项目...${NC}"
./gradlew clean
if [ $? -ne 0 ]; then
    echo -e "${RED}清理失败${NC}"
    exit 1
fi
echo ""

# 步骤 2: 编译项目
echo -e "${YELLOW}[2/5] 编译项目...${NC}"
./gradlew assembleDebug
if [ $? -ne 0 ]; then
    echo -e "${RED}编译失败${NC}"
    exit 1
fi
echo ""

# 步骤 3: 运行单元测试
echo -e "${YELLOW}[3/5] 运行单元测试...${NC}"
./gradlew testDebugUnitTest
if [ $? -eq 0 ]; then
    echo -e "${GREEN}单元测试通过${NC}"
else
    echo -e "${RED}单元测试失败${NC}"
fi
echo ""

# 步骤 4: 运行单元测试并生成报告
echo -e "${YELLOW}[4/5] 生成测试报告...${NC}"
./gradlew jacocoTestReport
if [ $? -eq 0 ]; then
    echo -e "${GREEN}测试报告已生成${NC}"
    echo "报告位置: app/build/reports/jacoco/jacocoTestReport/html/index.html"
else
    echo -e "${YELLOW}警告: 测试报告生成失败（可能缺少 JaCoCo 配置）${NC}"
fi
echo ""

# 步骤 5: 运行集成测试（需要连接的设备或模拟器）
echo -e "${YELLOW}[5/5] 运行集成测试...${NC}"
echo "注意: 集成测试需要连接设备或模拟器"
read -p "是否继续运行集成测试？(y/N): " -n 1 -r
echo
if [[ $REPLY =~ ^[Yy]$ ]]; then
    ./gradlew connectedAndroidTest
    if [ $? -eq 0 ]; then
        echo -e "${GREEN}集成测试通过${NC}"
    else
        echo -e "${RED}集成测试失败${NC}"
    fi
else
    echo "跳过集成测试"
fi

echo ""
echo "================================================"
echo "测试运行完成"
echo "================================================"

# 显示测试结果位置
echo ""
echo "测试结果位置:"
echo "- 单元测试报告: app/build/reports/tests/testDebugUnitTest/index.html"
echo "- 集成测试报告: app/build/reports/androidTests/connected/index.html"
echo "- 覆盖率报告: app/build/reports/jacoco/jacocoTestReport/html/index.html"
echo ""

# 运行特定测试类
echo ""
echo "运行特定测试类:"
echo "  ./gradlew test --tests 'com.sun.daymemo.NotificationSchedulerTest'"
echo "  ./gradlew test --tests 'com.sun.daymemo.AnniversaryReminderTest'"
echo "  ./gradlew test --tests 'com.sun.daymemo.LunarAnniversaryReminderTest'"
echo "  ./gradlew test --tests 'com.sun.daymemo.AdvanceReminderCalculationTest'"
echo ""

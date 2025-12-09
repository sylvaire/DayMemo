#!/bin/bash

# DayMemo 测试验证脚本
# 验证所有测试文件是否已正确创建

echo "================================================"
echo "DayMemo 纪念日提醒功能测试验证"
echo "================================================"
echo ""

# 颜色定义
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
NC='\033[0m' # No Color

# 测试文件列表
UNIT_TESTS=(
    "app/src/test/java/com/sun/daymemo/NotificationSchedulerTest.kt"
    "app/src/test/java/com/sun/daymemo/AnniversaryReminderTest.kt"
    "app/src/test/java/com/sun/daymemo/NotificationPermissionTest.kt"
    "app/src/test/java/com/sun/daymemo/LunarAnniversaryReminderTest.kt"
    "app/src/test/java/com/sun/daymemo/LunarUtilsTest.kt"
    "app/src/test/java/com/sun/daymemo/AnniversaryLunarTest.kt"
    "app/src/test/java/com/sun/daymemo/AdvanceReminderCalculationTest.kt"
)

INTEGRATION_TESTS=(
    "app/src/androidTest/java/com/sun/daymemo/NotificationIntegrationTest.kt"
)

DOCS=(
    "app/src/test/java/com/sun/daymemo/TESTING_GUIDE.md"
    "app/src/test/java/com/sun/daymemo/TEST_SUMMARY.md"
)

# 检查文件是否存在
check_files() {
    local files=("$@")
    local all_exist=true

    for file in "${files[@]}"; do
        if [ -f "$file" ]; then
            echo -e "${GREEN}✓${NC} $file"
        else
            echo -e "${RED}✗${NC} $file (缺失)"
            all_exist=false
        fi
    done

    if [ "$all_exist" = true ]; then
        return 0
    else
        return 1
    fi
}

# 统计测试方法
count_test_methods() {
    local file=$1
    if [ ! -f "$file" ]; then
        echo "0"
        return
    fi
    local count=$(grep -c "@Test" "$file" 2>/dev/null || echo "0")
    echo "$count"
}

echo "检查单元测试文件..."
echo "--------------------------------------"
check_files "${UNIT_TESTS[@]}"
unit_status=$?
echo ""

echo "检查集成测试文件..."
echo "--------------------------------------"
check_files "${INTEGRATION_TESTS[@]}"
integration_status=$?
echo ""

echo "检查测试文档..."
echo "--------------------------------------"
check_files "${DOCS[@]}"
docs_status=$?
echo ""

# 统计测试方法总数
echo "测试统计..."
echo "--------------------------------------"
total_tests=0

for file in "${UNIT_TESTS[@]}"; do
    if [ -f "$file" ]; then
        count=$(count_test_methods "$file")
        echo "  $(basename $file): $count 个测试"
        total_tests=$((total_tests + count))
    fi
done

for file in "${INTEGRATION_TESTS[@]}"; do
    if [ -f "$file" ]; then
        count=$(count_test_methods "$file")
        echo "  $(basename $file): $count 个测试"
        total_tests=$((total_tests + count))
    fi
done

echo ""
echo "总测试方法数: $total_tests"
echo ""

# 验证依赖
echo "检查测试依赖..."
echo "--------------------------------------"

# 检查 build.gradle 中的测试依赖
if grep -q "androidx.work:work-runtime-ktx" app/build.gradle.kts; then
    echo -e "${GREEN}✓${NC} WorkManager 依赖已添加"
else
    echo -e "${RED}✗${NC} WorkManager 依赖缺失"
fi

if grep -q "androidx.room:room-runtime" app/build.gradle.kts; then
    echo -e "${GREEN}✓${NC} Room 依赖已添加"
else
    echo -e "${RED}✗${NC} Room 依赖缺失"
fi

if grep -q "cn.6tail:lunar" app/build.gradle.kts; then
    echo -e "${GREEN}✓${NC} 农历库依赖已添加"
else
    echo -e "${RED}✗${NC} 农历库依赖缺失"
fi

if grep -q "room-testing" app/build.gradle.kts; then
    echo -e "${GREEN}✓${NC} Room 测试依赖已添加"
else
    echo -e "${RED}✗${NC} Room 测试依赖缺失"
fi

if grep -q "work-testing" app/build.gradle.kts; then
    echo -e "${GREEN}✓${NC} WorkManager 测试依赖已添加"
else
    echo -e "${RED}✗${NC} WorkManager 测试依赖缺失"
fi

echo ""

# 检查权限
echo "检查权限配置..."
echo "--------------------------------------"

if grep -q "POST_NOTIFICATIONS" app/src/main/AndroidManifest.xml; then
    echo -e "${GREEN}✓${NC} 通知权限已声明"
else
    echo -e "${RED}✗${NC} 通知权限缺失"
fi

echo ""

# 最终结果
echo "================================================"
echo "验证结果"
echo "================================================"

if [ $unit_status -eq 0 ] && [ $integration_status -eq 0 ] && [ $docs_status -eq 0 ]; then
    echo -e "${GREEN}✓ 所有测试文件已正确创建${NC}"
    echo ""
    echo "下一步:"
    echo "  1. 运行 ./run_tests.sh 执行测试"
    echo "  2. 查看 TEST_SUMMARY.md 了解测试详情"
    echo "  3. 查看 TESTING_GUIDE.md 了解测试方法"
    exit 0
else
    echo -e "${RED}✗ 部分文件缺失，请检查上述错误${NC}"
    exit 1
fi

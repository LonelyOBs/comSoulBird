#!/bin/bash

# 灵雀性能压测助手 - JMeter下载脚本
# Linux/Mac shell脚本用于下载和配置JMeter

echo "========================================"
echo -e "\033[36m  灵雀性能压测助手 - JMeter安装\033[0m"
echo "========================================"
echo ""

JMETER_VERSION="5.6.3"
DOWNLOAD_URL="https://archive.apache.org/dist/jmeter/binaries/apache-jmeter-${JMETER_VERSION}.tgz"
TAR_FILE="apache-jmeter-${JMETER_VERSION}.tgz"
EXTRACT_DIR="apache-jmeter-${JMETER_VERSION}"
TARGET_DIR="jmeter"

echo -e "\033[33m正在下载 JMeter ${JMETER_VERSION}...\033[0m"
echo "下载地址: ${DOWNLOAD_URL}"
echo ""

# 下载JMeter
if command -v wget &> /dev/null; then
    wget "${DOWNLOAD_URL}" -O "${TAR_FILE}"
elif command -v curl &> /dev/null; then
    curl -L "${DOWNLOAD_URL}" -o "${TAR_FILE}"
else
    echo -e "\033[31m错误: 未找到 wget 或 curl，请先安装其中一个\033[0m"
    exit 1
fi

if [ $? -ne 0 ]; then
    echo -e "\033[31m✗ 下载失败\033[0m"
    exit 1
fi

echo -e "\033[32m✓ 下载完成!\033[0m"
echo ""

echo -e "\033[33m正在解压...\033[0m"
tar -xzf "${TAR_FILE}"

if [ $? -ne 0 ]; then
    echo -e "\033[31m✗ 解压失败\033[0m"
    exit 1
fi

echo -e "\033[32m✓ 解压完成!\033[0m"
echo ""

echo -e "\033[33m正在重命名文件夹...\033[0m"

# 删除已存在的jmeter文件夹（如果有）
if [ -d "${TARGET_DIR}" ]; then
    rm -rf "${TARGET_DIR}"
fi

# 重命名
mv "${EXTRACT_DIR}" "${TARGET_DIR}"

echo -e "\033[32m✓ 配置完成!\033[0m"
echo ""

# 清理下载的压缩包
echo -e "\033[33m正在清理临时文件...\033[0m"
rm -f "${TAR_FILE}"
echo -e "\033[32m✓ 清理完成!\033[0m"
echo ""

echo "========================================"
echo -e "\033[32m  JMeter安装成功!\033[0m"
echo "========================================"
echo ""
echo "JMeter已安装到: $(pwd)/${TARGET_DIR}"
echo ""
echo -e "\033[36m现在可以运行: docker-compose up -d\033[0m"
echo ""

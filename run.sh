#!/bin/bash
# Career Coach 预约系统启动脚本

# 设置 JAVA_HOME
export JAVA_HOME=/Users/yyh/Downloads/jdk-17.0.17.jdk/Contents/Home
export PATH=$JAVA_HOME/bin:$PATH

# 启动应用
echo "启动 Career Coach 预约系统..."
echo "Java 版本: $($JAVA_HOME/bin/java -version 2>&1 | head -1)"
echo ""

./gradlew bootRun

#!/bin/bash

# GitBook Derby 后端服务停止脚本
# 用于查询并终止占用8085端口的进程，同时清空日志文件

LOG_DIR="/Users/hengzai/javaAIProject/debugProject/gitbook-derby/logs"

echo "正在清空日志文件..."
if [ -d "$LOG_DIR" ]; then
    echo "正在删除 $LOG_DIR 目录下的所有日志文件..."
    rm -f "$LOG_DIR"/*
    echo "日志文件已成功清空"
else
    echo "日志目录 $LOG_DIR 不存在，跳过清空日志操作"
fi

echo "正在查询占用8085端口的进程..."
PID=$(lsof -t -i :8085)

if [ -z "$PID" ]; then
    echo "没有找到占用8085端口的进程"
    exit 0
fi

echo "找到占用8085端口的进程: PID=$PID"
echo "正在终止该进程..."

kill -9 $PID

if [ $? -eq 0 ]; then
    echo "进程已成功终止"
else
    echo "终止进程失败"
    exit 1
fi

#!/usr/bin/env bash
# ====================================================
# 一键清空数据库脚本（通用，基于 docker compose）
# ====================================================
set -euo pipefail

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
COMPOSE_FILE="$SCRIPT_DIR/docker-compose.yml"

# 读取 docker/.env（如存在）
if [ -f "$SCRIPT_DIR/.env" ]; then
  set -a
  # shellcheck disable=SC1090
  source "$SCRIPT_DIR/.env"
  set +a
fi

POSTGRES_DB=${POSTGRES_DB:-smart_campus}
POSTGRES_USER=${POSTGRES_USER:-smart_campus}

echo "🚨 ================================"
echo "🚨  数据库清空脚本 (service: postgres)"
echo "🚨 ================================"
echo ""
echo "⚠️  警告: 即将删除所有数据库表和数据！"
echo "⚠️  数据库: ${POSTGRES_DB}"
echo ""
read -r -p "❓ 确定要继续吗？(输入 yes 确认): " confirm

if [ "${confirm}" != "yes" ]; then
  echo "❌ 操作已取消"
  exit 0
fi

echo ""
echo "🔍 第1步: 检查 postgres 服务..."
if ! docker compose -f "$COMPOSE_FILE" ps -q postgres >/dev/null; then
  echo "❌ postgres 服务未发现或未运行！"
  echo "💡 请先启动: cd docker && docker compose up -d postgres"
  exit 1
fi
if ! docker compose -f "$COMPOSE_FILE" ps postgres | grep -q "running"; then
  echo "❌ postgres 容器未运行！"
  echo "💡 启动: docker compose -f $COMPOSE_FILE up -d postgres"
  exit 1
fi
echo "✅ postgres 运行正常"

echo ""
echo "🗑️  第2步: 清空所有数据库表..."
docker compose -f "$COMPOSE_FILE" exec -T postgres psql -U "$POSTGRES_USER" -d "$POSTGRES_DB" <<'SQL'
-- 删除Flyway历史表
DROP TABLE IF EXISTS flyway_schema_history CASCADE;

-- 删除所有用户表
DO $$
DECLARE
    r RECORD;
BEGIN
    FOR r IN (SELECT tablename FROM pg_tables WHERE schemaname = 'public') LOOP
        EXECUTE 'DROP TABLE IF EXISTS ' || quote_ident(r.tablename) || ' CASCADE';
        RAISE NOTICE '已删除表: %', r.tablename;
    END LOOP;
END $$;

-- 统计剩余表数量
SELECT COUNT(*) as remaining_tables FROM information_schema.tables WHERE table_schema = 'public';
SQL

echo ""
echo "✅ 数据库已清空！"
echo ""
echo "📋 验证结果:"
table_count=$(docker compose -f "$COMPOSE_FILE" exec -T postgres psql -U "$POSTGRES_USER" -d "$POSTGRES_DB" -t -c "SELECT COUNT(*) FROM information_schema.tables WHERE table_schema = 'public' AND table_type = 'BASE TABLE';" | tr -d '[:space:]')
echo "   剩余表数量: ${table_count:-unknown} (应为 0)"

echo ""
echo "🚀 第3步: 重启应用以触发Flyway迁移..."
echo "   示例: cd backend && mvnd spring-boot:run -pl smart-campus-app"
echo ""
echo "🎉 完成！数据库已清空，等待应用重新创建表..."

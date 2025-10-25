#!/usr/bin/env python3
# -*- coding: utf-8 -*-
"""
智慧校园管理系统 - 实体类转PostgreSQL建表脚本生成器
作者: BaSui 😎
日期: 2025-10-24
功能:
  1. 自动扫描所有Java实体类
  2. 解析字段类型、注释、注解(@TableName/@TableField)
  3. 继承BaseEntity的4个基础字段(id/createTime/updateTime/deleted)
  4. 生成PostgreSQL建表SQL(带完整COMMENT)
  5. 按模块分组生成V02-V10迁移脚本

运行: python3 scripts/generate_sql_from_entities.py
"""

import os
import re
from pathlib import Path
from collections import defaultdict
from datetime import datetime

# ========== 配置区 ==========
BACKEND_PATH = Path(__file__).parent.parent / "backend"
OUTPUT_PATH = BACKEND_PATH / "smart-campus-app/src/main/resources/db/migration-postgresql"
BASE_ENTITY_FIELDS = [
    ("id", "BIGINT", "主键ID（雪花算法）", True),
    ("create_time", "TIMESTAMP", "创建时间", False),
    ("update_time", "TIMESTAMP", "更新时间", False),
    ("deleted", "SMALLINT", "逻辑删除标记(0-未删除/1-已删除)", False)
]

# Java类型到PostgreSQL类型映射
TYPE_MAPPING = {
    "String": "VARCHAR(255)",
    "Integer": "INT",
    "int": "INT",
    "Long": "BIGINT",
    "long": "BIGINT",
    "Boolean": "BOOLEAN",
    "boolean": "BOOLEAN",
    "BigDecimal": "NUMERIC(19,2)",
    "LocalDateTime": "TIMESTAMP",
    "LocalDate": "DATE",
    "LocalTime": "TIME",
    "Double": "DOUBLE PRECISION",
    "double": "DOUBLE PRECISION",
    "Float": "REAL",
    "float": "REAL",
    "byte[]": "BYTEA",
    "Byte[]": "BYTEA"
}

# 模块到SQL文件映射
MODULE_TO_SQL = {
    "system": "V02__system.sql",
    "auth": "V02__system.sql",  # auth合并到system
    "edu": "V03__edu.sql",
    "dorm": "V04__dorm.sql",
    "notice": "V05__notice_card.sql",
    "card": "V05__notice_card.sql",  # card合并到notice
    "finance": "V06__finance_hr.sql",
    "hr": "V06__finance_hr.sql",  # hr合并到finance
    "library": "V07__library_asset.sql",
    "asset": "V07__library_asset.sql",  # asset合并到library
    "ai": "V08__ai.sql",
    "logistics": "V09__logistics_club.sql",
    "club": "V09__logistics_club.sql",  # club合并到logistics
    "workflow": "V10__others.sql",
    "attendance": "V10__others.sql",
    "enrollment": "V10__others.sql",
    "feedback": "V10__others.sql",
    "data": "V10__others.sql",
    "sfa": "V10__others.sql",
    "public": "V10__others.sql"
}


def camel_to_snake(name):
    """驼峰转下划线"""
    s1 = re.sub('(.)([A-Z][a-z]+)', r'\1_\2', name)
    return re.sub('([a-z0-9])([A-Z])', r'\1_\2', s1).lower()


def parse_java_field(line, prev_comment=""):
    """解析Java字段定义

    示例输入:
        private String username;  // 用户名
        private Long userId;  /** 用户ID */
    """
    # 移除注解行
    if line.strip().startswith("@"):
        return None

    # 匹配字段定义: private Type fieldName;
    match = re.match(r'\s*private\s+(\S+)\s+(\w+)\s*;', line)
    if not match:
        return None

    java_type = match.group(1).replace("List<", "").replace(">", "").strip()
    field_name = match.group(2)

    # 跳过集合类型、常量
    if field_name.startswith("serialVersionUID") or java_type.startswith("List"):
        return None

    # 提取注释（优先使用行内注释，其次使用前一行注释）
    comment = prev_comment
    if "//" in line:
        comment = line.split("//", 1)[1].strip()
    elif "/**" in line or "*" in line:
        comment_match = re.search(r'/\*\*?\s*(.+?)\s*\*/', line)
        if comment_match:
            comment = comment_match.group(1).strip()

    return field_name, java_type, comment


def parse_entity_file(file_path):
    """解析实体类文件"""
    with open(file_path, 'r', encoding='utf-8') as f:
        content = f.read()

    # 提取类名
    class_match = re.search(r'public\s+class\s+(\w+)', content)
    if not class_match:
        return None

    class_name = class_match.group(1)

    # 提取表名(@TableName)
    table_name_match = re.search(r'@TableName\s*\(\s*["\']([^"\']+)', content)
    if table_name_match:
        table_name = table_name_match.group(1)
    else:
        # 如果没有@TableName注解，按驼峰转下划线
        table_name = camel_to_snake(class_name)

    # 提取类注释
    class_comment = ""
    class_comment_match = re.search(r'/\*\*\s*\n\s*\*\s*(.+?)\s*\n', content)
    if class_comment_match:
        class_comment = class_comment_match.group(1).strip()

    # 提取字段（支持多行注释）
    fields = []
    in_field_block = False
    prev_comment = ""

    lines = content.split('\n')
    for i, line in enumerate(lines):
        # 提取多行注释
        if "/**" in line and "*/" not in line:
            comment_lines = [line.split("/**", 1)[1].strip().lstrip("* ")]
            for j in range(i+1, len(lines)):
                if "*/" in lines[j]:
                    comment_lines.append(lines[j].split("*/")[0].strip().lstrip("* "))
                    break
                elif lines[j].strip().startswith("*"):
                    comment_lines.append(lines[j].strip().lstrip("* "))
            prev_comment = " ".join(comment_lines).strip()
            continue

        # 检测是否在字段定义区域
        if re.match(r'\s*private\s+', line):
            in_field_block = True
        elif in_field_block and (line.strip().startswith("public") or line.strip().startswith("protected")):
            break

        if in_field_block:
            field_data = parse_java_field(line, prev_comment)
            if field_data:
                fields.append(field_data)
                prev_comment = ""  # 清空注释

    return {
        "class_name": class_name,
        "table_name": table_name,
        "class_comment": class_comment or class_name,
        "fields": fields
    }


def generate_create_table_sql(entity_data):
    """生成CREATE TABLE语句"""
    table_name = entity_data["table_name"]
    class_comment = entity_data["class_comment"]
    fields = entity_data["fields"]

    sql_lines = [
        f"-- {class_comment} ({entity_data['class_name']})",
        f"CREATE TABLE IF NOT EXISTS {table_name} ("
    ]

    # 添加基础字段
    for field_name, pg_type, comment, is_primary in BASE_ENTITY_FIELDS:
        if is_primary:
            sql_lines.append(f"    {field_name} {pg_type} PRIMARY KEY,")
        else:
            default = ""
            if field_name == "deleted":
                default = " DEFAULT 0"
            sql_lines.append(f"    {field_name} {pg_type}{default},")

    # 定义需要跳过的字段（BaseEntity字段）
    skip_fields = {"id", "createTime", "updateTime", "deleted"}

    # 添加实体字段
    for field_name, java_type, comment in fields:
        # 跳过基础字段
        if field_name in skip_fields:
            continue

        # 转换字段名和类型
        column_name = camel_to_snake(field_name)
        pg_type = TYPE_MAPPING.get(java_type, "TEXT")

        # 处理NOT NULL约束
        not_null = ""
        if java_type in ["int", "long", "boolean", "double", "float"]:
            not_null = " NOT NULL"

        sql_lines.append(f"    {column_name} {pg_type}{not_null},")

    # 移除最后一个逗号
    sql_lines[-1] = sql_lines[-1].rstrip(',')
    sql_lines.append(");")
    sql_lines.append("")

    # 添加表注释
    sql_lines.append(f"COMMENT ON TABLE {table_name} IS '{class_comment}';")

    # 添加字段注释（基础字段）
    for field_name, _, comment, _ in BASE_ENTITY_FIELDS:
        sql_lines.append(f"COMMENT ON COLUMN {table_name}.{field_name} IS '{comment}';")

    # 添加字段注释（实体字段）
    skip_fields = {"id", "createTime", "updateTime", "deleted"}
    for field_name, java_type, comment in fields:
        if field_name in skip_fields:
            continue
        column_name = camel_to_snake(field_name)
        comment_text = comment or field_name
        sql_lines.append(f"COMMENT ON COLUMN {table_name}.{column_name} IS '{comment_text}';")

    sql_lines.append("")
    return "\n".join(sql_lines)


def generate_indexes_sql(entity_data):
    """生成常用索引（可选）"""
    table_name = entity_data["table_name"]
    indexes = []

    # 为常见字段自动创建索引
    common_index_fields = ["user_id", "student_id", "teacher_id", "status", "type"]
    for field_name, _, _ in entity_data["fields"]:
        column_name = camel_to_snake(field_name)
        if any(keyword in column_name for keyword in common_index_fields):
            index_name = f"idx_{table_name}_{column_name}"
            indexes.append(f"CREATE INDEX IF NOT EXISTS {index_name} ON {table_name}({column_name});")

    return "\n".join(indexes) if indexes else ""


def scan_entities():
    """扫描所有实体类"""
    entities_by_module = defaultdict(list)

    # 扫描所有模块的entity目录
    for module_dir in BACKEND_PATH.glob("smart-campus-*"):
        if not module_dir.is_dir():
            continue

        module_name = module_dir.name.replace("smart-campus-", "")

        # 查找entity目录（支持多种路径格式）
        entity_patterns = [
            module_dir / "src/main/java/com/smartcampus" / module_name / "entity",
            module_dir / "src/main/java/com/smartcampus/common/model/entity"
        ]

        for entity_dir in entity_patterns:
            if not entity_dir.exists():
                continue

            for java_file in entity_dir.glob("*.java"):
                # 跳过基础类和monitor包
                if "BaseEntity" in java_file.name or "base" in str(java_file) or "monitor" in str(java_file):
                    continue

                entity_data = parse_entity_file(java_file)
                if entity_data:
                    entities_by_module[module_name].append(entity_data)

    return entities_by_module


def generate_sql_files(entities_by_module):
    """生成SQL文件"""
    sql_files = defaultdict(list)

    # 按模块分组实体
    for module_name, entities in entities_by_module.items():
        target_file = MODULE_TO_SQL.get(module_name, "V10__others.sql")
        sql_files[target_file].extend(entities)

    # 生成SQL文件
    OUTPUT_PATH.mkdir(parents=True, exist_ok=True)

    for sql_file_name, entities in sorted(sql_files.items()):
        output_file = OUTPUT_PATH / sql_file_name

        # 文件头
        lines = [
            "-- ==========================================",
            f"-- {sql_file_name.replace('.sql', '').replace('_', ' ').title()}",
            "-- 作者: BaSui (自动生成)",
            f"-- 日期: {datetime.now().strftime('%Y-%m-%d')}",
            f"-- 说明: 共{len(entities)}张表",
            "-- ==========================================",
            ""
        ]

        # 生成建表语句
        for entity in sorted(entities, key=lambda e: e["table_name"]):
            lines.append(generate_create_table_sql(entity))

            # 生成索引（可选）
            indexes_sql = generate_indexes_sql(entity)
            if indexes_sql:
                lines.append(indexes_sql)
                lines.append("")

        # 写入文件
        with open(output_file, 'w', encoding='utf-8') as f:
            f.write("\n".join(lines))

        print(f"✅ 生成成功: {output_file} ({len(entities)}张表)")


def main():
    """主函数"""
    print("=" * 60)
    print("🚀 智慧校园管理系统 - SQL生成器")
    print("=" * 60)
    print()

    print("📂 扫描实体类...")
    entities_by_module = scan_entities()
    total_entities = sum(len(v) for v in entities_by_module.values())
    print(f"   找到 {len(entities_by_module)} 个模块，{total_entities} 个实体类")
    print()

    print("📝 生成SQL文件...")
    generate_sql_files(entities_by_module)
    print()

    print("=" * 60)
    print("🎉 完成！所有SQL文件已生成到:")
    print(f"   {OUTPUT_PATH}")
    print("=" * 60)


if __name__ == "__main__":
    main()

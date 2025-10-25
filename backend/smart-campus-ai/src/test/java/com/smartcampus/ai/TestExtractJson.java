package com.smartcampus.ai;

import java.util.regex.Pattern;
import java.util.regex.Matcher;

public class TestExtractJson {
    public static void main(String[] args) {
        String rules = "{\"min\":10,\"max\":100,\"pattern\":\"^[0-9]+$\",\"enum\":[\"20\",\"50\",\"80\"]}";

        // 测试提取enum
        String enumStr = extractJsonValue(rules, "enum");
        System.out.println("提取的enum值: " + enumStr);

        // 测试分割enum值
        if (enumStr != null) {
            String[] enumValues = enumStr.replace("[", "")
                    .replace("]", "")
                    .replace("\"", "")
                    .split(",");
            System.out.println("分割后的enum值:");
            for (String v : enumValues) {
                System.out.println("  '" + v.trim() + "'");
            }

            // 测试匹配
            String testValue = "50";
            boolean found = false;
            for (String enumValue : enumValues) {
                System.out.println("比较: '" + enumValue.trim() + "' == '" + testValue + "' ? " + enumValue.trim().equals(testValue));
                if (enumValue.trim().equals(testValue)) {
                    found = true;
                    break;
                }
            }
            System.out.println("找到匹配: " + found);
        }
    }

    private static String extractJsonValue(String json, String key) {
        try {
            String pattern = "\"" + key + "\"\\s*:\\s*([^,}]+)";
            Pattern p = Pattern.compile(pattern);
            Matcher m = p.matcher(json);
            if (m.find()) {
                String value = m.group(1).trim();
                if (value.startsWith("\"") && value.endsWith("\"")) {
                    value = value.substring(1, value.length() - 1);
                }
                return value;
            }
        } catch (Exception e) {
            System.err.println("JSON解析失败: " + e.getMessage());
        }
        return null;
    }
}
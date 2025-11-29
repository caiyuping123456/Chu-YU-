package com.atguigu.daijia.common.util;

import jakarta.servlet.http.HttpServletRequest;

import java.io.BufferedReader;
import java.io.IOException;

public class RequestUtils {
    public static String readData(HttpServletRequest request) {
        //封装Stringbuilder
        StringBuilder data = new StringBuilder();
        BufferedReader reader = null;

        try {
            // 获取请求体的字符流（使用UTF-8编码）
            reader = request.getReader();
            String line;

            // 逐行读取请求体内容
            while ((line = reader.readLine()) != null) {
                data.append(line);
            }
        } catch (IOException e) {
            // 处理读取异常（如请求体为空时可能抛出异常）
            System.err.println("读取请求数据失败: " + e.getMessage());
        } finally {
            // 关闭流
            if (reader != null) {
                try {
                    reader.close();
                } catch (IOException e) {
                    System.err.println("关闭流失败: " + e.getMessage());
                }
            }
        }

        return data.toString();
    }
}

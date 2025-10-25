package com.smartcampus.common.persistence.service;

import com.google.common.hash.BloomFilter;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.context.ApplicationContext;
import org.springframework.stereotype.Component;

import java.lang.reflect.Method;
import java.util.List;

/**
 * 布隆过滤器初始化器
 * 
 * 应用启动时从数据库加载所有ID到布隆过滤器
 * 
 * 注意：使用 ApplicationContext 延迟获取 Mapper，避免循环依赖
 * 
 * @author BaSui
 * @date 2025-10-25
 */
@Slf4j
@Component
@RequiredArgsConstructor
@ConditionalOnBean(name = "userIdBloomFilter")
public class BloomFilterInitializer implements ApplicationRunner {

    private final ApplicationContext applicationContext;
    
    @Autowired(required = false)
    private BloomFilter<Long> userIdBloomFilter;
    
    @Autowired(required = false)
    private BloomFilter<Long> courseIdBloomFilter;

    @Override
    public void run(ApplicationArguments args) {
        log.info("开始初始化布隆过滤器...");
        long startTime = System.currentTimeMillis();

        try {
            // 初始化用户ID过滤器
            initUserIdFilter();
            
            // 初始化课程ID过滤器
            initCourseIdFilter();

            long endTime = System.currentTimeMillis();
            log.info("布隆过滤器初始化完成，耗时: {}ms", endTime - startTime);
        } catch (Exception e) {
            log.error("布隆过滤器初始化失败", e);
            // 不抛出异常，允许应用继续启动
        }
    }

    /**
     * 初始化用户ID过滤器
     */
    private void initUserIdFilter() {
        try {
            // 使用反射获取 UserMapper，避免直接依赖（会导致循环依赖）
            Object userMapper = getMapperBean("com.smartcampus.system.mapper.UserMapper");
            if (userMapper == null) {
                log.warn("UserMapper 未找到，跳过用户ID过滤器初始化");
                return;
            }

            int userCount = loadUserIdsToFilter(userMapper);
            log.info("用户ID过滤器初始化完成 - 已加载 {} 个用户ID", userCount);
        } catch (Exception e) {
            log.error("用户ID过滤器初始化失败", e);
        }
    }

    /**
     * 初始化课程ID过滤器
     */
    private void initCourseIdFilter() {
        try {
            // 使用反射获取 CourseMapper
            Object courseMapper = getMapperBean("com.smartcampus.edu.mapper.CourseMapper");
            if (courseMapper == null) {
                log.warn("CourseMapper 未找到，跳过课程ID过滤器初始化");
                return;
            }

            int courseCount = loadCourseIdsToFilter(courseMapper);
            log.info("课程ID过滤器初始化完成 - 已加载 {} 个课程ID", courseCount);
        } catch (Exception e) {
            log.error("课程ID过滤器初始化失败", e);
        }
    }
    
    /**
     * 解析 Mapper 方法，兼容 JDK 动态代理代理类
     *
     * @param mapper       Mapper 代理对象
     * @param methodName   方法名称
     * @param parameterTypes 参数类型
     * @return 目标方法
     * @throws NoSuchMethodException 未找到目标方法
     */
    private Method resolveMapperMethod(Object mapper, String methodName, Class<?>... parameterTypes)
        throws NoSuchMethodException {
        Method method = findMethodRecursively(mapper.getClass(), methodName, parameterTypes);
        if (method != null) {
            return method;
        }
        throw new NoSuchMethodException(methodName);
    }

    private Method findMethodRecursively(Class<?> type, String methodName, Class<?>... parameterTypes) {
        if (type == null || Object.class.equals(type)) {
            return null;
        }
        try {
            return type.getMethod(methodName, parameterTypes);
        } catch (NoSuchMethodException ignored) {
            for (Class<?> iface : type.getInterfaces()) {
                Method method = findMethodRecursively(iface, methodName, parameterTypes);
                if (method != null) {
                    return method;
                }
            }
            return findMethodRecursively(type.getSuperclass(), methodName, parameterTypes);
        }
    }

    /**
     * 获取 Mapper Bean（通过类名反射）
     */
    private Object getMapperBean(String mapperClassName) {
        try {
            Class<?> mapperClass = Class.forName(mapperClassName);
            return applicationContext.getBean(mapperClass);
        } catch (ClassNotFoundException e) {
            log.debug("Mapper 类未找到: {}", mapperClassName);
            return null;
        } catch (Exception e) {
            log.warn("获取 Mapper Bean 失败: {}", mapperClassName, e);
            return null;
        }
    }
    
    /**
     * 加载用户ID到布隆过滤器（使用反射调用）
     */
    private int loadUserIdsToFilter(Object userMapper) throws Exception {
        // 通过反射调用 selectList 方法
        List<?> users;
        try {
            Method selectAllActive = resolveMapperMethod(userMapper, "selectAllActive");
            users = (List<?>) selectAllActive.invoke(userMapper);
        } catch (NoSuchMethodException ex) {
            Method selectListMethod = resolveMapperMethod(userMapper, "selectList",
                com.baomidou.mybatisplus.core.conditions.Wrapper.class);
            // 通过显式 Object[] 传参，避免 Method#invoke 的 varargs 警告
            users = (List<?>) selectListMethod.invoke(userMapper, new Object[]{null});
        }

        log.debug("从数据库加载 {} 个用户ID到布隆过滤器", users.size());
        
        // 添加到布隆过滤器
        if (userIdBloomFilter != null) {
            int addedCount = 0;
            for (Object user : users) {
                try {
                    Long userId = (Long) user.getClass().getMethod("getId").invoke(user);
                    userIdBloomFilter.put(userId);
                    addedCount++;
                } catch (Exception e) {
                    log.warn("添加用户ID到布隆过滤器失败: {}", user, e);
                }
            }
            log.info("已添加 {} 个用户ID到布隆过滤器", addedCount);
        } else {
            log.warn("userIdBloomFilter 未配置，跳过用户ID过滤器初始化");
        }
        
        return users.size();
    }
    
    /**
     * 加载课程ID到布隆过滤器（使用反射调用）
     */
    private int loadCourseIdsToFilter(Object courseMapper) throws Exception {
        // 通过反射调用 selectList 方法
        List<?> courses;
        try {
            Method selectAllActive = resolveMapperMethod(courseMapper, "selectAllActive");
            courses = (List<?>) selectAllActive.invoke(courseMapper);
        } catch (NoSuchMethodException ex) {
            Method selectListMethod = resolveMapperMethod(courseMapper, "selectList",
                com.baomidou.mybatisplus.core.conditions.Wrapper.class);
            // 通过显式 Object[] 传参，避免 Method#invoke 的 varargs 警告
            courses = (List<?>) selectListMethod.invoke(courseMapper, new Object[]{null});
        }

        log.debug("从数据库加载 {} 个课程ID到布隆过滤器", courses.size());
        
        // 添加到布隆过滤器
        if (courseIdBloomFilter != null) {
            int addedCount = 0;
            for (Object course : courses) {
                try {
                    Long courseId = (Long) course.getClass().getMethod("getId").invoke(course);
                    courseIdBloomFilter.put(courseId);
                    addedCount++;
                } catch (Exception e) {
                    log.warn("添加课程ID到布隆过滤器失败: {}", course, e);
                }
            }
            log.info("已添加 {} 个课程ID到布隆过滤器", addedCount);
        } else {
            log.warn("courseIdBloomFilter 未配置，跳过课程ID过滤器初始化");
        }
        
        return courses.size();
    }
}

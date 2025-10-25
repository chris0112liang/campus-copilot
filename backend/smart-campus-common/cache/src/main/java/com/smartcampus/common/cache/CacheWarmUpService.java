package com.smartcampus.common.cache;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.redisson.api.RMapCache;
import org.redisson.api.RedissonClient;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.ApplicationContext;
import org.springframework.stereotype.Component;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

/**
 * 缓存预热服务
 * 
 * 应用启动时从数据库预加载热点数据到缓存，提升首次访问速度
 * 
 * 预热数据：
 * 1. 字典数据（全量）
 * 2. 菜单树（全量）
 * 3. 系统配置（全量）
 * 
 * 注意：使用 ApplicationContext 延迟获取 Mapper，避免循环依赖
 * 
 * @author BaSui
 * @date 2025-10-25
 */
@Slf4j
@Component
@RequiredArgsConstructor
@ConditionalOnProperty(name = "cache.warm-up.enabled", havingValue = "true", matchIfMissing = true)
public class CacheWarmUpService implements ApplicationRunner {

    private final ApplicationContext applicationContext;
    
    @Autowired(required = false)
    private RedissonClient redissonClient;
    
    private static final long DICT_CACHE_TTL_HOURS = 24; // 字典缓存24小时
    private static final long MENU_CACHE_TTL_HOURS = 12; // 菜单缓存12小时
    private static final long CONFIG_CACHE_TTL_HOURS = 6; // 配置缓存6小时

    @Override
    public void run(ApplicationArguments args) {
        log.info("===========================================");
        log.info("开始缓存预热...");
        log.info("===========================================");

        long startTime = System.currentTimeMillis();

        try {
            // 1. 预热字典数据
            warmUpDictData();

            // 2. 预热菜单数据
            warmUpMenuData();

            // 3. 预热系统配置
            warmUpSystemConfig();

            long endTime = System.currentTimeMillis();
            log.info("===========================================");
            log.info("缓存预热完成！耗时: {}ms", endTime - startTime);
            log.info("===========================================");

        } catch (Exception e) {
            log.error("缓存预热失败", e);
            // 不抛出异常，允许应用继续启动
        }
    }

    /**
     * 预热字典数据
     */
    private void warmUpDictData() {
        log.info("开始预热字典数据...");

        try {
            Object dictMapper = getMapperBean("com.smartcampus.system.mapper.DictMapper");
            if (dictMapper == null) {
                log.warn("DictMapper 未找到，跳过字典数据预热");
                return;
            }

            int dictCount = loadDictData(dictMapper);
            log.info("字典数据预热完成 - 已预热 {} 个字典", dictCount);
        } catch (Exception e) {
            log.error("字典数据预热失败", e);
        }
    }

    /**
     * 预热菜单数据
     */
    private void warmUpMenuData() {
        log.info("开始预热菜单数据...");

        try {
            Object menuMapper = getMapperBean("com.smartcampus.system.mapper.MenuMapper");
            if (menuMapper == null) {
                log.warn("MenuMapper 未找到，跳过菜单数据预热");
                return;
            }

            int menuCount = loadMenuData(menuMapper);
            log.info("菜单数据预热完成 - 已预热 {} 个菜单", menuCount);
        } catch (Exception e) {
            log.error("菜单数据预热失败", e);
        }
    }

    /**
     * 预热系统配置
     */
    private void warmUpSystemConfig() {
        log.info("开始预热系统配置...");

        try {
            Object configMapper = getMapperBean("com.smartcampus.system.mapper.SystemConfigMapper");
            if (configMapper == null) {
                log.warn("SystemConfigMapper 未找到，跳过系统配置预热");
                return;
            }

            int configCount = loadSystemConfig(configMapper);
            log.info("系统配置预热完成 - 已预热 {} 个配置", configCount);
        } catch (Exception e) {
            log.error("系统配置预热失败", e);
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
     * 加载字典数据
     */
    private int loadDictData(Object dictMapper) throws Exception {
        List<?> dicts;
        try {
            Method selectEnabledMethod = resolveMapperMethod(dictMapper, "selectAllEnabled");
            dicts = (List<?>) selectEnabledMethod.invoke(dictMapper);
        } catch (NoSuchMethodException ex) {
            // 兼容旧实现
            Method selectListMethod = resolveMapperMethod(dictMapper, "selectList",
                com.baomidou.mybatisplus.core.conditions.Wrapper.class);
            // 通过显式 Object[] 传参，避免 Method#invoke 的 varargs 警告
            dicts = (List<?>) selectListMethod.invoke(dictMapper, new Object[]{null});
        }

        log.debug("从数据库加载 {} 个字典数据", dicts.size());
        
        // 写入 Redis 缓存（使用 RMapCache 支持过期时间）
        if (redissonClient != null && !dicts.isEmpty()) {
            RMapCache<String, Object> dictCache = redissonClient.getMapCache("cache:dict:all");
            
            for (Object dict : dicts) {
                try {
                    // 通过反射获取字典的 code 和完整对象
                    var getCodeMethod = dict.getClass().getMethod("getCode");
                    String dictCode = (String) getCodeMethod.invoke(dict);
                    
                    // 缓存格式：cache:dict:all -> {dictCode: dictObject}
                    dictCache.put(dictCode, dict, DICT_CACHE_TTL_HOURS, TimeUnit.HOURS);
                } catch (Exception e) {
                    log.warn("缓存字典数据失败: {}", dict, e);
                }
            }
            
            log.info("已写入 {} 个字典到 Redis 缓存（TTL={}小时）", dicts.size(), DICT_CACHE_TTL_HOURS);
        } else {
            log.warn("RedissonClient 未配置或数据为空，跳过字典缓存写入");
        }
        
        return dicts.size();
    }
    
    /**
     * 加载菜单数据
     */
    private int loadMenuData(Object menuMapper) throws Exception {
        // 调用 selectAllEnabledMenus 方法
        Method selectAllMethod = resolveMapperMethod(menuMapper, "selectAllEnabledMenus");
        
        List<?> menus = (List<?>) selectAllMethod.invoke(menuMapper);
        
        log.debug("从数据库加载 {} 个菜单数据", menus.size());
        
        // 构建树形结构并写入缓存
        if (redissonClient != null && !menus.isEmpty()) {
            try {
                // 构建菜单树（根节点 parentId = null 或 0）
                List<Map<String, Object>> menuTree = buildMenuTree(menus);
                
                // 缓存完整菜单树
                RMapCache<String, Object> menuCache = redissonClient.getMapCache("cache:menu:tree");
                menuCache.put("all", menuTree, MENU_CACHE_TTL_HOURS, TimeUnit.HOURS);
                
                log.info("已写入菜单树到 Redis 缓存（{}个节点，TTL={}小时）", menus.size(), MENU_CACHE_TTL_HOURS);
            } catch (Exception e) {
                log.error("构建菜单树失败", e);
            }
        } else {
            log.warn("RedissonClient 未配置或菜单数据为空，跳过菜单缓存写入");
        }
        
        return menus.size();
    }
    
    /**
     * 加载系统配置
     */
    private int loadSystemConfig(Object configMapper) throws Exception {
        List<?> configs;
        try {
            Method selectEnabledMethod = resolveMapperMethod(configMapper, "selectAllEnabled");
            configs = (List<?>) selectEnabledMethod.invoke(configMapper);
        } catch (NoSuchMethodException ex) {
            Method selectListMethod = resolveMapperMethod(configMapper, "selectList",
                com.baomidou.mybatisplus.core.conditions.Wrapper.class);
            // 通过显式 Object[] 传参，避免 Method#invoke 的 varargs 警告
            configs = (List<?>) selectListMethod.invoke(configMapper, new Object[]{null});
        }
        
        log.debug("从数据库加载 {} 个系统配置", configs.size());
        
        // 写入缓存（支持动态更新 - 较短TTL）
        if (redissonClient != null && !configs.isEmpty()) {
            RMapCache<String, Object> configCache = redissonClient.getMapCache("cache:config:all");
            
            for (Object config : configs) {
                try {
                    // 通过反射获取配置的 key 和 value
                    var getKeyMethod = config.getClass().getMethod("getConfigKey");
                    String configKey = (String) getKeyMethod.invoke(config);
                    
                    // 缓存格式：cache:config:all -> {configKey: configObject}
                    configCache.put(configKey, config, CONFIG_CACHE_TTL_HOURS, TimeUnit.HOURS);
                } catch (Exception e) {
                    log.warn("缓存系统配置失败: {}", config, e);
                }
            }
            
            log.info("已写入 {} 个系统配置到 Redis 缓存（TTL={}小时，支持动态更新）", configs.size(), CONFIG_CACHE_TTL_HOURS);
        } else {
            log.warn("RedissonClient 未配置或配置数据为空，跳过配置缓存写入");
        }
        
        return configs.size();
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
     * 构建菜单树形结构
     * 
     * @param menus 所有菜单列表
     * @return 树形结构的菜单列表
     */
    private List<Map<String, Object>> buildMenuTree(List<?> menus) throws Exception {
        // 转换为 Map 结构方便处理
        List<Map<String, Object>> menuMaps = new ArrayList<>();
        
        for (Object menu : menus) {
            Map<String, Object> menuMap = new HashMap<>();
            var getIdMethod = menu.getClass().getMethod("getId");
            var getParentIdMethod = menu.getClass().getMethod("getParentId");
            var getNameMethod = menu.getClass().getMethod("getName");
            var getPathMethod = menu.getClass().getMethod("getPath");
            
            menuMap.put("id", getIdMethod.invoke(menu));
            menuMap.put("parentId", getParentIdMethod.invoke(menu));
            menuMap.put("name", getNameMethod.invoke(menu));
            menuMap.put("path", getPathMethod.invoke(menu));
            menuMap.put("children", new ArrayList<Map<String, Object>>());
            
            menuMaps.add(menuMap);
        }
        
        // 构建父子关系
        Map<Long, Map<String, Object>> menuMapById = menuMaps.stream()
            .collect(Collectors.toMap(
                m -> (Long) m.get("id"),
                m -> m
            ));
        
        List<Map<String, Object>> rootMenus = new ArrayList<>();
        
        for (Map<String, Object> menuMap : menuMaps) {
            Long parentId = (Long) menuMap.get("parentId");
            
            if (parentId == null || parentId == 0) {
                // 根节点
                rootMenus.add(menuMap);
            } else {
                // 子节点，添加到父节点的 children
                Map<String, Object> parentMenu = menuMapById.get(parentId);
                if (parentMenu != null) {
                    @SuppressWarnings("unchecked")
                    List<Map<String, Object>> children = (List<Map<String, Object>>) parentMenu.get("children");
                    children.add(menuMap);
                }
            }
        }
        
        return rootMenus;
    }
}

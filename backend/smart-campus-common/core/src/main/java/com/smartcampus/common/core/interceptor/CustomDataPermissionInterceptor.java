package com.smartcampus.common.core.interceptor;

import com.baomidou.mybatisplus.extension.plugins.inner.InnerInterceptor;
import com.smartcampus.common.core.context.DataScopeContextHolder;
import lombok.extern.slf4j.Slf4j;
import net.sf.jsqlparser.JSQLParserException;
import net.sf.jsqlparser.parser.CCJSqlParserUtil;
import net.sf.jsqlparser.statement.Statement;
import net.sf.jsqlparser.statement.select.PlainSelect;
import net.sf.jsqlparser.statement.select.Select;
import net.sf.jsqlparser.expression.Expression;
import net.sf.jsqlparser.expression.operators.conditional.AndExpression;
import org.apache.ibatis.executor.Executor;
import org.apache.ibatis.mapping.BoundSql;
import org.apache.ibatis.mapping.MappedStatement;
import org.apache.ibatis.session.ResultHandler;
import org.apache.ibatis.session.RowBounds;
import org.springframework.stereotype.Component;

import java.sql.SQLException;

/**
 * 自定义数据权限拦截器
 * 
 * <p>拦截MyBatis Plus查询，自动添加数据权限WHERE条件</p>
 *
 * @author BaSui
 * @date 2025-10-16
 */
@Slf4j
@Component
public class CustomDataPermissionInterceptor implements InnerInterceptor {

    @Override
    @SuppressWarnings({"rawtypes", "deprecation"})
    public void beforeQuery(Executor executor, MappedStatement ms, Object parameter,
                           RowBounds rowBounds, ResultHandler resultHandler, BoundSql boundSql) throws SQLException {
        
        // 1. 检查是否有数据权限条件
        if (!DataScopeContextHolder.hasCondition()) {
            return;
        }

        String dataScopeCondition = DataScopeContextHolder.getCondition();
        String originalSql = boundSql.getSql();
        
        log.debug("原始SQL: {}", originalSql);
        log.debug("数据权限条件: {}", dataScopeCondition);

        try {
            // 2. 解析SQL
            Statement statement = CCJSqlParserUtil.parse(originalSql);
            
            if (statement instanceof Select select) {
                
                // 3. 处理简单查询
                var selectBody = select.getSelectBody();
                if (selectBody instanceof PlainSelect plainSelect) {
                    
                    // 4. 解析数据权限条件
                    Expression dataScopeExpression = CCJSqlParserUtil.parseCondExpression(dataScopeCondition);
                    
                    // 5. 合并WHERE条件
                    Expression where = plainSelect.getWhere();
                    if (where != null) {
                        // 原有WHERE条件存在，使用AND连接
                        AndExpression andExpression = new AndExpression(where, dataScopeExpression);
                        plainSelect.setWhere(andExpression);
                    } else {
                        // 原有WHERE条件不存在，直接设置
                        plainSelect.setWhere(dataScopeExpression);
                    }
                    
                    String newSql = select.toString();
                    log.debug("增强后SQL: {}", newSql);
                    
                    // 6. 通过反射修改BoundSql中的SQL
                    try {
                        java.lang.reflect.Field sqlField = boundSql.getClass().getDeclaredField("sql");
                        sqlField.setAccessible(true);
                        sqlField.set(boundSql, newSql);
                    } catch (Exception e) {
                        log.error("修改SQL失败", e);
                    }
                }
            }
        } catch (JSQLParserException e) {
            log.warn("SQL解析失败，跳过数据权限过滤: {}", e.getMessage());
        }
    }
}

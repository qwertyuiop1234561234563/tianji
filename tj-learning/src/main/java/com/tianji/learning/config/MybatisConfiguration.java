package com.tianji.learning.config;

import com.baomidou.mybatisplus.extension.plugins.handler.TableNameHandler;
import com.baomidou.mybatisplus.extension.plugins.inner.DynamicTableNameInnerInterceptor;
import com.tianji.learning.utils.TableInfoContext;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.HashMap;
import java.util.Map;


@Configuration
public class MybatisConfiguration {

    @Bean
    public DynamicTableNameInnerInterceptor dynamicTableNameInnerInterceptor() {
        DynamicTableNameInnerInterceptor interceptor = new DynamicTableNameInnerInterceptor();
        Map<String, TableNameHandler> map = new HashMap<>(1);
        map.put("points_board", (tableName, sql) -> TableInfoContext.getInfo());
        map.put("points_record", (tableName, sql) -> TableInfoContext.getInfo());
        // 使用setter方法替代构造函数传参
        interceptor.setTableNameHandler((tableName, sql) -> {
            if ("points_board".equals(tableName)) {
                return TableInfoContext.getInfo();
            }
            return tableName;
        });
        return interceptor;
    }
}

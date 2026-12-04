package com.sbwork.config;

import com.sbwork.dc.data.aspect.DcMultipleSqlSessionFactoryContainer;
import com.sbwork.dc.data.aspect.DcMultipleSqlSessionTemplate;
import com.sbwork.dc.data.persistence.DcDataOperateMapper;
import org.apache.ibatis.session.SqlSessionFactory;
import org.mybatis.spring.SqlSessionFactoryBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.ClassPathResource;

import javax.annotation.Resource;
import javax.sql.DataSource;

/**
 *
 * 多数据源配置类
 * @author sbjw
 */
@Configuration
public class DcConfig {

    @Resource
    private DataSource dataSource;

    @Bean
    public DcMultipleSqlSessionFactoryContainer multipleSqlSessionFactoryContainer() {
        DcMultipleSqlSessionFactoryContainer factoryContainer = new DcMultipleSqlSessionFactoryContainer();
        factoryContainer.setInterfaces(DcDataOperateMapper.class.getName());
        factoryContainer.setDefaultConfigLocation(new ClassPathResource("mybatis-config.xml"));
        return factoryContainer;
    }

    @Bean
    public SqlSessionFactoryBean defaultSqlSessionFactory() {
        SqlSessionFactoryBean defaultSqlSessionFactory = new SqlSessionFactoryBean();
        defaultSqlSessionFactory.setDataSource(dataSource);
        defaultSqlSessionFactory.setConfigLocation(new ClassPathResource("mybatis-config.xml"));
        return defaultSqlSessionFactory;
    }

    @Bean
    public DcMultipleSqlSessionTemplate multipleSqlSessionTemplate() throws Exception {
        SqlSessionFactory sqlSessionFactory = defaultSqlSessionFactory().getObject();
        DcMultipleSqlSessionTemplate multipleSqlSessionTemplate = new DcMultipleSqlSessionTemplate(sqlSessionFactory);
        multipleSqlSessionTemplate.setMultipleSqlSessionFactoryContainer(multipleSqlSessionFactoryContainer());
        return multipleSqlSessionTemplate;
    }

//    @Bean
//    public Filter crossFilter() throws Exception {
//        Filter filter = new CrossFilter();
//        return filter;
//    }

//    @Bean
//    public MapperScannerConfigurer mapperScannerConfigurer() throws Exception {
//        MapperScannerConfigurer mapperScannerConfigurer = new MapperScannerConfigurer();
//        mapperScannerConfigurer.setBasePackage("com.sbwork.**.persistence");
//        mapperScannerConfigurer.setSqlSessionTemplateBeanName("multipleSqlSessionTemplate");
//        mapperScannerConfigurer.setAnnotationClass(Mapper.class);
//        return mapperScannerConfigurer;
//    }
}

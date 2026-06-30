package com.frankxie;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.mybatis.spring.annotation.MapperScan;

/**
 * 管理系统 - 主启动类
 *
 * 这是整个系统的入口点，我在这里完成了几件重要的事情：
 * 1. 通过 @SpringBootApplication 开启了 Spring Boot 的自动配置，让框架帮我处理大部分繁琐的配置工作
 * 2. 用 @EnableAsync 开启了异步方法支持，这样一些耗时操作（比如发送通知）不会阻塞主线程
 * 3. 用 @EnableScheduling 开启了定时任务功能，我需要它来做会员卡到期提醒之类的周期性工作
 * 4. 用 @MapperScan 指定了 MyBatis Mapper 接口所在的包路径，这样就不用在每个 Mapper 上单独加注解了
 *
 * 另外，我让这个类实现了 CommandLineRunner 接口，目的是在应用启动完成后立即检测一下数据库连接是否正常。
 * 如果数据库连不上，我希望在控制台第一时间就能看到错误信息，而不是等到用户操作时才发现问题。
 */
@EnableAsync
@EnableScheduling
@SpringBootApplication
@MapperScan("com.frankxie.mapper")
public class GymManagementSystemApplication implements CommandLineRunner {

    // 注入 JdbcTemplate，我只用它来做启动时的数据库连通性测试
    @Autowired
    private JdbcTemplate jdbcTemplate;

    /**
     * 程序的入口方法，一切从这里开始。
     * SpringApplication.run() 会启动内嵌的 Tomcat 服务器，加载所有配置和 Bean。
     */
    public static void main(String[] args) {
        SpringApplication.run(GymManagementSystemApplication.class, args);
    }

    /**
     * 应用启动完成后自动执行的方法。
     * 我在这里做了一个简单的 "SELECT 1" 查询，纯粹是为了验证数据库连接是否可用。
     * 如果连接失败，会在控制台打印错误信息，方便我快速定位问题。
     */
    @Override
    public void run(String... args) throws Exception {
        try {
            jdbcTemplate.execute("SELECT 1");
            System.out.println("Database connection successful!");
        } catch (Exception e) {
            System.err.println("Database connection failed: " + e.getMessage());
        }
    }
}

package com.atguigu.daijia.rules.config;

import lombok.extern.slf4j.Slf4j;
import org.kie.api.KieServices;
import org.kie.api.builder.KieBuilder;
import org.kie.api.builder.KieFileSystem;
import org.kie.api.builder.KieModule;
import org.kie.api.runtime.KieContainer;
import org.kie.internal.io.ResourceFactory;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Slf4j
@Configuration
public class DroolsConfig {
    // 制定规则文件的路径
    private static final String RULES_CUSTOMER_RULES_DRL = "rules/FeeRule.drl";

    private static final String RULES_DRIVE_REWARD_RULES_DRL = "rules/RewardRule.drl";

    private static final String RULES_DRIVE_PROFITSHARING_Rule_DRL = "rules/ProfitsharingRule.drl";

    @Bean
    public KieContainer kieContainer() {
        // 步骤1：获取 Drools 核心服务入口
        KieServices kieServices = KieServices.Factory.get();

        // 步骤2：创建 KieFileSystem（Drools 的文件系统，用于加载规则文件）
        KieFileSystem kieFileSystem = kieServices.newKieFileSystem();

        // 步骤3：将规则文件写入 KieFileSystem(可以添加多个)
        // ResourceFactory.newClassPathResource() 从类路径加载规则文件
        kieFileSystem.write(ResourceFactory.newClassPathResource(RULES_CUSTOMER_RULES_DRL));
        kieFileSystem.write(ResourceFactory.newClassPathResource(RULES_DRIVE_REWARD_RULES_DRL));
        kieFileSystem.write(ResourceFactory.newClassPathResource(RULES_DRIVE_PROFITSHARING_Rule_DRL));

        // 步骤4：创建 KieBuilder，编译规则文件
        KieBuilder kb = kieServices.newKieBuilder(kieFileSystem);
        kb.buildAll();

        // 步骤5：获取编译后的 KieModule（规则模块，包含所有编译好的规则）
        KieModule kieModule = kb.getKieModule();

        // 步骤6：创建 KieContainer（规则容器，管理 KieModule，用于创建 KieSession）
        KieContainer kieContainer = kieServices.newKieContainer(kieModule.getReleaseId());
        return kieContainer;
    }
}
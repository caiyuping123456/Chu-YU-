package com.atguigu.daijia.rules.service.impl;

import com.alibaba.fastjson.JSON;
import com.atguigu.daijia.model.entity.rule.FeeRule;
import com.atguigu.daijia.model.form.rules.FeeRuleRequest;
import com.atguigu.daijia.model.form.rules.FeeRuleRequestForm;
import com.atguigu.daijia.model.vo.rules.FeeRuleResponse;
import com.atguigu.daijia.model.vo.rules.FeeRuleResponseVo;
import com.atguigu.daijia.rules.config.DroolsHelper;
import com.atguigu.daijia.rules.mapper.FeeRuleMapper;
import com.atguigu.daijia.rules.service.FeeRuleService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.joda.time.DateTime;
import org.kie.api.runtime.KieContainer;
import org.kie.api.runtime.KieSession;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@SuppressWarnings({"unchecked", "rawtypes"})
public class FeeRuleServiceImpl implements FeeRuleService {


    @Resource
    private KieContainer kieContainer;

    @Resource
    private FeeRuleMapper feeRuleMapper;

    @Override
    public FeeRuleResponseVo calculateOrderFee(FeeRuleRequestForm feeRuleRequestForm) {
        //封装传入对象
        FeeRuleRequest feeRuleRequest = new FeeRuleRequest();
        feeRuleRequest.setDistance(feeRuleRequestForm.getDistance());
        feeRuleRequest.setStartTime(new DateTime(feeRuleRequestForm.getStartTime()).toString("HH:mm:ss"));
        feeRuleRequest.setWaitMinute(feeRuleRequestForm.getWaitMinute());
        log.info("传入参数：{}", JSON.toJSONString(feeRuleRequest));

        // 开启会话
        KieSession kieSession = kieContainer.newKieSession();

        //封装返回对象
        FeeRuleResponse feeRuleResponse = new FeeRuleResponse();
        kieSession.setGlobal("feeRuleResponse", feeRuleResponse);
        // 设置订单对象
        kieSession.insert(feeRuleRequest);
        // 触发规则
        kieSession.fireAllRules();
        // 中止会话
        kieSession.dispose();
        log.info("计算结果：{}", JSON.toJSONString(feeRuleResponse));

        //封装返回对象
        FeeRuleResponseVo feeRuleResponseVo = new FeeRuleResponseVo();
        BeanUtils.copyProperties(feeRuleResponse, feeRuleResponseVo);
        return feeRuleResponseVo;

//        //封装传入对象
//        FeeRuleRequest feeRuleRequest = new FeeRuleRequest();
//        feeRuleRequest.setDistance(feeRuleRequestForm.getDistance());
//        feeRuleRequest.setStartTime(new DateTime(feeRuleRequestForm.getStartTime()).toString("HH:mm:ss"));
//        feeRuleRequest.setWaitMinute(feeRuleRequestForm.getWaitMinute());
//        log.info("传入参数：{}", JSON.toJSONString(feeRuleRequest));
//
//        //获取最新订单费用规则
//        FeeRule feeRule = feeRuleMapper.selectOne(new LambdaQueryWrapper<FeeRule>().orderByDesc(FeeRule::getId).last("limit 1"));
//        //从数据库中获取规则
//        KieSession kieSession = DroolsHelper.loadForRule(feeRule.getRule());
//
//        //封装返回对象
//        FeeRuleResponse feeRuleResponse = new FeeRuleResponse();
//        kieSession.setGlobal("feeRuleResponse", feeRuleResponse);
//        // 设置订单对象
//        kieSession.insert(feeRuleRequest);
//        // 触发规则
//        kieSession.fireAllRules();
//        // 中止会话
//        kieSession.dispose();
//        log.info("计算结果：{}", JSON.toJSONString(feeRuleResponse));
//
//        //封装返回对象
//        FeeRuleResponseVo feeRuleResponseVo = new FeeRuleResponseVo();
//        feeRuleResponseVo.setFeeRuleId(feeRule.getId());
//        BeanUtils.copyProperties(feeRuleResponse, feeRuleResponseVo);
//        return feeRuleResponseVo;
    }
}

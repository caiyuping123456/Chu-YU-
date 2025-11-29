package com.atguigu.daijia.customer.service.impl;

import ch.qos.logback.core.joran.util.beans.BeanUtil;
import cn.binarywang.wx.miniapp.api.WxMaService;
import cn.binarywang.wx.miniapp.bean.WxMaJscode2SessionResult;
import com.atguigu.daijia.customer.mapper.CustomerInfoMapper;
import com.atguigu.daijia.customer.mapper.CustomerLoginLogMapper;
import com.atguigu.daijia.customer.service.CustomerInfoService;
import com.atguigu.daijia.model.entity.customer.CustomerInfo;
import com.atguigu.daijia.model.entity.customer.CustomerLoginLog;
import com.atguigu.daijia.model.vo.customer.CustomerInfoVo;
import com.atguigu.daijia.model.vo.customer.CustomerLoginVo;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import me.chanjar.weixin.common.error.WxErrorException;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

@Slf4j
@Service
@SuppressWarnings({"unchecked", "rawtypes"})
public class CustomerInfoServiceImpl extends ServiceImpl<CustomerInfoMapper, CustomerInfo> implements CustomerInfoService {

    @Resource
    private WxMaService wxMaService;
    @Resource
    private CustomerInfoMapper customerInfoMapper;
    @Resource
    private CustomerLoginLogMapper customerLoginLogMapper;
    //微信小程序登录接口
    @Override
    public Long login(String code) {
        //获取code值，调用微信工具类，获取openid
        String openid = null;
        try {
            WxMaJscode2SessionResult sessionInfo = wxMaService.getUserService().getSessionInfo(code);
            //根据session获取openid
            openid = sessionInfo.getOpenid();
        } catch (WxErrorException e) {
            throw new RuntimeException(e);
        }
        //根据openid查询数据库，判断是否第一次登录
        LambdaQueryWrapper<CustomerInfo> customerInfoLambdaQueryWrapper = new LambdaQueryWrapper<>();
        customerInfoLambdaQueryWrapper.eq(CustomerInfo::getWxOpenId,openid);
        CustomerInfo customerInfo = customerInfoMapper.selectOne(customerInfoLambdaQueryWrapper);
        if (customerInfo == null) {
            //如果第一次登录，添加用户信息
           customerInfo = new CustomerInfo();
           customerInfo.setNickname(String.valueOf(System.currentTimeMillis()));
           customerInfo.setWxOpenId(openid);
           //头像
           customerInfo.setAvatarUrl("123");
           customerInfoMapper.insert(customerInfo);
        }
        //记录登录日志
        CustomerLoginLog customerLoginLog = new CustomerLoginLog();
        customerLoginLog.setCustomerId(customerInfo.getId());
        customerLoginLog.setMsg("小程序登录");
        customerLoginLogMapper.insert(customerLoginLog);

        //返回用户id
        return customerInfo.getId();
    }

    //获取用户信息
    @Override
    public CustomerLoginVo getCustomerLoginInfo(Long customerId) {
        //根据UserId查询redis
        CustomerInfo customerInfo = this.getById(customerId);
        //封装到Vo中
        CustomerLoginVo customerLoginVo = new CustomerLoginVo();
        BeanUtils.copyProperties(customerInfo, customerLoginVo);
        //判断是否绑定手机号
        String phone = customerInfo.getPhone();
        boolean isBindPhone= StringUtils.hasText(phone);
        customerLoginVo.setIsBindPhone(true);//判断是否为空
        //返回
        return customerLoginVo;
    }

    @Override
    public String getCustomerOpenId(Long customerId) {
        //查询数据库，获取微信ID
        CustomerInfo customerInfo = this.getOne(new LambdaQueryWrapper<CustomerInfo>().eq(CustomerInfo::getId, customerId).select(CustomerInfo::getWxOpenId));
        return customerInfo.getWxOpenId();
    }
}

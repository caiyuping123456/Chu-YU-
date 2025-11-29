package com.atguigu.daijia.customer.controller;

import com.atguigu.daijia.common.login.Login;
import com.atguigu.daijia.common.result.Result;
import com.atguigu.daijia.common.util.AuthContextHolder;
import com.atguigu.daijia.customer.service.CustomerService;
import com.atguigu.daijia.model.vo.customer.CustomerLoginVo;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

@Slf4j
@Tag(name = "客户API接口管理")
@RestController
@RequestMapping("/customer")
@SuppressWarnings({"unchecked", "rawtypes"})
public class CustomerController {

    @Resource
    private CustomerService customerInfoService;

    @Operation(summary = "小程序授权登录")
    @GetMapping("/login/{code}")//code是临时票据
    public Result<String> login(@PathVariable String code) {
        return Result.ok(customerInfoService.login(code));
    }

    @Operation(summary = "获取客户登录信息")
    @Login//执行aop
    @GetMapping("/getCustomerLoginInfo")
    public Result<CustomerLoginVo> getCustomerLoginInfo(@RequestHeader("token") String token) {
        //从ThreadLocal中获取id
        Long userId = AuthContextHolder.getUserId();
        //没有就返回失败
        if(userId == null) return Result.fail();
        CustomerLoginVo customerInfo = customerInfoService.getCustomerInfo(userId);
        return Result.ok(customerInfo);
    }

    @Operation(summary = "更新用户微信手机号")
    @PostMapping("/updateWxPhone")
    public Result updateWxPhone() {
        //updateWxPhoneForm.setCustomerId(AuthContextHolder.getUserId());
        //customerInfoService.updateWxPhoneNumber(updateWxPhoneForm);/updateCustomerInfo
        return Result.ok(true);
    }


/*      @Operation(summary = "获取客户登录信息")
        @GetMapping("/getCustomerLoginInfo")
        public Result<CustomerLoginVo> getCustomerLoginInfo(@RequestHeader("token") String token) {
            CustomerLoginVo customerLoginInfo = customerInfoService.getCustomerLoginInfo(token);
            return Result.ok(customerLoginInfo);
        }*/
}


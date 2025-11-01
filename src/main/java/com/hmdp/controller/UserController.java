package com.hmdp.controller;


import cn.hutool.Hutool;
import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.RandomUtil;
import com.hmdp.dto.LoginFormDTO;
import com.hmdp.dto.Result;
import com.hmdp.dto.UserDTO;
import com.hmdp.entity.User;
import com.hmdp.entity.UserInfo;
import com.hmdp.service.IUserInfoService;
import com.hmdp.service.IUserService;
import com.hmdp.utils.RegexUtils;
import com.hmdp.utils.UserHolder;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.servlet.http.HttpSession;

/**
 * <p>
 * 前端控制器
 * </p>
 *
 * @author 虎哥
 * @since 2021-12-22
 */
@Slf4j
@RestController
@RequestMapping("/user")
public class UserController {

    @Resource
    private IUserService userService;

    @Resource
    private IUserInfoService userInfoService;

    /**
     * 发送手机验证码
     */
    @PostMapping("code")
    public Result sendCode(@RequestParam("phone") String phone, HttpSession session) {
        // TODO 发送短信验证码并保存验证码
        if(RegexUtils.isPhoneInvalid(phone)) {
            return Result.fail("手机号不合法");
        }
        String code = RandomUtil.randomNumbers(6);
        log.info("验证码为：{}",code);
        session.setAttribute("code",code);
        return Result.ok("已发送验证码");
    }

    /**
     * 登录功能
     * @param loginForm 登录参数，包含手机号、验证码；或者手机号、密码
     */
    @PostMapping("/login")
    public Result login(@RequestBody LoginFormDTO loginForm, HttpSession session){
        // TODO 实现登录功能
        //1.校验手机号是否合法
        if(RegexUtils.isPhoneInvalid(loginForm.getPhone())) {
            return Result.fail("手机格式错误！");
        }
        //2.校验验证码是否正确
        Object cacheCode =  session.getAttribute("code");
        if(cacheCode == null || !cacheCode.toString().equals(loginForm.getCode())) {//注意：字符串比较应该用equals函数
            return Result.fail("验证码不正确");
        }

        //3.判断该手机号的用户是否存在
        User user = userService.getByPhone(loginForm.getPhone());

        //4.不存在则新增用户
        if(user == null) {
            user = userService.saveUserByPhone(loginForm.getPhone());
        }

        //将User类型转为只包含重要字段的UserDTO对象，既可以节省session当中的内容，也可以避免暴露敏感信息
        UserDTO userDTO = BeanUtil.copyProperties(user,UserDTO.class);
        //5.存在则将用户存在session当中,便于后续使用
        session.setAttribute("user",userDTO);
        log.info("登陆成功");
        return Result.ok();
    }

    /**
     * 登出功能
     * @return 无
     */
    @PostMapping("/logout")
    public Result logout(){
        // TODO 实现登出功能
        return Result.fail("功能未完成");
    }

    /**
     * 登录之后将用户信息返回给前端
     * @return
     */
    @GetMapping("/me")
    public Result me(){
        // TODO 获取当前登录的用户并返回
        UserDTO userDTO = UserHolder.getUser();
        return Result.ok(userDTO);
    }

    @GetMapping("/info/{id}")
    public Result info(@PathVariable("id") Long userId){
        // 查询详情
        UserInfo info = userInfoService.getById(userId);
        if (info == null) {
            // 没有详情，应该是第一次查看详情
            return Result.ok();
        }
        info.setCreateTime(null);
        info.setUpdateTime(null);
        // 返回
        return Result.ok(info);
    }
}

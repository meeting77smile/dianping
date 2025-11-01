package com.hmdp.interceptor;

import com.hmdp.dto.UserDTO;
import com.hmdp.utils.UserHolder;
import org.springframework.web.servlet.HandlerInterceptor;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

public class LoginInterceptor implements HandlerInterceptor {

    /**
     * Controller方法之前执行
     * 将用户信息存储在ThreadLocal当中
     * @param request
     * @param response
     * @param handler
     * @return
     * @throws Exception
     */
    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        //1.从session获取当前用户
        HttpSession session = request.getSession();
        UserDTO userDTO = (UserDTO) session.getAttribute("user");

        //2.如果用户不存在
        if (userDTO == null) {
            //3.不存在返回401状态码（401 表示客户端请求需要用户身份验证，但请求中缺少或提供了无效的身份验证凭证）
            response.setStatus(401);
            return false;
        }

        //4.如果用户存在，将用户信息保存到ThreadLocal（线程安全的，方便同一条请求后续需要使用该用户，又避免线程不安全）
        UserHolder.saveUser(userDTO);

        //放行
        return true;
    }

    //（Controller和）视图渲染处理完之后，将视图返回给前端前
    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler, Exception ex) throws Exception {
        //移除ThreadLocal的用户，避免内存泄露
        UserHolder.removeUser();
    }
}

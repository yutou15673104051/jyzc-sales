package com.sbwork.attachment.filter;

import com.sbwork.attachment.service.LocalAttachmentReadService;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import javax.annotation.Resource;
import javax.servlet.FilterChain;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

/**
 * 拦截 GET /sys/attachment/read/{id}，走本地 Range 读取，避开框架原接口的权限校验。
 * 缩略图路径 /sys/attachment/read/thumb/{id} 仍交给原接口。
 */
@Component
@Order(Ordered.LOWEST_PRECEDENCE)
public class AttachmentRangeReadFilter extends OncePerRequestFilter {

    private static final String READ_PREFIX = "/sys/attachment/read/";

    @Resource
    private LocalAttachmentReadService localAttachmentReadService;

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        String path = path(request);
        if (!path.startsWith(READ_PREFIX)) {
            return true;
        }
        String rest = path.substring(READ_PREFIX.length());
        if (rest.isEmpty() || rest.contains("/")) {
            return true;
        }
        String method = request.getMethod();
        return !"GET".equalsIgnoreCase(method) && !"HEAD".equalsIgnoreCase(method);
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {
        String path = path(request);
        String id = path.substring(READ_PREFIX.length());
        localAttachmentReadService.read(id, request, response);
    }

    private String path(HttpServletRequest request) {
        String uri = request.getRequestURI();
        String context = request.getContextPath();
        if (context != null && !context.isEmpty() && uri.startsWith(context)) {
            uri = uri.substring(context.length());
        }
        return uri;
    }
}

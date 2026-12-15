package com.ruoyi.framework.websocket.core.session;

import org.springframework.web.socket.WebSocketSession;

import java.util.Collection;

/**
 * {@link WebSocketSession} 管理器的接口
 *
 * @author HuWillis
 * @since 1.0.0
 */
public interface WebSocketSessionManager {

    /**
     * 添加 Session。
     *
     * @param session 会话
     * @since 1.0.0
     */
    void addSession(WebSocketSession session);

    /**
     * 移除 Session。
     *
     * @param session 会话
     * @since 1.0.0
     */
    void removeSession(WebSocketSession session);

    /**
     * 获取指定编号的 Session。
     *
     * @param id Session 编号
     * @return Session
     * @since 1.0.0
     */
    WebSocketSession getSession(String id);

    /**
     * 获取指定用户类型的 Session 列表。
     *
     * @param userType 用户类型
     * @return Session 列表
     * @since 1.0.0
     */
    Collection<WebSocketSession> getSessionList(Integer userType);

    /**
     * 获取指定用户编号的 Session 列表。
     *
     * @param userType 用户类型
     * @param userId 用户编号
     * @return Session 列表
     * @since 1.0.0
     */
    Collection<WebSocketSession> getSessionList(Integer userType, Long userId);

}
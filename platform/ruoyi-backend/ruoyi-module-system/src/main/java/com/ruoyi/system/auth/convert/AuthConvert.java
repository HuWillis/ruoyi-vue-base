package com.ruoyi.system.auth.convert;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.ObjUtil;
import com.ruoyi.common.util.object.BeanUtils;
import com.ruoyi.system.sms.api.dto.code.SmsCodeSendReqDTO;
import com.ruoyi.system.sms.api.dto.code.SmsCodeUseReqDTO;
import com.ruoyi.system.social.api.dto.SocialUserBindReqDTO;
import com.ruoyi.system.auth.model.vo.AuthPermissionInfoRespVO;
import com.ruoyi.system.auth.model.vo.AuthSmsLoginReqVO;
import com.ruoyi.system.auth.model.vo.AuthSmsSendReqVO;
import com.ruoyi.system.auth.model.vo.AuthSocialLoginReqVO;
import com.ruoyi.system.permission.model.entity.MenuDO;
import com.ruoyi.system.permission.model.entity.RoleDO;
import com.ruoyi.system.user.model.entity.AdminUserDO;
import com.ruoyi.system.permission.model.enums.MenuTypeEnum;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.factory.Mappers;
import org.slf4j.LoggerFactory;

import java.util.*;

import static com.ruoyi.common.util.collection.CollectionUtils.convertSet;
import static com.ruoyi.common.util.collection.CollectionUtils.filterList;
import static com.ruoyi.system.permission.model.entity.MenuDO.ID_ROOT;

/**
 * 转换认证相关的数据对象。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Mapper
public interface AuthConvert {

    /**
     * 由 MapStruct 创建的共享转换器。
     *
     * @since 1.0.0
     */
    AuthConvert INSTANCE = Mappers.getMapper(AuthConvert.class);

    /**
     * 转换源对象并映射目标字段。
     *
     * @param user 管理后台的用户持久化对象
     * @param roleList 角色列表
     * @param menuList 菜单列表
     * @return 转换后的目标对象
     * @since 1.0.0
     */
    default AuthPermissionInfoRespVO convert(AdminUserDO user, List<RoleDO> roleList, List<MenuDO> menuList) {
        return AuthPermissionInfoRespVO.builder()
                .user(BeanUtils.toBean(user, AuthPermissionInfoRespVO.UserVO.class))
                .roles(convertSet(roleList, RoleDO::getCode))
                // 权限标识信息
                .permissions(convertSet(menuList, MenuDO::getPermission))
                // 菜单树
                .menus(buildMenuTree(menuList))
                .build();
    }

    /**
     * 将菜单列表，构建成菜单树。
     *
     * @param menuList 菜单列表
     * @return 菜单树
     * @since 1.0.0
     */
    default List<AuthPermissionInfoRespVO.MenuVO> buildMenuTree(List<MenuDO> menuList) {
        if (CollUtil.isEmpty(menuList)) {
            return Collections.emptyList();
        }
        // 移除按钮
        menuList.removeIf(menu -> menu.getType().equals(MenuTypeEnum.BUTTON.getType()));
        // 排序，保证菜单的有序性
        menuList.sort(Comparator.comparing(MenuDO::getSort));

        // 构建菜单树
        // 使用 LinkedHashMap 的原因，是为了排序 。实际也可以用 Stream API ，就是太丑了。
        Map<Long, AuthPermissionInfoRespVO.MenuVO> treeNodeMap = new LinkedHashMap<>();
        menuList.forEach(menu -> treeNodeMap.put(menu.getMenuId(),
                BeanUtils.toBean(menu, AuthPermissionInfoRespVO.MenuVO.class)));
        // 处理父子关系
        treeNodeMap.values().stream().filter(node -> ObjUtil.notEqual(node.getParentId(), ID_ROOT)).forEach(childNode -> {
            // 获得父节点
            AuthPermissionInfoRespVO.MenuVO parentNode = treeNodeMap.get(childNode.getParentId());
            if (parentNode == null) {
                LoggerFactory.getLogger(getClass()).error("[buildRouterTree][resource({}) 找不到父资源({})]",
                        childNode.getId(), childNode.getParentId());
                return;
            }
            // 将自己添加到父节点中
            if (parentNode.getChildren() == null) {
                parentNode.setChildren(new ArrayList<>());
            }
            parentNode.getChildren().add(childNode);
        });
        // 获得到所有的根节点
        return filterList(treeNodeMap.values(), node -> ID_ROOT.equals(node.getParentId()));
    }

    /**
     * 转换源对象并映射目标字段。
     *
     * @param userId 用户编号
     * @param userType 用户类型
     * @param reqVO 请求参数
     * @return 社交账号绑定请求
     * @since 1.0.0
     */
    @Mapping(source = "reqVO.type", target = "socialType")
    @Mapping(target = "redirectUri", ignore = true)
    SocialUserBindReqDTO convert(Long userId, Integer userType, AuthSocialLoginReqVO reqVO);

    /**
     * 转换源对象并映射目标字段。
     *
     * @param reqVO 管理端发送手机验证码
     * @return 短信验证码的发送 Request DTO
     * @since 1.0.0
     */
    // 发送方 IP 由调用方从当前请求获取。
    @Mapping(target = "createIp", ignore = true)
    SmsCodeSendReqDTO convert(AuthSmsSendReqVO reqVO);

    /**
     * 转换源对象并映射目标字段。
     *
     * @param reqVO 管理端短信验证码的登录
     * @param scene 发送场景
     * @param usedIp 使用 IP
     * @return 短信验证码的使用 Request DTO
     * @since 1.0.0
     */
    SmsCodeUseReqDTO convert(AuthSmsLoginReqVO reqVO, Integer scene, String usedIp);

}

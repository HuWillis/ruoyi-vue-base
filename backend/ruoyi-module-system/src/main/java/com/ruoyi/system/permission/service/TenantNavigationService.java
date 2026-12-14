package com.ruoyi.system.permission.service;

import cn.hutool.core.util.StrUtil;
import com.ruoyi.common.util.object.BeanUtils;
import com.ruoyi.system.permission.mapper.TenantMenuMapper;
import com.ruoyi.system.permission.mapper.TenantMenuConfigMapper;
import com.ruoyi.system.permission.model.entity.MenuDO;
import com.ruoyi.system.permission.model.entity.TenantMenuDO;
import com.ruoyi.system.permission.model.entity.TenantMenuConfigDO;
import com.ruoyi.system.permission.model.vo.menu.MenuSaveVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;
import static com.ruoyi.common.exception.util.ServiceExceptionUtil.exception;
import static com.ruoyi.system.common.constants.ErrorCodeConstants.*;

/**
 * 租户导航与平台菜单展示偏好，只有平台菜单可以定义服务端权限。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Service
@RequiredArgsConstructor
public class TenantNavigationService {

    /**
     * 自定义导航独立编号段，与平台菜单共用角色授权关系。
     *
     * @since 1.0.0
     */
    public static final long CUSTOM_ID_START = 1_000_000_000_000L;

    /**
     * 当前租户的导航。
     *
     * @since 1.0.0
     */
    private final TenantMenuMapper menus;

    /**
     * 当前租户的展示偏好。
     *
     * @since 1.0.0
     */
    private final TenantMenuConfigMapper preferences;

    /**
     * 在套餐过滤之后叠加展示属性及租户导航，不修改平台缓存对象。
     *
     * @param standard 当前套餐允许的标准菜单
     * @return 当前租户完整菜单
     * @since 1.0.0
     */
    public List<MenuDO> merge(List<MenuDO> standard) {
        Map<Long, TenantMenuConfigDO> config = preferences.selectList().stream()
                .collect(Collectors.toMap(TenantMenuConfigDO::getMenuId, Function.identity()));
        List<MenuDO> result = new ArrayList<>();
        for (MenuDO original : standard) {
            TenantMenuConfigDO custom = config.get(original.getId());
            if (custom == null) {
                result.add(original);
            } else {
                result.add(BeanUtils.toBean(original, MenuDO.class).setName(custom.getName())
                        .setIcon(custom.getIcon()).setSort(custom.getSort()).setVisible(custom.getVisible()));
            }
        }
        for (TenantMenuDO custom : menus.selectList()) {
            result.add(BeanUtils.toBean(custom, MenuDO.class).setPermission(""));
        }
        return result;
    }

    /**
     * 写入自定义导航或覆盖平台展示属性。以当前可见树核对归属、重名及父子环。
     *
     * @param input 提交的菜单内容
     * @param allowed 已按租户与套餐筛选的菜单
     * @param create 是否新增
     * @return 菜单编号
     * @since 1.0.0
     */
    public Long save(MenuSaveVO input, List<MenuDO> allowed, boolean create) {
        Map<Long, MenuDO> tree = allowed.stream().collect(Collectors.toMap(MenuDO::getId, Function.identity()));
        Long id = create ? null : input.getId();
        MenuDO original = tree.get(id);
        if (!create && original == null) {
            throw exception(MENU_NOT_EXISTS);
        }
        if (id != null && id < CUSTOM_ID_START) {
            // 展示偏好只复制四个字段，权限、路由、启用状态始终由平台决定。
            TenantMenuConfigDO config = preferences.selectOne(TenantMenuConfigDO::getMenuId, id);
            boolean insert = config == null;
            if (insert) {
                config = new TenantMenuConfigDO().setMenuId(id);
            }
            config.setName(input.getName()).setSort(input.getSort()).setIcon(input.getIcon())
                    .setVisible(input.getVisible() == null ? original.getVisible() : input.getVisible());
            if (insert) {
                preferences.insert(config);
            } else {
                preferences.updateById(config);
            }
            return id;
        }
        if (!Set.of(1, 2).contains(input.getType()) || StrUtil.isNotBlank(input.getPermission())
                || StrUtil.isBlank(input.getPath()) || input.getPath().startsWith("//")
                || (input.getPath().contains(":") && !input.getPath().startsWith("https://"))
                || input.getPath().contains("..") || input.getPath().contains("\\")
                || (StrUtil.isNotBlank(input.getComponent()) && !input.getComponent().matches("[a-zA-Z0-9/_-]+"))) {
            throw exception(MENU_NOT_EXISTS);
        }
        Long parentId = input.getParentId();
        Set<Long> seen = new HashSet<>();
        while (!Objects.equals(parentId, MenuDO.ID_ROOT)) {
            MenuDO parent = tree.get(parentId);
            if (parent == null || parent.getType() == 3 || !seen.add(parentId) || parentId.equals(id)) {
                throw exception(MENU_PARENT_NOT_DIR_OR_MENU);
            }
            parentId = parent.getParentId();
        }
        for (MenuDO existing : allowed) {
            if (!existing.getId().equals(id) && ((Objects.equals(existing.getParentId(), input.getParentId())
                    && (Objects.equals(existing.getName(), input.getName()) || Objects.equals(existing.getPath(), input.getPath())))
                    || (StrUtil.isNotBlank(input.getComponentName())
                    && Objects.equals(input.getComponentName(), existing.getComponentName())))) {
                throw exception(MENU_NAME_DUPLICATE, input.getName());
            }
        }
        TenantMenuDO row = BeanUtils.toBean(input, TenantMenuDO.class).setId(id);
        if (create) {
            menus.insert(row);
        } else {
            menus.updateById(row);
        }
        return row.getId();
    }

    /**
     * 删除本租户自建菜单，禁止删除平台目录或留下孤立的子菜单。
     *
     * @param id 自定义菜单编号
     * @since 1.0.0
     */
    public void remove(Long id) {
        if (id < CUSTOM_ID_START || menus.selectById(id) == null) {
            throw exception(MENU_NOT_EXISTS);
        }
        if (menus.selectCount(TenantMenuDO::getParentId, id) > 0) {
            throw exception(MENU_EXISTS_CHILDREN);
        }
        menus.deleteById(id);
    }
}

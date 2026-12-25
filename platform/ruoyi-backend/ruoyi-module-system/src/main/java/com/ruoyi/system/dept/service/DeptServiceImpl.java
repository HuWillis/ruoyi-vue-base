package com.ruoyi.system.dept.service;

import cn.hutool.core.collection.CollUtil;
import com.ruoyi.framework.security.spi.permission.dto.DeptDataPermissionRespDTO;
import com.ruoyi.common.enums.CommonStatusEnum;
import com.ruoyi.common.util.object.BeanUtils;
import com.ruoyi.framework.datapermission.core.annotation.DataPermission;
import com.ruoyi.framework.datapermission.core.aop.DataPermissionContextHolder;
import com.ruoyi.system.dept.model.vo.DeptListReqVO;
import com.ruoyi.system.dept.model.vo.DeptSaveReqVO;
import com.ruoyi.system.dept.model.entity.DeptDO;
import com.ruoyi.system.dept.mapper.DeptMapper;
import com.ruoyi.system.common.constants.RedisKeyConstants;
import com.ruoyi.system.permission.service.PermissionService;
import com.google.common.annotations.VisibleForTesting;
import com.ruoyi.system.tenant.service.TenantService;
import com.ruoyi.framework.datapermission.core.util.DataPermissionUtils;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

import jakarta.annotation.Resource;
import java.util.*;

import static com.ruoyi.common.exception.util.ServiceExceptionUtil.exception;
import static com.ruoyi.common.util.collection.CollectionUtils.convertMap;
import static com.ruoyi.common.util.collection.CollectionUtils.convertSet;
import static com.ruoyi.framework.security.core.util.SecurityFrameworkUtils.skipPermissionCheck;
import static com.ruoyi.system.common.constants.ErrorCodeConstants.*;

/**
 * 部门服务实现。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Service
@Validated
public class DeptServiceImpl implements DeptService {

    /**
     * 部门数据访问接口。
     *
     * @since 1.0.0
     */
    @Resource
    private DeptMapper deptMapper;

    /**
     * 部门树与账号额度共用租户行锁。写入前先锁定，避免两个并发请求都在旧树上通过校验。
     *
     * @since 1.0.0
     */
    @Resource
    @Lazy
    private TenantService tenantService;

    /**
     * 权限服务接口。
     *
     * @since 1.0.0
     */
    @Resource
    @Lazy // 延迟，避免循环依赖报错
    private PermissionService permissionService;

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    @CacheEvict(cacheNames = RedisKeyConstants.DEPT_CHILDREN_ID_LIST, allEntries = true)
    public Long createDept(DeptSaveReqVO createReqVO) {
        tenantService.lockCurrentTenant();
        if (createReqVO.getParentId() == null) {
            createReqVO.setParentId(DeptDO.PARENT_ID_ROOT);
        }
        validateParentDept(null, createReqVO.getParentId());
        validateDeptNameUnique(null, createReqVO.getParentId(), createReqVO.getName());

        DeptDO dept = BeanUtils.toBean(createReqVO, DeptDO.class);
        deptMapper.insert(dept.setDeptId(null));
        return dept.getDeptId();
    }

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    @CacheEvict(cacheNames = RedisKeyConstants.DEPT_CHILDREN_ID_LIST, allEntries = true)
    public void updateDept(DeptSaveReqVO updateReqVO) {
        tenantService.lockCurrentTenant();
        if (updateReqVO.getParentId() == null) {
            updateReqVO.setParentId(DeptDO.PARENT_ID_ROOT);
        }
        validateDeptExists(updateReqVO.getId());
        validateParentDept(updateReqVO.getId(), updateReqVO.getParentId());
        validateDeptNameUnique(updateReqVO.getId(), updateReqVO.getParentId(), updateReqVO.getName());

        DeptDO updateObj = BeanUtils.toBean(updateReqVO, DeptDO.class);
        deptMapper.updateById(updateObj);
    }

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    @CacheEvict(cacheNames = RedisKeyConstants.DEPT_CHILDREN_ID_LIST, allEntries = true)
    public void deleteDept(Long id) {
        tenantService.lockCurrentTenant();
        validateDeptExists(id);
        validateNoChildren(Collections.singleton(id));
        deptMapper.deleteById(id);
    }

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    @CacheEvict(cacheNames = RedisKeyConstants.DEPT_CHILDREN_ID_LIST, allEntries = true)
    public void deleteDeptList(List<Long> ids, Long userId) {
        if (CollUtil.isEmpty(ids)) {
            return;
        }
        tenantService.lockCurrentTenant();
        validateDeptListDataScope(ids, userId);
        validateNoChildren(ids);
        deptMapper.deleteByIds(ids);
    }

    /**
     * 删除目标已通过权限校验。子项可能对操作者隐藏，因此只在存在性查询中关闭部门过滤，仍受租户限制。
     *
     * @param ids 当前操作者可删除的部门编号
     * @since 1.0.0
     */
    private void validateNoChildren(Collection<Long> ids) {
        if (DataPermissionUtils.executeIgnore(() -> deptMapper.existsByParentIds(ids))) {
            throw exception(DEPT_EXITS_CHILDREN);
        }
    }

    /**
     * 校验部门们是否都在用户的数据权限范围内，任一不在则整体拒绝。
     * <p>
     * 原因：数据权限插件只会删除范围内的部门，导致批量删除时“部分成功”
     * 相关 PR：<a href="https://gitee.com/zhijiantianya/ruoyi-vue-pro/pulls/1582">zhijiantianya/ruoyi-vue-pro #1582</a>
     *
     * @param ids 部门编号数组
     * @param userId 用户编号
     * @since 1.0.0
     */
    @VisibleForTesting
    void validateDeptListDataScope(Collection<Long> ids, Long userId) {
        if (CollUtil.isEmpty(ids)) {
            return;
        }
        // 特殊：跨租户访问、忽略数据权限时，与数据权限插件保持一致，无需校验
        if (skipPermissionCheck()) {
            return;
        }
        DataPermission dataPermission = DataPermissionContextHolder.get();
        if (dataPermission != null && !dataPermission.enable()) {
            return;
        }

        // 校验每个部门：与 DeptDataPermissionRule 对部门表的过滤保持一致
        DeptDataPermissionRespDTO deptDataPermission = permissionService.getDeptDataPermission(userId);
        if (Boolean.TRUE.equals(deptDataPermission.getAll())) {
            return;
        }
        for (Long id : ids) {
            if (!CollUtil.contains(deptDataPermission.getDeptIds(), id)) {
                throw exception(DEPT_NOT_IN_SCOPE, id);
            }
        }
    }

    /**
     * 校验部门是否存在。
     *
     * @param id 编号
     * @since 1.0.0
     */
    @VisibleForTesting
    void validateDeptExists(Long id) {
        if (id == null || deptMapper.selectById(id) == null) {
            throw exception(DEPT_NOT_FOUND);
        }
    }

    /**
     * 校验新上级可见且不会导致部门层级成环。
     *
     * @param id 正在移动的部门编号，新增时为 null
     * @param parentId 新上级编号，为 null 或 0 时表示顶级部门
     * @since 1.0.0
     */
    @VisibleForTesting
    void validateParentDept(Long id, Long parentId) {
        if (parentId == null || DeptDO.PARENT_ID_ROOT.equals(parentId)) {
            return;
        }
        if (Objects.equals(id, parentId)) {
            throw exception(DEPT_PARENT_ERROR);
        }
        DeptDO parentDept = deptMapper.selectById(parentId);
        if (parentDept == null) {
            throw exception(DEPT_PARENT_NOT_EXITS);
        }
        if (parentDept.getParentId() != null && !DeptDO.PARENT_ID_ROOT.equals(parentDept.getParentId())) {
            validateAncestors(id, parentDept);
        }
    }

    /**
     * 沿同租户的父链查重，既拒绝移入自身后代，也拒绝接入已有环路。
     *
     * @param id 正在移动的部门，新增时为 null
     * @param parent 已通过可见性检查的新上级
     * @since 1.0.0
     */
    private void validateAncestors(Long id, DeptDO parent) {
        // 新上级已经按数据权限校验。仅在读取父子编号时包含隐藏的中间节点，租户过滤仍生效。
        List<DeptDO> hierarchy = DataPermissionUtils.executeIgnore(deptMapper::selectHierarchy);
        Map<Long, DeptDO> departments = convertMap(hierarchy, DeptDO::getDeptId);
        Set<Long> visited = new HashSet<>();
        visited.add(id);
        while (parent != null) {
            if (!visited.add(parent.getDeptId())) {
                throw exception(DEPT_PARENT_IS_CHILD);
            }
            parent = departments.get(parent.getParentId());
        }
    }

    /**
     * 校验部门名称是否唯一。
     *
     * @param id 编号
     * @param parentId 上级编号
     * @param name 名称
     * @since 1.0.0
     */
    @VisibleForTesting
    void validateDeptNameUnique(Long id, Long parentId, String name) {
        // 同级重名约束覆盖当前租户所有部门，只向调用方返回冲突结果。
        DeptDO dept = DataPermissionUtils.executeIgnore(() -> deptMapper.selectByParentIdAndName(parentId, name));
        if (dept != null && !Objects.equals(dept.getDeptId(), id)) {
            throw exception(DEPT_NAME_DUPLICATE);
        }
    }

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    public DeptDO getDept(Long id) {
        return deptMapper.selectById(id);
    }

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    public List<DeptDO> getDeptList(Collection<Long> ids) {
        if (CollUtil.isEmpty(ids)) {
            return Collections.emptyList();
        }
        return deptMapper.selectByIds(ids);
    }

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    public List<DeptDO> getDeptList(DeptListReqVO reqVO) {
        List<DeptDO> list = deptMapper.selectList(reqVO);
        list.sort(Comparator.comparing(DeptDO::getSort));
        return list;
    }

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    public List<DeptDO> getChildDeptList(Collection<Long> ids) {
        if (CollUtil.isEmpty(ids)) {
            return Collections.emptyList();
        }
        List<DeptDO> children = new ArrayList<>();
        Set<Long> visited = new HashSet<>(ids);
        Collection<Long> parentIds = ids;
        while (!parentIds.isEmpty()) {
            List<Long> next = new ArrayList<>();
            for (DeptDO dept : deptMapper.selectListByParentId(parentIds)) {
                if (visited.add(dept.getDeptId())) {
                    children.add(dept);
                    next.add(dept.getDeptId());
                }
            }
            parentIds = next;
        }
        return children;
    }

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    public List<DeptDO> getParentDeptList(Long id) {
        List<DeptDO> parents = new ArrayList<>();
        Set<Long> visitedDeptIds = new HashSet<>();
        visitedDeptIds.add(id);
        DeptDO dept = getDept(id);
        while (dept != null && dept.getParentId() != null
                && !DeptDO.PARENT_ID_ROOT.equals(dept.getParentId()) && visitedDeptIds.add(dept.getParentId())) {
            dept = getDept(dept.getParentId());
            if (dept == null) {
                break;
            }
            parents.add(dept);
        }
        return parents;
    }

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    public List<DeptDO> getDeptListByLeaderUserId(Long id) {
        return deptMapper.selectListByLeaderUserId(id);
    }

    /**
     * {@inheritDoc}
     * <p>
     * 禁用数据权限，避免建立不正确的缓存。
     *
     * @since 1.0.0
     */
    @Override
    @DataPermission(enable = false)
    @Cacheable(cacheNames = RedisKeyConstants.DEPT_CHILDREN_ID_LIST, key = "#id")
    public Set<Long> getChildDeptIdListFromCache(Long id) {
        List<DeptDO> children = getChildDeptList(id);
        return convertSet(children, DeptDO::getDeptId);
    }

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    public void validateDeptList(Collection<Long> ids) {
        if (CollUtil.isEmpty(ids)) {
            return;
        }
        // 仅在操作者当前可见的部门中检查启用状态。
        Map<Long, DeptDO> deptMap = getDeptMap(ids);
        ids.forEach(id -> {
            DeptDO dept = deptMap.get(id);
            if (dept == null) {
                throw exception(DEPT_NOT_FOUND);
            }
            if (!CommonStatusEnum.ENABLE.getStatus().equals(dept.getStatus())) {
                throw exception(DEPT_NOT_ENABLE, dept.getName());
            }
        });
    }

}

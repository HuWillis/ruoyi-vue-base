package com.ruoyi.system.dict.service;

import cn.hutool.core.util.StrUtil;
import com.google.common.annotations.VisibleForTesting;
import com.ruoyi.common.dict.DictEnum;
import com.ruoyi.common.model.PageResult;
import com.ruoyi.common.util.date.LocalDateTimeUtils;
import com.ruoyi.common.util.object.BeanUtils;
import com.ruoyi.common.util.object.PageUtils;
import com.ruoyi.framework.dict.core.DictFrameworkUtils;
import com.ruoyi.framework.mybatis.core.util.JdbcUtils;
import com.ruoyi.framework.tenant.core.util.TenantUtils;
import com.ruoyi.system.dict.mapper.DictDataMapper;
import com.ruoyi.system.dict.mapper.DictTypeMapper;
import com.ruoyi.system.dict.model.entity.DictTypeDO;
import com.ruoyi.system.dict.model.vo.type.DictTypePageReqVO;
import com.ruoyi.system.dict.model.vo.type.DictTypeSaveReqVO;
import jakarta.annotation.Resource;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.TreeSet;

import static com.ruoyi.common.exception.util.ServiceExceptionUtil.exception;
import static com.ruoyi.common.exception.util.ServiceExceptionUtil.invalidParamException;
import static com.ruoyi.system.common.constants.ErrorCodeConstants.*;

/**
 * 字典类型服务实现。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Service
public class DictTypeServiceImpl implements DictTypeService {

    /**
     * 查询类型下是否还存在字典项。
     *
     * @since 1.0.0
     */
    @Resource
    private DictDataMapper dictDataMapper;

    /**
     * 字典类型数据访问接口。
     *
     * @since 1.0.0
     */
    @Resource
    private DictTypeMapper dictTypeMapper;
    /** 模块已注册的标准定义。 */
    @Resource
    private DictCatalog catalog;

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    public PageResult<DictTypeDO> getDictTypePage(DictTypePageReqVO pageReqVO) {
        String category = pageReqVO.getCategory();
        if (DictEnum.Category.DYNAMIC.name().equals(category)) {
            return dictTypeMapper.selectPage(pageReqVO);
        }
        List<DictTypeDO> list = catalog.mergeTypes(Collections.emptyList());
        // 枚举没有创建时间，指定时间范围时只从数据库分页。
        if (pageReqVO.getCreateTime() != null && pageReqVO.getCreateTime().length > 0) {
            return StrUtil.isBlank(category) ? dictTypeMapper.selectPage(pageReqVO) : PageResult.empty();
        }
        list.removeIf(row -> (StrUtil.isNotBlank(pageReqVO.getCategory())
                        && !catalog.category(row.getType()).name().equals(pageReqVO.getCategory()))
                || (StrUtil.isNotBlank(pageReqVO.getType()) && !StrUtil.containsIgnoreCase(row.getType(), pageReqVO.getType()))
                || (StrUtil.isNotBlank(pageReqVO.getName()) && !StrUtil.containsIgnoreCase(row.getName(), pageReqVO.getName()))
                || (pageReqVO.getStatus() != null && !pageReqVO.getStatus().equals(row.getStatus())));
        if (StrUtil.isBlank(category)) {
            return DictCatalog.appendStandardPage(pageReqVO, dictTypeMapper.selectPage(pageReqVO), list);
        }
        return PageUtils.buildPageResult(pageReqVO, list);
    }

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    public DictTypeDO getDictType(Long id) {
        return dictTypeMapper.selectById(id);
    }

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    public DictTypeDO getDictType(String type) {
        DictTypeDO standard = catalog.type(type);
        return standard != null ? standard : dictTypeMapper.selectByType(type);
    }

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    public Long createDictType(DictTypeSaveReqVO createReqVO) {
        // 校验字典类型的名字的唯一性
        createReqVO.setName(normalizeName(createReqVO.getName()));
        validateDictTypeNameUnique(null, createReqVO.getName());
        // 校验字典类型的类型的唯一性
        validateDictTypeUnique(null, createReqVO.getType());
        if (!createReqVO.getType().matches(DictCatalog.TYPE_PATTERN)) {
            throw invalidParamException("字典类型须以小写字母开头，仅支持小写字母、数字和下划线，最长 100 个字符");
        }

        // 插入字典类型
        DictTypeDO dictType = BeanUtils.toBean(createReqVO, DictTypeDO.class);
        dictType.setDeletedTime(LocalDateTimeUtils.EMPTY); // 唯一索引，避免 null 值
        try {
            dictTypeMapper.insert(dictType.setDictTypeId(null).setCategory(DictEnum.Category.DYNAMIC.name()));
        } catch (DuplicateKeyException conflict) {
            // 并发创建时以数据库约束为准，按实际冲突字段返回错误。
            validateDictTypeNameUnique(null, dictType.getName());
            validateDictTypeUnique(null, dictType.getType());
            throw conflict;
        }
        JdbcUtils.executeAfterCommit(() -> DictFrameworkUtils.invalidate(dictType.getType()));
        return dictType.getDictTypeId();
    }

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    public void updateDictType(DictTypeSaveReqVO updateReqVO) {
        // 校验自己存在
        DictTypeDO current = validateDictTypeExists(updateReqVO.getId());
        if (!current.getType().equals(updateReqVO.getType())) {
            throw exception(DICT_CODE_READ_ONLY);
        }
        // 校验字典类型的名字的唯一性
        updateReqVO.setName(normalizeName(updateReqVO.getName()));
        validateDictTypeNameUnique(updateReqVO.getId(), updateReqVO.getName());
        // 校验字典类型的类型的唯一性
        validateDictTypeUnique(updateReqVO.getId(), updateReqVO.getType());

        // 更新字典类型
        DictTypeDO updateObj = BeanUtils.toBean(updateReqVO, DictTypeDO.class);
        try {
            if (dictTypeMapper.updateById(updateObj) != 1) {
                throw exception(DICT_TYPE_NOT_EXISTS);
            }
        } catch (DuplicateKeyException conflict) {
            throw exception(DICT_TYPE_NAME_DUPLICATE);
        }
        JdbcUtils.executeAfterCommit(() -> DictFrameworkUtils.invalidate(current.getType()));
    }

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    @Transactional(rollbackFor = Exception.class, isolation = Isolation.READ_COMMITTED)
    public void deleteDictType(Long id) {
        deleteDictTypeList(Collections.singletonList(id));
    }

    /**
     * 与新增字典项锁定同一条类型记录。按编号加锁，等待后读取最新已提交的子项。
     * 任一类型校验失败时，整批回滚。
     *
     * @since 1.0.0
     */
    @Override
    @Transactional(rollbackFor = Exception.class, isolation = Isolation.READ_COMMITTED)
    public void deleteDictTypeList(List<Long> ids) {
        if (ids.stream().anyMatch(Objects::isNull)) {
            throw exception(DICT_TYPE_NOT_EXISTS);
        }
        LocalDateTime now = LocalDateTime.now();
        for (Long id : new TreeSet<>(ids)) {
            DictTypeDO type = lockTypeById(id);
            if (type == null) {
                throw exception(DICT_TYPE_NOT_EXISTS);
            }
            catalog.requireDynamic(type.getType());
            if (dictDataMapper.selectCountByDictType(type.getType()) > 0) {
                throw exception(DICT_TYPE_HAS_CHILDREN);
            }
            if (dictTypeMapper.updateToDelete(id, now) != 1) {
                throw exception(DICT_TYPE_NOT_EXISTS);
            }
            JdbcUtils.executeAfterCommit(() -> DictFrameworkUtils.invalidate(type.getType()));
        }
    }

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    public List<DictTypeDO> getDictTypeList() {
        return catalog.mergeTypes(dictTypeMapper.selectList());
    }

    /** 保留旧版对不可见字符的处理，同时覆盖数据库判重时识别的首尾空白。 */
    private static String normalizeName(String name) {
        return name == null ? null : StrUtil.trim(name).replaceAll(DictTypeMapper.NAME_WHITESPACE, "");
    }

    /**
     * 校验字典类型名称是否唯一。
     *
     * @param id 编号
     * @param name 名称
     * @since 1.0.0
     */
    @VisibleForTesting
    void validateDictTypeNameUnique(Long id, String name) {
        if (StrUtil.isBlank(name)) {
            throw invalidParamException("字典名称不能为空");
        }
        // 枚举覆盖首次同步前的标准名。数据库再按实际排序规则校验重音等价名，只读取是否占用。
        if (catalog.hasStandardName(name) || dictTypeMapper.existsByName(name, id, false)
                || TenantUtils.execute(TenantUtils.GLOBAL_TENANT_ID,
                        () -> dictTypeMapper.existsByName(name, null, true))) {
            throw exception(DICT_TYPE_NAME_DUPLICATE);
        }
    }

    /**
     * 校验字典类型是否唯一。
     *
     * @param id 编号
     * @param type 类型
     * @since 1.0.0
     */
    @VisibleForTesting
    void validateDictTypeUnique(Long id, String type) {
        catalog.requireDynamic(type);
        DictTypeDO dictType = dictTypeMapper.selectByType(type);
        if (dictType == null) {
            return;
        }
        // 如果 id 为空，说明不用比较是否为相同 id 的字典类型
        if (id == null) {
            throw exception(DICT_TYPE_TYPE_DUPLICATE);
        }
        if (!dictType.getDictTypeId().equals(id)) {
            throw exception(DICT_TYPE_TYPE_DUPLICATE);
        }
    }

    /**
     * 校验字典类型是否存在。
     *
     * @param id 编号
     * @return 允许维护的动态字典类型
     * @since 1.0.0
     */
    @VisibleForTesting
    DictTypeDO validateDictTypeExists(Long id) {
        if (id == null) {
            throw exception(DICT_TYPE_NOT_EXISTS);
        }
        DictTypeDO dictType = dictTypeMapper.selectById(id);
        if (dictType == null) {
            throw exception(DICT_TYPE_NOT_EXISTS);
        }
        catalog.requireDynamic(dictType.getType());
        return dictType;
    }

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    public DictTypeDO lockDynamicType(String type) {
        catalog.requireDynamic(type);
        // 先普通读定位主键，避免按类型索引加锁时与删除的主键锁形成反向等待。
        DictTypeDO current = dictTypeMapper.selectByType(type);
        return current == null ? null : lockTypeById(current.getDictTypeId());
    }

    /**
     * 新增字典项和删除类型统一按主键锁定，锁定前已删除的类型返回空。
     *
     * @param id 当前租户内的类型编号
     * @return 获取行锁后的类型记录
     * @since 1.0.0
     */
    private DictTypeDO lockTypeById(Long id) {
        return dictTypeMapper.selectOneForUpdate(DictTypeDO::getDictTypeId, id);
    }

}

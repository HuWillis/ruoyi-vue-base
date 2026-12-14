package com.ruoyi.system.social.controller.admin;

import com.ruoyi.common.enums.UserTypeEnum;
import com.ruoyi.common.model.CommonResult;
import com.ruoyi.common.model.PageResult;
import com.ruoyi.common.util.object.BeanUtils;
import com.ruoyi.system.social.api.dto.SocialUserBindReqDTO;
import com.ruoyi.system.social.model.vo.user.SocialUserBindReqVO;
import com.ruoyi.system.social.model.vo.user.SocialUserPageReqVO;
import com.ruoyi.system.social.model.vo.user.SocialUserRespVO;
import com.ruoyi.system.social.model.vo.user.SocialUserUnbindReqVO;
import com.ruoyi.system.social.model.entity.SocialUserDO;
import com.ruoyi.system.social.service.SocialUserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

import static com.ruoyi.common.model.CommonResult.success;
import static com.ruoyi.common.util.collection.CollectionUtils.convertList;
import static com.ruoyi.framework.security.core.util.SecurityFrameworkUtils.getLoginUserId;

/**
 * 管理端社交用户接口。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Tag(name = "管理后台 - 社交用户")
@RestController("socialUserController")
@RequestMapping("/system/social-user")
@Validated
public class AdminSocialUserController {

    /**
     * 第三方用户服务。
     *
     * @since 1.0.0
     */
    @Resource
    private SocialUserService socialUserService;

    /**
     * 社交绑定，使用 code 授权码。
     *
     * @param reqVO 请求参数
     * @return 满足判断条件时为 true，否则为 false
     * @since 1.0.0
     */
    @PostMapping("/bind")
    @Operation(summary = "社交绑定，使用 code 授权码")
    public CommonResult<Boolean> socialBind(@RequestBody @Valid SocialUserBindReqVO reqVO) {
        socialUserService.bindSocialUser(new SocialUserBindReqDTO().setSocialType(reqVO.getType())
                        .setCode(reqVO.getCode()).setState(reqVO.getState())
                        .setUserId(getLoginUserId()).setUserType(UserTypeEnum.ADMIN.getValue()));
        return CommonResult.success(true);
    }

    /**
     * 取消社交绑定。
     *
     * @param reqVO 管理端取消社交绑定
     * @return 满足判断条件时为 true，否则为 false
     * @since 1.0.0
     */
    @DeleteMapping("/unbind")
    @Operation(summary = "取消社交绑定")
    public CommonResult<Boolean> socialUnbind(@RequestBody SocialUserUnbindReqVO reqVO) {
        socialUserService.unbindSocialUser(getLoginUserId(), UserTypeEnum.ADMIN.getValue(), reqVO.getType(), reqVO.getOpenid());
        return CommonResult.success(true);
    }

    /**
     * 获取绑定社交用户列表。
     *
     * @return 管理端社交用户列表
     * @since 1.0.0
     */
    @GetMapping("/get-bind-list")
    @Operation(summary = "获得绑定社交用户列表")
    public CommonResult<List<SocialUserRespVO>> getBindSocialUserList() {
        List<SocialUserDO> list = socialUserService.getSocialUserList(getLoginUserId(), UserTypeEnum.ADMIN.getValue());
        return success(convertList(list, socialUser -> new SocialUserRespVO() // 返回精简信息
                .setId(socialUser.getSocialUserId()).setType(socialUser.getType()).setOpenid(socialUser.getOpenid())
                .setNickname(socialUser.getNickname()).setAvatar(socialUser.getAvatar())));
    }

    // ==================== 社交用户 CRUD ====================

    /**
     * 获取社交用户。
     *
     * @param id 编号
     * @return 社交用户
     * @since 1.0.0
     */
    @GetMapping("/get")
    @Operation(summary = "获得社交用户")
    @Parameter(name = "id", description = "编号", required = true, example = "1024")
    @PreAuthorize("@ss.hasPermission('system:social-user:query')")
    public CommonResult<SocialUserRespVO> getSocialUser(@RequestParam("id") Long id) {
        SocialUserDO socialUser = socialUserService.getSocialUser(id);
        return success(BeanUtils.toBean(socialUser, SocialUserRespVO.class));
    }

    /**
     * 获取社交用户分页。
     *
     * @param pageVO 管理端社交用户分页
     * @return 当前页记录及满足条件的总记录数
     * @since 1.0.0
     */
    @GetMapping("/page")
    @Operation(summary = "获得社交用户分页")
    @PreAuthorize("@ss.hasPermission('system:social-user:query')")
    public CommonResult<PageResult<SocialUserRespVO>> getSocialUserPage(@Valid SocialUserPageReqVO pageVO) {
        PageResult<SocialUserDO> pageResult = socialUserService.getSocialUserPage(pageVO);
        return success(BeanUtils.toBean(pageResult, SocialUserRespVO.class));
    }

}

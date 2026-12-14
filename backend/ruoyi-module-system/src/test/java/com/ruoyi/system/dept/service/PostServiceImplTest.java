package com.ruoyi.system.dept.service;

import com.ruoyi.common.enums.CommonStatusEnum;
import com.ruoyi.common.model.PageResult;
import com.ruoyi.common.util.collection.ArrayUtils;
import com.ruoyi.framework.test.core.ut.BaseDbUnitTest;
import com.ruoyi.system.dept.model.vo.post.PostPageReqVO;
import com.ruoyi.system.dept.model.vo.post.PostSaveReqVO;
import com.ruoyi.system.dept.model.entity.PostDO;
import com.ruoyi.system.dept.mapper.PostMapper;
import org.junit.jupiter.api.Test;
import org.springframework.context.annotation.Import;

import jakarta.annotation.Resource;
import java.util.Arrays;
import java.util.List;
import java.util.function.Consumer;

import static cn.hutool.core.util.RandomUtil.randomEle;
import static com.ruoyi.common.util.object.ObjectUtils.cloneIgnoreId;
import static com.ruoyi.framework.test.core.util.AssertUtils.assertPojoEquals;
import static com.ruoyi.framework.test.core.util.AssertUtils.assertServiceException;
import static com.ruoyi.framework.test.core.util.RandomUtils.*;
import static com.ruoyi.system.common.constants.ErrorCodeConstants.*;
import static java.util.Collections.singletonList;
import static org.junit.jupiter.api.Assertions.*;

/**
 * {@link PostServiceImpl} 的单元测试类
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Import(PostServiceImpl.class)
public class PostServiceImplTest extends BaseDbUnitTest {

    /**
     * 岗位服务。
     *
     * @since 1.0.0
     */
    @Resource
    private PostServiceImpl postService;

    /**
     * 岗位数据访问接口。
     *
     * @since 1.0.0
     */
    @Resource
    private PostMapper postMapper;

    /**
     * 验证 createPost 正常输入时的处理结果。
     *
     * @since 1.0.0
     */
    @Test
    public void testCreatePost_success() {
        PostSaveReqVO reqVO = randomPojo(PostSaveReqVO.class,
                o -> o.setStatus(randomEle(CommonStatusEnum.values()).getStatus()))
                .setId(null); // 防止 id 被设置
        Long postId = postService.createPost(reqVO);

        assertNotNull(postId);
        PostDO post = postMapper.selectById(postId);
        assertPojoEquals(reqVO, post, "id");
    }

    /**
     * 验证 updatePost 正常输入时的处理结果。
     *
     * @since 1.0.0
     */
    @Test
    public void testUpdatePost_success() {
        PostDO postDO = randomPostDO();
        postMapper.insert(postDO);// @Sql: 先插入出一条存在的数据
        PostSaveReqVO reqVO = randomPojo(PostSaveReqVO.class, o -> {
            // 设置更新的 ID
            o.setId(postDO.getPostId());
            o.setStatus(randomEle(CommonStatusEnum.values()).getStatus());
        });

        postService.updatePost(reqVO);
        PostDO post = postMapper.selectById(reqVO.getId());
        assertPojoEquals(reqVO, post);
    }

    /**
     * 验证 deletePost 正常输入时的处理结果。
     *
     * @since 1.0.0
     */
    @Test
    public void testDeletePost_success() {
        PostDO postDO = randomPostDO();
        postMapper.insert(postDO);
        Long id = postDO.getPostId();

        postService.deletePost(id);
        assertNull(postMapper.selectById(id));
    }

    /**
     * 验证 deletePost 在 notFoundForDelete 场景下的处理行为。
     *
     * @since 1.0.0
     */
    @Test
    public void testValidatePost_notFoundForDelete() {
        Long id = randomLongId();

        assertServiceException(() -> postService.deletePost(id), POST_NOT_FOUND);
    }

    /**
     * 验证 insert 在 nameDuplicateForCreate 场景下的处理行为。
     *
     * @since 1.0.0
     */
    @Test
    public void testValidatePost_nameDuplicateForCreate() {
        PostDO postDO = randomPostDO();
        postMapper.insert(postDO);// @Sql: 先插入出一条存在的数据
        PostSaveReqVO reqVO = randomPojo(PostSaveReqVO.class,
            // 模拟 name 重复
            o -> o.setName(postDO.getName()));
        assertServiceException(() -> postService.createPost(reqVO), POST_NAME_DUPLICATE);
    }

    /**
     * 验证 insert 在 codeDuplicateForUpdate 场景下的处理行为。
     *
     * @since 1.0.0
     */
    @Test
    public void testValidatePost_codeDuplicateForUpdate() {
        PostDO postDO = randomPostDO();
        postMapper.insert(postDO);
        // mock 数据：稍后模拟重复它的 code
        PostDO codePostDO = randomPostDO();
        postMapper.insert(codePostDO);
        PostSaveReqVO reqVO = randomPojo(PostSaveReqVO.class, o -> {
            // 设置更新的 ID
            o.setId(postDO.getPostId());
            // 模拟 code 重复
            o.setCode(codePostDO.getCode());
        });

        assertServiceException(() -> postService.updatePost(reqVO), POST_CODE_DUPLICATE);
    }

    /**
     * 逐项核对 getPostPage 处理后的对象属性。
     *
     * @since 1.0.0
     */
    @Test
    public void testGetPostPage() {
        PostDO postDO = randomPojo(PostDO.class, o -> {
            o.setName("码仔");
            o.setStatus(CommonStatusEnum.ENABLE.getStatus());
        });
        postMapper.insert(postDO);
        // 测试 name 不匹配
        postMapper.insert(cloneIgnoreId(postDO, o -> o.setName("程序员")));
        // 测试 status 不匹配
        postMapper.insert(cloneIgnoreId(postDO, o -> o.setStatus(CommonStatusEnum.DISABLE.getStatus())));
        PostPageReqVO reqVO = new PostPageReqVO();
        reqVO.setName("码");
        reqVO.setStatus(CommonStatusEnum.ENABLE.getStatus());

        PageResult<PostDO> pageResult = postService.getPostPage(reqVO);
        assertEquals(1, pageResult.getTotal());
        assertEquals(1, pageResult.getList().size());
        assertPojoEquals(postDO, pageResult.getList().get(0));
    }

    /**
     * 逐项核对 getPostList 处理后的对象属性。
     *
     * @since 1.0.0
     */
    @Test
    public void testGetPostList() {
        PostDO postDO01 = randomPojo(PostDO.class);
        postMapper.insert(postDO01);
        // 测试 id 不匹配
        PostDO postDO02 = randomPojo(PostDO.class);
        postMapper.insert(postDO02);
        List<Long> ids = singletonList(postDO01.getPostId());

        List<PostDO> list = postService.getPostList(ids);
        assertEquals(1, list.size());
        assertPojoEquals(postDO01, list.get(0));
    }

    /**
     * 逐项核对 getPostList 在 idsAndStatus 场景下处理后的对象属性。
     *
     * @since 1.0.0
     */
    @Test
    public void testGetPostList_idsAndStatus() {
        PostDO postDO01 = randomPojo(PostDO.class, o -> o.setStatus(CommonStatusEnum.ENABLE.getStatus()));
        postMapper.insert(postDO01);
        // 测试 status 不匹配
        PostDO postDO02 = randomPojo(PostDO.class, o -> o.setStatus(CommonStatusEnum.DISABLE.getStatus()));
        postMapper.insert(postDO02);
        List<Long> ids = Arrays.asList(postDO01.getPostId(), postDO02.getPostId());

        List<PostDO> list = postService.getPostList(ids, singletonList(CommonStatusEnum.ENABLE.getStatus()));
        assertEquals(1, list.size());
        assertPojoEquals(postDO01, list.get(0));
    }

    /**
     * 逐项核对 getPost 处理后的对象属性。
     *
     * @since 1.0.0
     */
    @Test
    public void testGetPost() {
        PostDO dbPostDO = randomPostDO();
        postMapper.insert(dbPostDO);
        Long id = dbPostDO.getPostId();
        PostDO post = postService.getPost(id);
        assertNotNull(post);
        assertPojoEquals(dbPostDO, post);
    }

    /**
     * 验证 validatePostList 正常输入时的处理结果。
     *
     * @since 1.0.0
     */
    @Test
    public void testValidatePostList_success() {
        PostDO postDO = randomPostDO().setStatus(CommonStatusEnum.ENABLE.getStatus());
        postMapper.insert(postDO);
        List<Long> ids = singletonList(postDO.getPostId());

        // 调用，无需断言
        postService.validatePostList(ids);
    }

    /**
     * 验证 validatePostList 在 notFound 场景下的处理行为。
     *
     * @since 1.0.0
     */
    @Test
    public void testValidatePostList_notFound() {
        List<Long> ids = singletonList(randomLongId());

        assertServiceException(() -> postService.validatePostList(ids), POST_NOT_FOUND);
    }

    /**
     * 验证 validatePostList 在 notEnable 场景下的处理行为。
     *
     * @since 1.0.0
     */
    @Test
    public void testValidatePostList_notEnable() {
        PostDO postDO = randomPostDO().setStatus(CommonStatusEnum.DISABLE.getStatus());
        postMapper.insert(postDO);
        List<Long> ids = singletonList(postDO.getPostId());

        assertServiceException(() -> postService.validatePostList(ids), POST_NOT_ENABLE,
                postDO.getName());
    }

    /**
     * 为测试构造岗位数据对象。
     *
     * @param consumers 消费者集合
     * @return 岗位表
     * @since 1.0.0
     */
    @SafeVarargs
    private static PostDO randomPostDO(Consumer<PostDO>... consumers) {
        Consumer<PostDO> consumer = (o) -> {
            o.setStatus(randomCommonStatus()); // 保证 status 的范围
        };
        return randomPojo(PostDO.class, ArrayUtils.append(consumer, consumers));
    }

}

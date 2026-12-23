package com.ruoyi.infra.codegen.service.inner;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableSet;
import com.ruoyi.framework.dict.spi.DictDataCommonApi;
import com.ruoyi.framework.dict.spi.DictDataValidator;
import com.ruoyi.framework.dict.spi.dto.DictDataRespDTO;
import com.ruoyi.common.exception.ServiceException;
import com.ruoyi.common.model.PageResult;
import com.ruoyi.common.util.json.JsonUtils;
import com.ruoyi.common.util.json.databind.NumberSerializer;
import com.ruoyi.framework.dict.core.DictFrameworkUtils;
import com.ruoyi.framework.excel.core.util.ExcelUtils;
import com.ruoyi.framework.mybatis.core.handler.DefaultDBFieldHandler;
import com.ruoyi.framework.mybatis.core.mapper.BaseMapperX;
import com.ruoyi.infra.codegen.model.entity.CodegenColumnDO;
import com.ruoyi.infra.codegen.model.entity.CodegenTableDO;
import com.ruoyi.infra.codegen.model.enums.CodegenFrontTypeEnum;
import com.ruoyi.infra.codegen.model.enums.CodegenSceneEnum;
import com.ruoyi.infra.codegen.model.enums.CodegenTemplateTypeEnum;
import com.ruoyi.infra.codegen.model.enums.CodegenVOTypeEnum;
import com.baomidou.mybatisplus.annotation.DbType;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.core.MybatisConfiguration;
import com.baomidou.mybatisplus.core.MybatisSqlSessionFactoryBuilder;
import com.baomidou.mybatisplus.core.config.GlobalConfig;
import com.baomidou.mybatisplus.core.toolkit.GlobalConfigUtils;
import com.baomidou.mybatisplus.extension.handlers.JacksonTypeHandler;
import com.baomidou.mybatisplus.extension.plugins.MybatisPlusInterceptor;
import com.baomidou.mybatisplus.extension.plugins.inner.PaginationInnerInterceptor;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.module.SimpleModule;
import org.apache.fesod.sheet.FesodSheet;
import org.apache.ibatis.datasource.unpooled.UnpooledDataSource;
import org.apache.ibatis.mapping.Environment;
import org.apache.ibatis.session.SqlSession;
import org.apache.ibatis.session.SqlSessionFactory;
import org.apache.ibatis.transaction.jdbc.JdbcTransactionFactory;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.ss.usermodel.WorkbookFactory;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.util.StringUtils;

import javax.sql.DataSource;
import javax.tools.Diagnostic;
import javax.tools.DiagnosticCollector;
import javax.tools.JavaCompiler;
import javax.tools.JavaFileObject;
import javax.tools.StandardJavaFileManager;
import javax.tools.ToolProvider;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.net.URI;
import java.net.URL;
import java.net.URLClassLoader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.jar.Attributes;
import java.util.jar.JarFile;
import java.util.jar.Manifest;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyCollection;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.springframework.test.util.ReflectionTestUtils.setField;

/**
 * {@link CodegenEngine} 的集合（多选 checkbox）字段测试
 * <p>
 * 集合字段使用 JSON 数组存储：javaType 保留元素类型，生成 List&lt;T&gt;，通过 JacksonTypeHandler 转换。包括：
 * 1. 后端、前端：断言生成的代码
 * 2. 运行时：将真实生成的 DO、Mapper、VO 代码动态编译，基于 H2 + MyBatis Plus 验证 JSON 数组的保存、读取、更新、查询，
 * 以及基于真实 Excel 文件的导入、导出
 *
 * @author HuWillis
 * @since 1.0.0
 */
public class CodegenEngineCollectionTest extends CodegenEngineAbstractTest {

    /**
     * 生成的Java源码根目录。
     *
     * @since 1.0.0
     */
    private static final String JAVA_SOURCE_ROOT = "/src/main/java/";

    /**
     * 验证按功能分包时各端生成的源码均可编译。
     *
     * @param scene 发送场景
     * @throws IOException 读写数据失败时抛出
     * @since 1.0.0
     */
    @ParameterizedTest
    @EnumSource(CodegenSceneEnum.class)
    void featureLayoutGeneratesCompilableSourcesForEachChannel(CodegenSceneEnum scene) throws IOException {
        // Use bpm to also verify the workflow Java namespace while preserving the Maven/API name.
        CodegenTableDO table = getTable("student").setModuleName("bpm").setBusinessName("sample")
                .setScene(scene.getScene()).setFrontType(CodegenFrontTypeEnum.VUE3_ELEMENT_PLUS.getType())
                .setTemplateType(CodegenTemplateTypeEnum.ONE.getType());
        Map<String, String> result = codegenEngine.execute(DbType.MYSQL, table, getColumnList("student"),
                Collections.emptyList(), Collections.emptyList());
        String root = "ruoyi-module-bpm/src/main/java/com/ruoyi/workflow/";
        assertTrue(result.containsKey(root + "sample/controller/" + scene.getBasePackage() + "/"
                + (scene == CodegenSceneEnum.ADMIN ? "Admin" : "App") + "InfraStudentController.java"));
        Map<String, String> sources = result.entrySet().stream()
                .filter(entry -> entry.getKey().contains(JAVA_SOURCE_ROOT) && entry.getKey().endsWith(".java"))
                .filter(entry -> !entry.getKey().endsWith("_手动操作.java"))
                .collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue));
        // The generator intentionally asks developers to assign error codes. Supply one only in this fixture.
        String errors = result.get(root + "common/constants/ErrorCodeConstants_手动操作.java")
                .replace("TODO 补充编号", "1000000001");
        sources.put(root + "common/constants/ErrorCodeConstants.java", "package com.ruoyi.workflow.common.constants;\n"
                + "import com.ruoyi.common.exception.ErrorCode;\npublic interface ErrorCodeConstants {\n"
                + errors + "\n}");
        sources.values().forEach(source -> assertFalse(source.contains("com.ruoyi.module.")));
        compile(sources);
    }

    /**
     * 超过 JavaScript 安全整数范围的 Long，序列化为字符串。
     *
     * @since 1.0.0
     */
    private static final long BIG_LONG = 9007199254740993L;

    /**
     * 测试文件所在的临时目录。
     *
     * @since 1.0.0
     */
    @TempDir
    Path tempDir;

    // ==================== 后端 ====================

    /**
     * 验证 execute 在 backend_vo 场景下的处理行为。
     *
     * @since 1.0.0
     */
    @Test
    public void testExecute_backend_vo() {
        CodegenTableDO table = getTable("student").setFrontType(CodegenFrontTypeEnum.VUE3_ELEMENT_PLUS.getType())
                .setTemplateType(CodegenTemplateTypeEnum.ONE.getType());
        List<CodegenColumnDO> columns = buildCollectionColumns(getColumnList("student"));

        Map<String, String> result = codegenEngine.execute(DbType.MYSQL, table, columns, null, null);
        assertNoUnresolvedReference(result);
        exportResult(result, "backend_vo");

        // 断言：DO 开启 autoResultMap，集合字段使用 JacksonTypeHandler + List<T>
        String doContent = findFile(result, "/InfraStudentDO.java");
        assertTrue(doContent.contains("import com.baomidou.mybatisplus.extension.handlers.JacksonTypeHandler;"));
        assertTrue(doContent.contains("@TableName(value = \"infra_student\", autoResultMap = true)"));
        assertTrue(doContent.contains("@TableField(typeHandler = JacksonTypeHandler.class)\n    private List<String> tags;"));
        assertTrue(doContent.contains("private List<Integer> levels;"));
        assertTrue(doContent.contains("private List<Long> refIds;"));
        assertTrue(doContent.contains("private List<Long> scores;"));
        assertTrue(doContent.contains("private Integer sex;"));
        // 断言：SaveReqVO 必填集合使用 @NotEmpty；仅展示的集合字段不在表单中
        String saveReqVO = findFile(result, "/InfraStudentSaveReqVO.java");
        assertTrue(saveReqVO.contains("@NotEmpty(message = \"标签不能为空\")\n    private List<String> tags;"));
        assertFalse(saveReqVO.contains("等级不能为空"));
        assertFalse(saveReqVO.contains("scores"));
        // 断言：RespVO 的 Excel 转换器：设置字典使用 MultiDictConvert；未设置字典使用 JsonConvert（仅导出）
        String respVO = findFile(result, "/InfraStudentRespVO.java");
        assertTrue(respVO.contains("@ExcelProperty(value = \"标签\", converter = MultiDictConvert.class)\n"
                + "    @DictFormat(\"system_user_sex\")"));
        assertTrue(respVO.contains("@ExcelProperty(value = \"分数\", converter = JsonConvert.class)\n"
                + "    private List<Long> scores;"));
        // 断言：PageReqVO 的筛选值为单个元素
        String pageReqVO = findFile(result, "/InfraStudentPageReqVO.java");
        assertTrue(pageReqVO.contains("private String tags;"));
        assertTrue(pageReqVO.contains("private Long refIds;"));
        // 断言：Mapper 的查询条件：= 为包含该元素；!= 为空或不包含该元素
        String mapper = findFile(result, "/InfraStudentMapper.java");
        assertTrue(mapper.contains(
                "                .and(ObjectUtil.isNotEmpty(reqVO.getTags()), InfraStudentCollectionQuery.jsonArrayContains(InfraStudentDO::getTags, reqVO.getTags()))\n"
                + "                .and(ObjectUtil.isNotEmpty(reqVO.getLevels()), InfraStudentCollectionQuery.jsonArrayContains(InfraStudentDO::getLevels, reqVO.getLevels()))\n"
                + "                .and(ObjectUtil.isNotEmpty(reqVO.getRefIds()), w -> w.isNull(InfraStudentDO::getRefIds)\n"
                + "                        .or().not(InfraStudentCollectionQuery.jsonArrayContains(InfraStudentDO::getRefIds, reqVO.getRefIds())))\n"
                + "                .orderByDesc(InfraStudentDO::getId));"), mapper);
        assertTrue(mapper.contains("final class InfraStudentCollectionQuery {"));
        assertTrue(mapper.contains("static Consumer<LambdaQueryWrapper<InfraStudentDO>> jsonArrayContains(\n"
                + "            SFunction<InfraStudentDO, ?> column, Object value) {"));
        assertTrue(mapper.contains(".likeIfPresent(InfraStudentDO::getName, reqVO.getName())"));
        // 断言：H2 建表使用 varchar
        String h2 = findFile(result, "sql/h2.sql");
        assertTrue(h2.contains("\"tags\" varchar NOT NULL,"));
        assertTrue(h2.contains("\"ref_ids\" varchar,"));
    }

    /**
     * 验证 execute 在 backend_do 场景下的成立条件。
     *
     * @since 1.0.0
     */
    @Test
    public void testExecute_backend_do() {
        // 准备参数：DO 模式
        codegenProperties.setVoType(CodegenVOTypeEnum.DO.getType());
        codegenEngine.initGlobalBindingMap();
        CodegenTableDO table = getTable("student").setFrontType(CodegenFrontTypeEnum.VUE3_ELEMENT_PLUS.getType())
                .setTemplateType(CodegenTemplateTypeEnum.ONE.getType());
        List<CodegenColumnDO> columns = buildCollectionColumns(getColumnList("student"));

        Map<String, String> result = codegenEngine.execute(DbType.MYSQL, table, columns, null, null);
        assertNoUnresolvedReference(result);
        exportResult(result, "backend_do");

        // 断言：DO 同时承担 VO 的 Excel 注解
        String doContent = findFile(result, "/InfraStudentDO.java");
        assertTrue(doContent.contains("@ExcelProperty(value = \"标签\", converter = MultiDictConvert.class)\n"
                + "    @DictFormat(\"system_user_sex\")\n"
                + "    @TableField(typeHandler = JacksonTypeHandler.class)\n"
                + "    private List<String> tags;"));
        assertTrue(doContent.contains("@ExcelProperty(value = \"分数\", converter = JsonConvert.class)\n"
                + "    @TableField(typeHandler = JacksonTypeHandler.class)\n"
                + "    private List<Long> scores;"));
    }

    /** 编译包含日期和金额的导入行及对应服务，确保模板能直接使用。 */
    @Test
    void compileImportServiceWithDateAndAmount() throws Exception {
        codegenProperties.setImportEnable(true);
        codegenEngine.initGlobalBindingMap();
        CodegenTableDO table = getTable("student").setFrontType(CodegenFrontTypeEnum.VUE3_ELEMENT_PLUS.getType())
                .setTemplateType(CodegenTemplateTypeEnum.ONE.getType());
        List<CodegenColumnDO> columns = getColumnList("student");
        columns.stream().filter(column -> "memo".equals(column.getJavaField())).findFirst()
                .orElseThrow(AssertionError::new).setJavaType("BigDecimal");
        Map<String, String> sources = filterJavaSources(codegenEngine.execute(DbType.MYSQL, table, columns, null, null));
        compile(sources);
    }

    /**
     * 验证启用导入时生成的集合字段与 Excel 转换器匹配。
     *
     * @since 1.0.0
     */
    @Test
    public void testExecute_backend_importEnable() {
        codegenProperties.setImportEnable(true);
        codegenEngine.initGlobalBindingMap();
        CodegenTableDO table = getTable("student").setFrontType(CodegenFrontTypeEnum.VUE3_ELEMENT_PLUS.getType())
                .setTemplateType(CodegenTemplateTypeEnum.ONE.getType());
        List<CodegenColumnDO> columns = buildCollectionColumns(getColumnList("student"));

        Map<String, String> result = codegenEngine.execute(DbType.MYSQL, table, columns, null, null);
        assertNoUnresolvedReference(result);
        exportResult(result, "backend_import");

        // 断言：设置字典的集合字段，使用 MultiDictConvert 双向转换
        String importVO = findFile(result, "/InfraStudentImportExcelVO.java");
        assertTrue(importVO.contains("import com.ruoyi.framework.excel.core.convert.MultiDictConvert;"));
        assertTrue(importVO.contains("@ExcelProperty(value = \"标签\", converter = MultiDictConvert.class)"));
        assertTrue(importVO.contains("private List<String> tags;"));
        assertTrue(importVO.contains("private List<Long> refIds;"));
        assertFalse(importVO.contains("scores"));
    }

    /**
     * 验证 execute 在 backend_subTable 场景下的处理行为。
     *
     * @param templateType 模版类型
     * @since 1.0.0
     */
    @ParameterizedTest
    @EnumSource(value = CodegenTemplateTypeEnum.class, names = {"MASTER_NORMAL", "MASTER_ERP", "MASTER_INNER"})
    public void testExecute_backend_subTable(CodegenTemplateTypeEnum templateType) {
        // 调用：主表无集合字段，子表有集合字段
        Map<String, String> result = generateSubTable(CodegenFrontTypeEnum.VUE3_VBEN5_ANTD_GENERAL, templateType);

        // 断言：主表、子表分别判断 autoResultMap
        String studentDO = findFile(result, "/InfraStudentDO.java");
        assertTrue(studentDO.contains("@TableName(\"infra_student\")"));
        assertFalse(studentDO.contains("JacksonTypeHandler"));
        String contactDO = findFile(result, "/InfraStudentContactDO.java");
        assertTrue(contactDO.contains("@TableName(value = \"infra_student_contact\", autoResultMap = true)"));
        assertTrue(contactDO.contains("@TableField(typeHandler = JacksonTypeHandler.class)\n    private List<String> tags;"));
        assertTrue(contactDO.contains("@TableField(typeHandler = JacksonTypeHandler.class)\n    private List<Long> refIds;"));
        String teacherDO = findFile(result, "/InfraStudentTeacherDO.java");
        assertTrue(teacherDO.contains("@TableName(value = \"infra_student_teacher\", autoResultMap = true)"));
        assertTrue(teacherDO.contains("@TableField(typeHandler = JacksonTypeHandler.class)\n    private List<Integer> levels;"));
    }

    /**
     * 一对一子表按主键沿用历史值，仅关联同一主表不足以证明是同一条记录。
     *
     * @throws Exception 生成源码编译或反射调用失败
     * @since 1.0.0
     */
    @Test
    void checkSingleChildDictionaryHistory() throws Exception {
        Map<String, String> sources = filterJavaSources(generateSubTable(
                CodegenFrontTypeEnum.VUE3_ELEMENT_PLUS, CodegenTemplateTypeEnum.MASTER_NORMAL));
        runWithClassLoader(compile(sources), loader -> {
            Class<?> serviceClass = loader.loadClass(findClassName(sources, "/InfraStudentServiceImpl.java"));
            Class<?> teacherClass = loader.loadClass(findClassName(sources, "/InfraStudentTeacherDO.java"));
            Class<?> mapperClass = loader.loadClass(findClassName(sources, "/InfraStudentTeacherMapper.java"));
            Object service = newInstance(serviceClass);
            Object stored = newInstance(teacherClass);
            set(stored, "id", 10L);
            set(stored, "studentId", 5L);
            set(stored, "levels", Collections.singletonList(1));
            Object mapper = mock(mapperClass);
            mapperClass.getMethod("selectByStudentId", Long.class).invoke(doReturn(stored).when(mapper), 5L);
            setField(service, "studentTeacherMapper", mapper);
            DictDataValidator validator = mock(DictDataValidator.class);
            doThrow(new IllegalArgumentException("等级已停用")).when(validator)
                    .validateDictDataList(eq("system_user_sex"), anyCollection());
            setField(service, "dictDataValidator", validator);

            Class<?> studentClass = loader.loadClass(findClassName(sources, "/InfraStudentDO.java"));
            Class<?> studentMapperClass = loader.loadClass(findClassName(sources, "/InfraStudentMapper.java"));
            Object studentMapper = mock(studentMapperClass);
            Object student = newInstance(studentClass);
            set(student, "id", 5L);
            studentMapperClass.getMethod("selectById", java.io.Serializable.class)
                    .invoke(doReturn(student).when(studentMapper), 5L);
            setField(service, "studentMapper", studentMapper);
            setField(service, "studentContactMapper",
                    mock(loader.loadClass(findClassName(sources, "/InfraStudentContactMapper.java"))));
            Class<?> saveClass = loader.loadClass(findClassName(sources, "/InfraStudentSaveReqVO.java"));
            Method update = serviceClass.getMethod("updateStudent", saveClass);
            Object request = newInstance(saveClass);
            set(request, "id", 5L);
            set(request, "studentContacts", Collections.emptyList());
            Object submitted = newInstance(teacherClass);
            set(submitted, "id", 10L);
            set(submitted, "levels", Collections.singletonList(1));
            set(request, "studentTeacher", submitted);
            update.invoke(service, request);
            for (Long id : Arrays.asList(11L, null)) {
                set(submitted, "id", id);
                InvocationTargetException failure = assertThrows(InvocationTargetException.class,
                        () -> update.invoke(service, request));
                assertInstanceOf(IllegalArgumentException.class, failure.getCause());
            }
        });
    }

    /** 关联列配置字典时，一对一和一对多在新增、编辑时均按最终写入的主表编号校验。 */
    @Test
    void validateAssignedJoinValuesBeforeInsertAndUpdate() throws Exception {
        Map<String, String> sources = filterJavaSources(generateSubTable(
                CodegenFrontTypeEnum.VUE3_ELEMENT_PLUS, CodegenTemplateTypeEnum.MASTER_NORMAL, true));
        runWithClassLoader(compile(sources), loader -> {
            Class<?> serviceClass = loader.loadClass(findClassName(sources, "/InfraStudentServiceImpl.java"));
            Class<?> studentClass = loader.loadClass(findClassName(sources, "/InfraStudentDO.java"));
            Class<?> mapperClass = loader.loadClass(findClassName(sources, "/InfraStudentMapper.java"));
            Class<?> saveClass = loader.loadClass(findClassName(sources, "/InfraStudentSaveReqVO.java"));
            Class<?> teacherClass = loader.loadClass(findClassName(sources, "/InfraStudentTeacherDO.java"));
            Class<?> contactClass = loader.loadClass(findClassName(sources, "/InfraStudentContactDO.java"));
            Object service = newInstance(serviceClass);
            Object mapper = mock(mapperClass);
            Object student = newInstance(studentClass);
            set(student, "id", 5L);
            mapperClass.getMethod("selectById", java.io.Serializable.class).invoke(doReturn(student).when(mapper), 5L);
            setField(service, "studentMapper", mapper);
            setField(service, "studentTeacherMapper",
                    mock(loader.loadClass(findClassName(sources, "/InfraStudentTeacherMapper.java"))));
            setField(service, "studentContactMapper",
                    mock(loader.loadClass(findClassName(sources, "/InfraStudentContactMapper.java"))));
            DictDataValidator validator = mock(DictDataValidator.class);
            setField(service, "dictDataValidator", validator);
            for (String method : Arrays.asList("createStudent", "updateStudent")) {
                Object request = newInstance(saveClass);
                set(request, "id", 5L);
                Object teacher = newInstance(teacherClass);
                Object contact = newInstance(contactClass);
                set(teacher, "studentId", 99L);
                set(request, "studentTeacher", teacher);
                set(request, "studentContacts", Collections.singletonList(contact));
                serviceClass.getMethod(method, saveClass).invoke(service, request);
                verify(validator).validateDictDataList("teacher_student", Collections.singleton("5"));
                verify(validator).validateDictDataList("contact_student", Collections.singleton("5"));
                org.mockito.Mockito.verifyNoMoreInteractions(validator);
                org.mockito.Mockito.clearInvocations(validator);
            }
        });
    }

    // ==================== 前端 ====================

    /**
     * 验证 execute 在 frontend_one 场景下的成立条件。
     *
     * @param frontType 前端模板类型
     * @since 1.0.0
     */
    @ParameterizedTest
    @EnumSource(value = CodegenFrontTypeEnum.class, names = {"VUE3_VBEN2_ANTD_SCHEMA"}, mode = EnumSource.Mode.EXCLUDE)
    public void testExecute_frontend_one(CodegenFrontTypeEnum frontType) {
        CodegenTableDO table = getTable("student").setFrontType(frontType.getType())
                .setTemplateType(CodegenTemplateTypeEnum.ONE.getType());
        List<CodegenColumnDO> columns = buildCollectionColumns(getColumnList("student"));

        Map<String, String> result = codegenEngine.execute(DbType.MYSQL, table, columns, null, null);
        assertNoUnresolvedReference(result);
        exportResult(result, "one_" + frontType.name());

        // 断言：回显时 null 归一化为空数组；Long 集合使用字符串，避免精度丢失
        switch (frontType) {
            case VUE2_ELEMENT_UI: {
                String form = findFile(result, "/StudentForm.vue");
                assertTrue(form.contains("res.data.tags = res.data.tags || [];"));
                break;
            }
            case VUE3_ELEMENT_PLUS: {
                String api = findFile(result, "/index.ts");
                assertTrue(api.contains(": string[]; // 标签"));
                assertTrue(api.contains(": number[]; // 等级"));
                assertTrue(api.contains(": (number | string)[]; // 关联编号"));
                String form = findFile(result, "/StudentForm.vue");
                // 注意：tags 是最后一个必填规则，末尾逗号会被 prettyCode 去除
                assertTrue(form.contains("tags: [{ required: true, type: 'array', message: '标签不能为空', trigger: 'change' }]"));
                assertTrue(form.contains("if (formData.value.tags !== undefined) formData.value.tags = formData.value.tags ?? []"));
                assertTrue(form.contains("formData.value.refIds = (formData.value.refIds ?? []).map(String)"));
                assertTrue(form.contains("import DictSelect from '@/components/DictSelect/index.vue'"));
                assertTrue(form.contains("select-type=\"checkbox\""));
                assertTrue(form.contains("getStrDictOptions('system_user_sex', true)"));
                assertTrue(form.contains("getIntDictOptions('system_user_sex', true, 'Integer')"));
                assertTrue(form.contains("getLongDictOptions('system_user_sex', true)"));
                break;
            }
            case VUE3_VBEN5_ANTD_SCHEMA:
            case VUE3_VBEN5_ANTDV_NEXT_SCHEMA:
            case VUE3_VBEN5_EP_SCHEMA: {
                String data = findFile(result, "/data.ts");
                assertTrue(data.contains("defaultValue: [],"));
                assertTrue(data.contains("getDictLabel(DICT_TYPE.SYSTEM_USER_SEX, value)"));
                assertTrue(data.contains("getDictOptions(DICT_TYPE.SYSTEM_USER_SEX, 'string')"));
                String form = findFile(result, "/modules/form.vue");
                assertTrue(form.contains("tags ??= []"));
                assertTrue(form.contains("formData.value.refIds = (formData.value.refIds ?? []).map(String);"));
                break;
            }
            case VUE3_VBEN5_ANTD_GENERAL:
            case VUE3_VBEN5_ANTDV_NEXT_GENERAL:
            case VUE3_VBEN5_EP_GENERAL: {
                String form = findFile(result, "/modules/form.vue");
                assertTrue(form.contains("type: 'array'"));
                assertTrue(form.contains("formData.value.tags ??= [];"));
                assertTrue(form.contains("formData.value.refIds = (formData.value.refIds ?? []).map(String);"));
                String index = findFile(result, "/demo/index.vue");
                assertTrue(index.contains("v-for=\"item in row.tags || []\""));
                break;
            }
            case VUE3_ADMIN_UNIAPP_WOT: {
                String form = findFile(result, "/form/index.vue");
                assertTrue(form.contains("<wd-checkbox-group v-model=\"formData.tags\">"));
                assertTrue(form.contains("  tags: [],"));
                assertTrue(form.contains("formData.value.tags ??= []"));
                assertTrue(form.contains("formData.value.refIds = (formData.value.refIds ?? []).map(String)"));
                String detail = findFile(result, "/detail/index.vue");
                assertTrue(detail.contains("formData?.scores?.join('、') || '-'"));
                break;
            }
            default:
                fail("未覆盖的前端类型：" + frontType);
        }
    }

    /**
     * 验证 execute 在 frontend_masterNormal 场景下的成立条件。
     *
     * @param frontType 前端模板类型
     * @since 1.0.0
     */
    @ParameterizedTest
    @EnumSource(value = CodegenFrontTypeEnum.class, names = {"VUE3_VBEN2_ANTD_SCHEMA"}, mode = EnumSource.Mode.EXCLUDE)
    public void testExecute_frontend_masterNormal(CodegenFrontTypeEnum frontType) {
        Map<String, String> result = generateSubTable(frontType, CodegenTemplateTypeEnum.MASTER_NORMAL);
        exportResult(result, "master_normal_" + frontType.name());

        // 断言：子表数据回显时，null 归一化为空数组；Long 集合转换为字符串
        switch (frontType) {
            case VUE2_ELEMENT_UI: {
                String contactForm = findFile(result, "/components/StudentContactForm.vue");
                assertTrue(contactForm.contains("row.tags = row.tags || [];"));
                break;
            }
            case VUE3_ELEMENT_PLUS: {
                String contactForm = findFile(result, "/components/StudentContactForm.vue");
                assertTrue(contactForm.contains("row.tags = row.tags ?? []"));
                assertTrue(contactForm.contains("row.refIds = (row.refIds ?? []).map(String)"));
                String teacherForm = findFile(result, "/components/StudentTeacherForm.vue");
                assertTrue(teacherForm.contains("formData.value.levels = formData.value.levels ?? []"));
                break;
            }
            case VUE3_VBEN5_ANTD_GENERAL:
            case VUE3_VBEN5_ANTDV_NEXT_GENERAL:
            case VUE3_VBEN5_EP_GENERAL:
            case VUE3_VBEN5_ANTD_SCHEMA:
            case VUE3_VBEN5_ANTDV_NEXT_SCHEMA:
            case VUE3_VBEN5_EP_SCHEMA: {
                String contactForm = findFile(result, "/student-contact-form.vue");
                assertTrue(contactForm.contains("row.tags ??= [];"));
                assertTrue(contactForm.contains("row.refIds = (row.refIds ?? []).map(String);"));
                String teacherForm = findFile(result, "/student-teacher-form.vue");
                assertTrue(teacherForm.contains("levels ??= [];"));
                break;
            }
            case VUE3_ADMIN_UNIAPP_WOT: {
                String form = findFile(result, "/demo/form/index.vue");
                assertTrue(form.contains("<wd-checkbox-group v-model=\"item.tags\">"));
                assertTrue(form.contains("item.tags ??= []"));
                assertTrue(form.contains("item.refIds = (item.refIds ?? []).map(String)"));
                assertTrue(form.contains("(Array.isArray(value) && value.length === 0)"));
                String detail = findFile(result, "/demo/detail/index.vue");
                assertTrue(detail.contains("标签：<dict-tag :type=\"DICT_TYPE.SYSTEM_USER_SEX\" :value=\"item.tags\" />"));
                break;
            }
            default:
                fail("未覆盖的前端类型：" + frontType);
        }
    }

    /**
     * 验证 execute 在 frontend_masterErpAndInner 场景下的成立条件。
     *
     * @param frontType 前端模板类型
     * @since 1.0.0
     */
    @ParameterizedTest
    @EnumSource(value = CodegenFrontTypeEnum.class, names = {"VUE3_VBEN2_ANTD_SCHEMA"}, mode = EnumSource.Mode.EXCLUDE)
    public void testExecute_frontend_masterErpAndInner(CodegenFrontTypeEnum frontType) {
        // 调用：ERP 模式，子表独立表单
        Map<String, String> erpResult = generateSubTable(frontType, CodegenTemplateTypeEnum.MASTER_ERP);
        exportResult(erpResult, "master_erp_" + frontType.name());
        if (frontType == CodegenFrontTypeEnum.VUE3_ADMIN_UNIAPP_WOT) {
            String contactForm = findFile(erpResult, "/student-contact/form/index.vue");
            assertTrue(contactForm.contains("<wd-checkbox-group v-model=\"formData.tags\">"));
            assertTrue(contactForm.contains("formData.value.tags ??= []"));
        } else if (frontType.name().startsWith("VUE3_VBEN5")) {
            String contactForm = findFile(erpResult, "/student-contact-form.vue");
            assertTrue(contactForm.contains("tags ??= []"));
        }

        // 调用：内嵌模式，仅校验可以正常渲染
        exportResult(generateSubTable(frontType, CodegenTemplateTypeEnum.MASTER_INNER), "master_inner_" + frontType.name());
    }

    // ==================== 运行时：H2 ====================

    /**
     * 验证 execute 在 runtime_h2 场景下的处理行为。
     *
     * @param voType 代码生成的 VO 类型枚举
     * @throws Exception 测试执行或环境初始化失败时抛出
     * @since 1.0.0
     */
    @ParameterizedTest
    @EnumSource(CodegenVOTypeEnum.class)
    public void testExecute_runtime_h2(CodegenVOTypeEnum voType) throws Exception {
        codegenProperties.setVoType(voType.getType()).setImportEnable(true);
        codegenEngine.initGlobalBindingMap();
        CodegenTableDO table = new CodegenTableDO().setCodegenTableId(1L).setScene(CodegenSceneEnum.ADMIN.getScene())
                .setTableName("infra_codegen_collection").setTableComment("代码生成集合字段测试表")
                .setModuleName("infra").setBusinessName("collectiontest")
                .setClassName("InfraCodegenCollection").setClassComment("集合字段测试").setAuthor("芋道源码")
                .setFrontType(CodegenFrontTypeEnum.VUE3_VBEN5_ANTD_GENERAL.getType())
                .setTemplateType(CodegenTemplateTypeEnum.ONE.getType());

        // 调用：生成代码，并编译 DO、Mapper、VO
        Map<String, String> result = codegenEngine.execute(DbType.MYSQL, table, buildRuntimeColumns(), null, null);
        Map<String, String> sources = filterJavaSources(result);
        Path classesDir = compile(sources);
        String h2Sql = findFile(result, "sql/h2.sql");

        runWithClassLoader(classesDir, classLoader -> {
            Class<?> doClass = classLoader.loadClass(findClassName(sources, "/InfraCodegenCollectionDO.java"));
            Class<?> mapperClass = classLoader.loadClass(findClassName(sources, "/InfraCodegenCollectionMapper.java"));
            Class<?> pageReqVOClass = classLoader.loadClass(findClassName(sources, "/InfraCodegenCollectionPageReqVO.java"));
            Class<?> saveClass = voType == CodegenVOTypeEnum.VO
                    ? classLoader.loadClass(findClassName(sources, "/InfraCodegenCollectionSaveReqVO.java")) : doClass;
            assertSaveReqVOJson(saveClass);
            if (voType == CodegenVOTypeEnum.VO) {
                assertNotNull(saveClass.getDeclaredField("tags").getAnnotation(jakarta.validation.constraints.NotEmpty.class));
            }
            Class<?> importExcelVOClass = classLoader.loadClass(findClassName(sources, "/InfraCodegenCollectionImportExcelVO.java"));
            assertNotNull(importExcelVOClass.getDeclaredField("tags").getAnnotation(jakarta.validation.constraints.NotEmpty.class));
            if (voType == CodegenVOTypeEnum.VO) {
                // 详情要回填未勾选列表的多选值，列表和导出仍然不能包含该列。
                Class<?> response = classLoader.loadClass(findClassName(sources, "/InfraCodegenCollectionRespVO.java"));
                assertThrows(NoSuchFieldException.class, () -> response.getDeclaredField("levels"));
                Class<?> detail = classLoader.loadClass(response.getName() + "$Detail");
                Object entity = newInstance(doClass);
                set(entity, "levels", Collections.singletonList(2));
                assertEquals(Collections.singletonList(2),
                        get(com.ruoyi.common.util.object.BeanUtils.toBean(entity, detail), "levels"));
                assertTrue(findFile(result, "Controller.java").contains("InfraCodegenCollectionRespVO.Detail.class"));
            }
            // 断言：数据库的保存、读取、查询、更新
            DataSource dataSource = createDataSource(voType.name().toLowerCase(), h2Sql);
            try (SqlSession sqlSession = createSqlSessionFactory(dataSource, mapperClass).openSession(true)) {
                @SuppressWarnings("unchecked")
                BaseMapperX<Object> mapper = (BaseMapperX<Object>) sqlSession.getMapper(mapperClass);
                assertCrudAndQuery(mapper, doClass, mapperClass.getMethod("selectPage", pageReqVOClass),
                        pageReqVOClass, dataSource);
                Class<?> service = classLoader.loadClass(findClassName(sources, "/InfraCodegenCollectionServiceImpl.java"));
                assertServiceWrites(service, saveClass, mapper);
                try (ValidatorFactory factory = Validation.buildDefaultValidatorFactory()) {
                    assertImportWrites(service, importExcelVOClass, mapper, factory.getValidator(), dataSource);
                }
            }
            // 断言：基于真实 Excel 文件的导入、导出
            Class<?> exportClass = voType == CodegenVOTypeEnum.VO
                    ? classLoader.loadClass(findClassName(sources, "/InfraCodegenCollectionRespVO.java")) : doClass;
            runWithDictData(() -> assertExcel(importExcelVOClass, exportClass));
        });
    }

    /**
     * 断言：JSON 数组的保存、读取，Mapper 生成的“包含该元素”“不包含该元素”查询，以及更新。
     *
     * @param mapper 数据访问接口
     * @param doClass 数据对象类
     * @param selectPage 选择分页
     * @param pageReqVOClass 分页请求参数类
     * @param dataSource 数据源
     * @throws Exception 测试执行或环境初始化失败时抛出
     * @since 1.0.0
     */
    private void assertCrudAndQuery(BaseMapperX<Object> mapper, Class<?> doClass, Method selectPage,
                                    Class<?> pageReqVOClass, DataSource dataSource) throws Exception {
        Object a = newDO(doClass, "a", ImmutableList.of("1", "2"), ImmutableList.of(1, 12), ImmutableList.of(1L, BIG_LONG));
        Object b = newDO(doClass, "b", Collections.singletonList("2"), Collections.emptyList(), null);
        Object c = newDO(doClass, "c", Collections.singletonList("12"), null, Collections.singletonList(2L));
        mapper.insert(a);
        mapper.insert(b);
        mapper.insert(c);
        Long idA = (Long) get(a, "id");
        Long idB = (Long) get(b, "id");

        // 断言：数据库存储为 JSON 数组字符串；null 存储为 NULL，[] 存储为 "[]"
        assertEquals("[\"1\",\"2\"]", selectRaw(dataSource, idA, "tags"));
        assertEquals("[1,\"" + BIG_LONG + "\"]", selectRaw(dataSource, idA, "ref_ids"));
        assertEquals("[]", selectRaw(dataSource, idB, "levels"));
        assertNull(selectRaw(dataSource, idB, "ref_ids"));
        // 断言：读取时转换为 List，元素类型正确，超过 JavaScript 安全整数的 Long 不丢失精度
        Object dbA = mapper.selectById(idA);
        assertEquals(ImmutableList.of("1", "2"), get(dbA, "tags"));
        assertEquals(ImmutableList.of(1, 12), get(dbA, "levels"));
        assertEquals(ImmutableList.of(1L, BIG_LONG), get(dbA, "refIds"));
        assertEquals(Collections.emptyList(), get(mapper.selectById(idB), "levels"));

        // 断言：= 包含该元素，按元素边界匹配，"1" 不会匹配 "12"
        assertEquals(Collections.singleton("a"), selectNames(mapper, selectPage, pageReqVOClass, "tags", "1"));
        assertEquals(ImmutableSet.of("a", "b"), selectNames(mapper, selectPage, pageReqVOClass, "tags", "2"));
        assertEquals(Collections.singleton("c"), selectNames(mapper, selectPage, pageReqVOClass, "tags", "12"));
        assertEquals(Collections.singleton("a"), selectNames(mapper, selectPage, pageReqVOClass, "levels", 12));
        // 断言：!= 为空，或不包含该元素
        assertEquals(ImmutableSet.of("b", "c"), selectNames(mapper, selectPage, pageReqVOClass, "refIds", BIG_LONG));
        assertEquals(ImmutableSet.of("a", "b"), selectNames(mapper, selectPage, pageReqVOClass, "refIds", 2L));
        // 断言：未传筛选值时不过滤
        assertEquals(ImmutableSet.of("a", "b", "c"), selectNames(mapper, selectPage, pageReqVOClass, null, null));

        // 更新：清空为 []；null 不覆盖（MyBatis Plus 默认 NOT_NULL 更新策略）
        Object updateA = newInstance(doClass);
        set(updateA, "id", idA);
        set(updateA, "levels", Collections.emptyList());
        mapper.updateById(updateA);
        assertEquals("[]", selectRaw(dataSource, idA, "levels"));
        assertEquals("[1,\"" + BIG_LONG + "\"]", selectRaw(dataSource, idA, "ref_ids"));
    }

    /**
     * 断言：SaveReqVO 按 JSON 数组反序列化为对应元素类型的 List；必填集合使用 @NotEmpty。
     *
     * @param saveReqVOClass 保存请求参数类
     * @throws Exception 测试执行或环境初始化失败时抛出
     * @since 1.0.0
     */
    private static void assertSaveReqVOJson(Class<?> saveReqVOClass) throws Exception {
        Object reqVO = JsonUtils.parseObject("{\"name\":\"a\",\"tags\":[\"1\"],\"levels\":[1,2],\"refIds\":[\""
                + BIG_LONG + "\",3],\"region\":\"" + BIG_LONG + "\"}", saveReqVOClass);
        assertNotNull(reqVO);
        assertEquals(Collections.singletonList("1"), get(reqVO, "tags"));
        assertEquals(ImmutableList.of(1, 2), get(reqVO, "levels"));
        assertEquals(ImmutableList.of(BIG_LONG, 3L), get(reqVO, "refIds"));
        assertEquals(BIG_LONG, get(reqVO, "region"));
        for (String input : Arrays.asList("\"001\"", "\"-0\"", "1.9", "2147483648", "true", "null")) {
            assertThrows(JsonProcessingException.class, () -> JsonUtils.getObjectMapper()
                    .readValue("{\"levels\":[" + input + "]}", saveReqVOClass), input);
        }
        Object limits = JsonUtils.getObjectMapper().readValue(
                "{\"levels\":[\"-2147483648\",2147483647]}", saveReqVOClass);
        assertEquals(Arrays.asList(Integer.MIN_VALUE, Integer.MAX_VALUE), get(limits, "levels"));
        for (String input : Arrays.asList("\"001\"", "\"-0\"", "1.5", "\"9223372036854775808\"")) {
            assertThrows(JsonProcessingException.class, () -> JsonUtils.getObjectMapper()
                    .readValue("{\"refIds\":[" + input + "]}", saveReqVOClass), input);
            assertThrows(JsonProcessingException.class, () -> JsonUtils.getObjectMapper()
                    .readValue("{\"region\":" + input + "}", saveReqVOClass), input);
        }
    }

    /**
     * 断言：Excel 导入、导出。
     * <p>
     * 1. 设置字典：MultiDictConvert，Excel 中为“、”分隔的字典标签，导入后元素的值、类型不变
     * 2. 未设置字典：JsonConvert 导出 JSON 数组
     *
     * @param importExcelVOClass 导入表格的行对象类型
     * @param exportClass 导出类
     * @throws Exception 测试执行或环境初始化失败时抛出
     * @since 1.0.0
     */
    private static void assertExcel(Class<?> importExcelVOClass, Class<?> exportClass) throws Exception {
        // 导入：写入真实的 Excel 文件后，按照项目的导入方式读取
        Object row = newInstance(importExcelVOClass);
        set(row, "name", "a");
        set(row, "tags", ImmutableList.of("1", "2"));
        set(row, "levels", Collections.singletonList(2));
        set(row, "refIds", ImmutableList.of(1L, BIG_LONG));
        byte[] excel = writeExcel(importExcelVOClass, Collections.singletonList(row));
        assertEquals("【编码=1】男、【编码=2】女", readExcelRows(excel).get(0).get("标签"));
        List<?> list = ExcelUtils.read(new MockMultipartFile("file", "import.xlsx", null, excel), importExcelVOClass);
        assertEquals(1, list.size());
        assertEquals(ImmutableList.of("1", "2"), get(list.get(0), "tags"));
        assertEquals(Collections.singletonList(2), get(list.get(0), "levels"));
        assertEquals(ImmutableList.of(1L, BIG_LONG), get(list.get(0), "refIds"));

        // 导出
        Object export = newInstance(exportClass);
        set(export, "name", "a");
        set(export, "refIds", ImmutableList.of(BIG_LONG));
        set(export, "scores", ImmutableList.of(1L, BIG_LONG));
        Map<String, String> exportRow = readExcelRows(writeExcel(exportClass, Collections.singletonList(export))).get(0);
        assertEquals("大号", exportRow.get("关联编号"));
        assertEquals("[1,\"" + BIG_LONG + "\"]", exportRow.get("分数"));
    }

    /**
     * 查询名称列表。
     *
     * @param mapper 数据访问接口
     * @param selectPage 选择分页
     * @param pageReqVOClass 分页请求参数类
     * @param field 字段
     * @param value 值
     * @return 匹配记录集合
     * @throws Exception 测试执行或环境初始化失败时抛出
     * @since 1.0.0
     */
    @SuppressWarnings("unchecked")
    private static Set<String> selectNames(BaseMapperX<Object> mapper, Method selectPage, Class<?> pageReqVOClass,
                                           String field, Object value) throws Exception {
        Object reqVO = newInstance(pageReqVOClass);
        if (field != null) {
            set(reqVO, field, value);
        }
        PageResult<Object> pageResult = (PageResult<Object>) selectPage.invoke(mapper, reqVO);
        Set<String> names = new LinkedHashSet<>();
        for (Object item : pageResult.getList()) {
            names.add((String) get(item, "name"));
        }
        assertEquals(names.size(), pageResult.getTotal().intValue());
        return names;
    }

    /**
     * 通过生成的公开服务和真实 Mapper 执行新增与更新，隔离系统模块的字典查询。
     *
     * @param serviceClass 动态编译的服务实现
     * @param saveClass 保存入参类型
     * @param mapper 对应 H2 表的 Mapper
     * @throws Exception 反射调用或数据库操作失败
     * @since 1.0.0
     */
    private static void assertServiceWrites(Class<?> serviceClass, Class<?> saveClass, BaseMapperX<Object> mapper)
            throws Exception {
        Object service = newInstance(serviceClass);
        DictDataValidator validator = mock(DictDataValidator.class);
        setField(service, "codegenCollectionMapper", mapper);
        setField(service, "dictDataValidator", validator);
        Set<String> enabled = new LinkedHashSet<>(Arrays.asList("1", "2"));
        doAnswer(call -> {
            Collection<String> values = call.getArgument(1);
            if (!enabled.containsAll(values)) {
                throw new IllegalArgumentException("编码未启用");
            }
            return null;
        }).when(validator).validateDictDataList(eq("system_user_sex"), anyCollection());

        Method create = serviceClass.getMethod("createCodegenCollection", saveClass);
        Method update = serviceClass.getMethod("updateCodegenCollection", saveClass);
        Object request = newInstance(saveClass);
        set(request, "name", "generated");
        set(request, "tags", Collections.singletonList("1"));
        set(request, "levels", Collections.singletonList(999));
        InvocationTargetException unknown = assertThrows(InvocationTargetException.class, () -> create.invoke(service, request));
        assertInstanceOf(IllegalArgumentException.class, unknown.getCause());
        set(request, "levels", Collections.singletonList(1));
        Long id = (Long) create.invoke(service, request);
        enabled.remove("1");
        set(request, "id", id);
        set(request, "name", "modified");
        set(request, "levels", Arrays.asList(1, 2));
        update.invoke(service, request);
        assertEquals("modified", get(mapper.selectById(id), "name"));
        set(request, "levels", Arrays.asList(1, 1, 2));
        InvocationTargetException duplicate = assertThrows(InvocationTargetException.class, () -> update.invoke(service, request));
        assertInstanceOf(IllegalArgumentException.class, duplicate.getCause());
        assertEquals(Arrays.asList(1, 2), get(mapper.selectById(id), "levels"));
    }

    /** 同一批使用一个校验器，错误行不落库且不影响后续行。 */
    private static void assertImportWrites(Class<?> serviceClass, Class<?> rowClass, BaseMapperX<Object> mapper,
                                           Validator importValidator, DataSource dataSource) throws Exception {
        Object service = newInstance(serviceClass);
        setField(service, "importValidator", importValidator);
        DictDataValidator validator = mock(DictDataValidator.class);
        DictDataValidator batch = mock(DictDataValidator.class);
        doReturn(batch).when(validator).forImport();
        doAnswer(call -> {
            Collection<String> values = call.getArgument(1);
            if (!Arrays.asList("1", "2").containsAll(values)) {
                throw new ServiceException(400, "编码未启用");
            }
            return null;
        }).when(batch).validateDictDataList(eq("system_user_sex"), anyCollection());
        setField(service, "codegenCollectionMapper", mapper);
        setField(service, "dictDataValidator", validator);
        List<Object> rows = new ArrayList<>();
        for (String code : Arrays.asList("1", "9", "2")) {
            Object row = newInstance(rowClass);
            set(row, "name", "import-" + code);
            set(row, "tags", Collections.singletonList(code));
            rows.add(row);
        }
        Object result = serviceClass.getMethod("importCodegenCollectionList", List.class).invoke(service, rows);
        assertEquals(2, get(result, "successCount"), String.valueOf(get(result, "failureRows")));
        assertEquals(1, get(result, "failureCount"));
        assertEquals(Collections.singletonMap(2, "编码未启用"), get(result, "failureRows"));
        verify(validator).forImport();
        List<Object> stored = mapper.selectList(new QueryWrapper<>()
                .likeRight("name", "import-").orderByAsc("name"));
        assertEquals(2, stored.size());
        assertEquals("import-1", get(stored.get(0), "name"));
        assertEquals("import-2", get(stored.get(1), "name"));
        runWithDictData(() -> assertRequiredImportValues(service, rowClass, mapper));

        // 触发真实的数据库约束错误，验证错误明细不会回传 SQL 或行内容。
        try (Connection connection = dataSource.getConnection(); Statement statement = connection.createStatement()) {
            statement.execute("ALTER TABLE infra_codegen_collection ADD CONSTRAINT reject_row CHECK (name <> 'reject-row')");
        }
        set(rows.get(0), "name", "reject-row");
        Object failed = serviceClass.getMethod("importCodegenCollectionList", List.class)
                .invoke(service, rows.subList(0, 1));
        assertEquals(Collections.singletonMap(1, "导入失败，请联系管理员"), get(failed, "failureRows"));
    }

    /** 真实文件中的空格可能解析成 null 或空集合，两者都必须在写库前返回列名。 */
    private static void assertRequiredImportValues(Object service, Class<?> rowClass, BaseMapperX<Object> mapper)
            throws Exception {
        Object row = newInstance(rowClass);
        set(row, "name", "empty-required");
        set(row, "tags", Collections.singletonList("1"));
        byte[] template = writeExcel(rowClass, Arrays.asList(row, row, row));
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        try (Workbook workbook = WorkbookFactory.create(new ByteArrayInputStream(template))) {
            Sheet sheet = workbook.getSheetAt(0);
            int tags = -1;
            for (Cell cell : sheet.getRow(0)) {
                if ("标签".equals(cell.getStringCellValue())) {
                    tags = cell.getColumnIndex();
                }
            }
            assertTrue(tags >= 0);
            sheet.getRow(1).createCell(tags).setCellValue("   ");
            sheet.getRow(2).createCell(tags).setCellValue("\u3000");
            workbook.write(bytes);
        }
        List<?> rows = ExcelUtils.read(new MockMultipartFile("file", "blank.xlsx", null, bytes.toByteArray()), rowClass);
        assertEquals(3, rows.size());
        for (int index = 0; index < 2; index++) {
            Object tagsValue = get(rows.get(index), "tags");
            assertTrue(tagsValue == null || ((List<?>) tagsValue).isEmpty(), String.valueOf(tagsValue));
        }
        Object result = service.getClass().getMethod("importCodegenCollectionList", List.class).invoke(service, rows);
        assertEquals(1, get(result, "successCount"));
        assertEquals(2, get(result, "failureCount"));
        Map<?, ?> failures = (Map<?, ?>) get(result, "failureRows");
        assertEquals("标签不能为空", failures.get(1));
        assertEquals("标签不能为空", failures.get(2));
        List<Object> saved = mapper.selectList(new QueryWrapper<>().eq("name", "empty-required"));
        assertEquals(1, saved.size());
        assertEquals(Collections.singletonList("1"), get(saved.get(0), "tags"));
    }

    // ==================== 运行时：准备数据 ====================

    /**
     * 运行时的字段：
     * <p>
     * 1. tags：String + 字典，必填，“=” 查询
     * 2. levels：Integer + 字典，非必填，“=” 查询
     * 3. refIds：Long + 字典，非必填，“!=” 查询
     * 4. scores：Long，未设置字典，仅列表展示（以及 Excel 导出）
     *
     * @return 代码生成 column 字段定义列表
     * @since 1.0.0
     */
    private static List<CodegenColumnDO> buildRuntimeColumns() {
        List<CodegenColumnDO> columns = new ArrayList<>();
        columns.add(buildScalarColumn("id", "id", "Long", "input", "编号")
                .setPrimaryKey(true).setUpdateOperation(true).setListOperationResult(true));
        columns.add(buildScalarColumn("name", "name", "String", "input", "名字")
                .setNullable(false).setCreateOperation(true).setUpdateOperation(true)
                .setListOperation(true).setListOperationCondition("LIKE").setListOperationResult(true));
        columns.add(buildScalarColumn("region", "region", "Long", "select", "区域").setDictType("regions")
                .setCreateOperation(true).setUpdateOperation(true));
        columns.addAll(buildCollectionColumns(Collections.emptyList()));
        columns.stream().filter(column -> "levels".equals(column.getJavaField()))
                .forEach(column -> column.setListOperationResult(false));
        // BaseDO 的字段：不会生成到 DO 中，但需要生成到 H2 建表语句中
        columns.add(buildScalarColumn("creator", "creator", "String", "input", "创建者"));
        columns.add(buildScalarColumn("create_time", "createTime", "LocalDateTime", "datetime", "创建时间")
                .setListOperation(true).setListOperationCondition("BETWEEN").setListOperationResult(true));
        columns.add(buildScalarColumn("updater", "updater", "String", "input", "更新者"));
        columns.add(buildScalarColumn("update_time", "updateTime", "LocalDateTime", "datetime", "更新时间"));
        columns.add(buildScalarColumn("deleted", "deleted", "Boolean", "radio", "是否删除"));
        return columns;
    }

    /**
     * 构造单值列的生成配置。
     *
     * @param columnName 列名
     * @param javaField Java 属性名
     * @param javaType Java 属性类型
     * @param htmlType 显示类型
     * @param comment 备注内容
     * @return 代码生成 column 字段定义
     * @since 1.0.0
     */
    private static CodegenColumnDO buildScalarColumn(String columnName, String javaField, String javaType,
                                                     String htmlType, String comment) {
        return new CodegenColumnDO().setColumnName(columnName).setColumnComment(comment)
                .setJavaField(javaField).setJavaType(javaType).setHtmlType(htmlType).setDictType("")
                .setPrimaryKey(false).setNullable(true)
                .setCreateOperation(false).setUpdateOperation(false)
                .setListOperation(false).setListOperationResult(false);
    }

    /**
     * 创建用于测试的持久化对象。
     *
     * @param doClass 数据对象类
     * @param name 名称
     * @param tags 参与处理的元素集合
     * @param levels 参与处理的元素集合
     * @param refIds 引用编号集合
     * @return 新建的持久化对象
     * @throws Exception 测试执行或环境初始化失败时抛出
     * @since 1.0.0
     */
    private static Object newDO(Class<?> doClass, String name, List<String> tags, List<Integer> levels,
                                List<Long> refIds) throws Exception {
        Object object = newInstance(doClass);
        set(object, "name", name);
        set(object, "tags", tags);
        set(object, "levels", levels);
        set(object, "refIds", refIds);
        return object;
    }

    // ==================== 运行时：编译、数据库、Excel ====================

    /**
     * 编译生成的持久化对象、Mapper、请求响应对象和服务。
     *
     * @param result 处理结果
     * @return 匹配记录的键值映射
     * @since 1.0.0
     */
    private static Map<String, String> filterJavaSources(Map<String, String> result) {
        Map<String, String> sources = result.entrySet().stream()
                .filter(entry -> entry.getKey().endsWith(".java") && entry.getKey().contains(JAVA_SOURCE_ROOT))
                .filter(entry -> entry.getKey().contains("/model/entity/") || entry.getKey().contains("/mapper/")
                        || entry.getKey().contains("/vo/") || entry.getKey().contains("/service/"))
                .collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue, (a, b) -> a, LinkedHashMap::new));
        String errorPath = result.keySet().stream().filter(key -> key.endsWith("/ErrorCodeConstants_手动操作.java"))
                .findFirst().orElseThrow(AssertionError::new);
        sources.put(errorPath.replace("_手动操作", ""), "package com.ruoyi.infra.common.constants;\n"
                + "import com.ruoyi.common.exception.ErrorCode;\npublic interface ErrorCodeConstants {\n"
                + result.get(errorPath).replace("TODO 补充编号", "1000000001") + "\n}");
        return sources;
    }

    /**
     * 编译生成的源文件以验证其依赖和语法。
     *
     * @param sources 按键组织的映射数据
     * @return 编译输出
     * @throws IOException 读写数据失败时抛出
     * @since 1.0.0
     */
    private Path compile(Map<String, String> sources) throws IOException {
        JavaCompiler compiler = ToolProvider.getSystemJavaCompiler();
        assertNotNull(compiler, "需要使用 JDK（而不是 JRE）运行该单测");
        Path sourceDir = Files.createDirectories(tempDir.resolve("src"));
        Path classesDir = Files.createDirectories(tempDir.resolve("classes"));
        // 与项目根目录的 lombok.config 保持一致
        String lombokConfig = "config.stopBubbling = true\n"
                + "lombok.tostring.callsuper=CALL\nlombok.equalsandhashcode.callsuper=CALL\nlombok.accessors.chain=true\n";
        Files.write(sourceDir.resolve("lombok.config"), lombokConfig.getBytes(StandardCharsets.UTF_8));
        List<File> files = new ArrayList<>();
        for (Map.Entry<String, String> entry : sources.entrySet()) {
            Path file = sourceDir.resolve(StrUtil.subAfter(entry.getKey(), JAVA_SOURCE_ROOT, false));
            Files.createDirectories(file.getParent());
            Files.write(file, entry.getValue().getBytes(StandardCharsets.UTF_8));
            files.add(file.toFile());
        }
        String classpath = resolveClasspath();
        DiagnosticCollector<JavaFileObject> diagnostics = new DiagnosticCollector<>();
        try (StandardJavaFileManager fileManager = compiler.getStandardFileManager(diagnostics, null, StandardCharsets.UTF_8)) {
            List<String> options = Arrays.asList("--release", "8", "-encoding", "UTF-8", "-nowarn", "-parameters",
                    "-classpath", classpath, "-processorpath", classpath,
                    "-processor", "lombok.launch.AnnotationProcessorHider$AnnotationProcessor",
                    "-d", classesDir.toString());
            Boolean success = compiler.getTask(null, fileManager, diagnostics, options, null,
                    fileManager.getJavaFileObjectsFromFiles(files)).call();
            assertEquals(Boolean.TRUE, success, () -> "生成代码编译失败：\n" + diagnostics.getDiagnostics().stream()
                    .filter(diagnostic -> diagnostic.getKind() == Diagnostic.Kind.ERROR)
                    .map(Object::toString).collect(Collectors.joining("\n")));
        }
        return classesDir;
    }

    /**
     * 解析单测的 classpath。
     * <p>
     * Maven Surefire 可能使用 manifest-only jar 启动，所以需要展开 jar 中 Manifest 的 Class-Path
     *
     * @return 处理后的字符串
     * @since 1.0.0
     */
    private static String resolveClasspath() {
        String classpath = System.getProperty("surefire.test.class.path");
        if (StrUtil.isBlank(classpath)) {
            classpath = System.getProperty("java.class.path");
        }
        Set<String> entries = new LinkedHashSet<>();
        for (String entry : classpath.split(File.pathSeparator)) {
            addClasspathEntry(entries, entry);
        }
        return String.join(File.pathSeparator, entries);
    }

    /**
     * 将依赖路径加入生成代码的编译类路径。
     *
     * @param entries 键值对
     * @param entry 当前条目
     * @since 1.0.0
     */
    private static void addClasspathEntry(Set<String> entries, String entry) {
        if (StrUtil.isBlank(entry) || !entries.add(entry)) {
            return;
        }
        File file = new File(entry);
        if (!file.isFile() || !entry.endsWith(".jar")) {
            return;
        }
        try (JarFile jarFile = new JarFile(file)) {
            Manifest manifest = jarFile.getManifest();
            String manifestClasspath = manifest != null ? manifest.getMainAttributes().getValue(Attributes.Name.CLASS_PATH) : null;
            if (StrUtil.isBlank(manifestClasspath)) {
                return;
            }
            for (String item : manifestClasspath.trim().split("\\s+")) {
                URI uri = file.toURI().resolve(item);
                if ("file".equals(uri.getScheme())) {
                    addClasspathEntry(entries, new File(uri).getPath());
                }
            }
        } catch (IOException | IllegalArgumentException ignored) {
            // 忽略无法解析的 classpath 项
        }
    }

    /**
     * 使用编译后的类执行回调：模拟 RuoyiJacksonAutoConfiguration + RuoyiMybatisAutoConfiguration，。
     * <p>
     * Long 超过安全范围时序列化为字符串；执行结束后，还原 JsonUtils、JacksonTypeHandler 的 ObjectMapper
     *
     * @param classesDir 编译产物目录
     * @param callback 回调函数
     * @throws Exception 测试执行或环境初始化失败时抛出
     * @since 1.0.0
     */
    private static void runWithClassLoader(Path classesDir, RuntimeCallback callback) throws Exception {
        ObjectMapper oldJsonUtilsMapper = JsonUtils.getObjectMapper();
        ObjectMapper oldTypeHandlerMapper = JacksonTypeHandler.getObjectMapper();
        ClassLoader oldContextClassLoader = Thread.currentThread().getContextClassLoader();
        try (URLClassLoader classLoader = new URLClassLoader(new URL[]{classesDir.toUri().toURL()},
                CodegenEngineCollectionTest.class.getClassLoader())) {
            Thread.currentThread().setContextClassLoader(classLoader);
            ObjectMapper objectMapper = oldJsonUtilsMapper.copy().registerModule(new SimpleModule()
                    .addSerializer(Long.class, NumberSerializer.INSTANCE)
                    .addSerializer(Long.TYPE, NumberSerializer.INSTANCE));
            JsonUtils.init(objectMapper);
            JacksonTypeHandler.setObjectMapper(objectMapper);
            callback.run(classLoader);
        } finally {
            JsonUtils.init(oldJsonUtilsMapper);
            JacksonTypeHandler.setObjectMapper(oldTypeHandlerMapper);
            Thread.currentThread().setContextClassLoader(oldContextClassLoader);
        }
    }

    /**
     * 使用测试字典数据执行回调；执行结束后，还原 DictFrameworkUtils 的字典 API，并清空缓存。
     *
     * @param runnable 待执行任务
     * @throws Exception 测试执行或环境初始化失败时抛出
     * @since 1.0.0
     */
    private static void runWithDictData(ThrowingRunnable runnable) throws Exception {
        Field field = DictFrameworkUtils.class.getDeclaredField("dictDataApi");
        field.setAccessible(true);
        DictDataCommonApi oldDictDataApi = (DictDataCommonApi) field.get(null);
        List<DictDataRespDTO> dictDatas = ImmutableList.of(
                new DictDataRespDTO().setDictType("system_user_sex").setValue("1").setLabel("男").setStatus(0),
                new DictDataRespDTO().setDictType("system_user_sex").setValue("2").setLabel("女").setStatus(0),
                new DictDataRespDTO().setDictType("system_user_sex").setValue(String.valueOf(BIG_LONG)).setLabel("大号").setStatus(0));
        DictFrameworkUtils.init(dictType -> dictDatas);
        DictFrameworkUtils.clearCache();
        try {
            runnable.run();
        } finally {
            DictFrameworkUtils.init(oldDictDataApi);
            DictFrameworkUtils.clearCache();
        }
    }

    /**
     * 按照项目的导出方式（{@link ExcelUtils#write}），生成真实的 Excel 文件。
     *
     * @param head 表头信息
     * @param data 数据
     * @return 写入表格后的文件内容
     * @throws IOException 读写数据失败时抛出
     * @since 1.0.0
     */
    @SuppressWarnings("unchecked")
    private static byte[] writeExcel(Class<?> head, List<?> data) throws IOException {
        MockHttpServletResponse response = new MockHttpServletResponse();
        ExcelUtils.write(response, "codegen.xls", "数据", (Class<Object>) head, (List<Object>) data);
        return response.getContentAsByteArray();
    }

    /**
     * 读取 Excel 文件的单元格原文，按照表头转换为 Map。
     *
     * @param excel 输入元素数组
     * @return 匹配记录的键值映射
     * @since 1.0.0
     */
    private static List<Map<String, String>> readExcelRows(byte[] excel) {
        List<Map<Integer, String>> rows = FesodSheet.read(new ByteArrayInputStream(excel)).sheet()
                .headRowNumber(0).doReadSync();
        Map<Integer, String> head = rows.get(0);
        List<Map<String, String>> result = new ArrayList<>();
        for (Map<Integer, String> row : rows.subList(1, rows.size())) {
            Map<String, String> item = new HashMap<>();
            head.forEach((index, name) -> item.put(name, row.get(index)));
            result.add(item);
        }
        return result;
    }

    /**
     * 创建数据源。
     *
     * @param name 名称
     * @param sql SQL语句
     * @return 按配置创建的数据源
     * @throws Exception 测试执行或环境初始化失败时抛出
     * @since 1.0.0
     */
    private static DataSource createDataSource(String name, String sql) throws Exception {
        String url = "jdbc:h2:mem:codegen_collection_" + name
                + ";MODE=MYSQL;DATABASE_TO_UPPER=false;NON_KEYWORDS=value;DB_CLOSE_DELAY=-1";
        UnpooledDataSource dataSource = new UnpooledDataSource("org.h2.Driver", url, "sa", "");
        // 执行建表语句（去除注释行）
        String statements = Arrays.stream(sql.split("\n")).filter(line -> !line.trim().startsWith("--"))
                .collect(Collectors.joining("\n"));
        try (Connection connection = dataSource.getConnection(); Statement statement = connection.createStatement()) {
            for (String item : statements.split(";")) {
                if (StrUtil.isNotBlank(item)) {
                    statement.execute(item);
                }
            }
        }
        return dataSource;
    }

    /**
     * 创建SQL会话工厂。
     *
     * @param dataSource 数据源
     * @param mapperClass 数据访问接口类
     * @return 当前数据源的SQL会话工厂
     * @since 1.0.0
     */
    private static SqlSessionFactory createSqlSessionFactory(DataSource dataSource, Class<?> mapperClass) {
        MybatisConfiguration configuration = new MybatisConfiguration();
        configuration.setMapUnderscoreToCamelCase(true);
        configuration.setEnvironment(new Environment("codegen-collection-test", new JdbcTransactionFactory(), dataSource));
        // 与项目一致：MySQL 等数据库使用 AUTO 自增主键；BaseDO 字段自动填充
        GlobalConfig globalConfig = GlobalConfigUtils.defaults().setBanner(false)
                .setDbConfig(new GlobalConfig.DbConfig().setIdType(IdType.AUTO))
                .setMetaObjectHandler(new DefaultDBFieldHandler());
        GlobalConfigUtils.setGlobalConfig(configuration, globalConfig);
        MybatisPlusInterceptor interceptor = new MybatisPlusInterceptor();
        interceptor.addInnerInterceptor(new PaginationInnerInterceptor(DbType.H2));
        configuration.addInterceptor(interceptor);
        configuration.addMapper(mapperClass);
        return new MybatisSqlSessionFactoryBuilder().build(configuration);
    }

    /**
     * 读取未转换的数据库原始值。
     *
     * @param dataSource 数据源
     * @param id 编号
     * @param column 列名
     * @return 处理后的字符串
     * @throws Exception 测试执行或环境初始化失败时抛出
     * @since 1.0.0
     */
    private static String selectRaw(DataSource dataSource, Long id, String column) throws Exception {
        try (Connection connection = dataSource.getConnection();
             PreparedStatement statement = connection.prepareStatement(
                     "SELECT " + column + " FROM infra_codegen_collection WHERE id = ?")) {
            statement.setLong(1, id);
            try (ResultSet resultSet = statement.executeQuery()) {
                assertTrue(resultSet.next());
                return resultSet.getString(1);
            }
        }
    }

    /**
     * 供 CodegenEngineCollectionTest 验证运行时回调行为的测试类型。
     *
     * @author HuWillis
     * @since 1.0.0
     */
    @FunctionalInterface
    private interface RuntimeCallback {

        /**
         * 运行测试回调。
         *
         * @param classLoader 类型加载器
         * @throws Exception 测试执行或环境初始化失败时抛出
         * @since 1.0.0
         */
        void run(ClassLoader classLoader) throws Exception;

    }

    /**
     * 供 CodegenEngineCollectionTest 验证ThrowingRunnable行为的测试类型。
     *
     * @author HuWillis
     * @since 1.0.0
     */
    @FunctionalInterface
    private interface ThrowingRunnable {

        /**
         * 运行测试回调。
         *
         * @throws Exception 测试执行或环境初始化失败时抛出
         * @since 1.0.0
         */
        void run() throws Exception;

    }

    // ==================== 运行时：反射工具 ====================

    /**
     * 查找类名。
     *
     * @param sources 按键组织的映射数据
     * @param suffix 后缀
     * @return 类名
     * @since 1.0.0
     */
    private static String findClassName(Map<String, String> sources, String suffix) {
        String path = sources.keySet().stream().filter(key -> key.endsWith(suffix)).findFirst()
                .orElseThrow(() -> new AssertionError("缺少生成文件：" + suffix));
        return StrUtil.removeSuffix(StrUtil.subAfter(path, JAVA_SOURCE_ROOT, false), ".java").replace('/', '.');
    }

    /**
     * 创建新的对象实例。
     *
     * @param clazz 目标类型
     * @return 创建的实例
     * @throws Exception 测试执行或环境初始化失败时抛出
     * @since 1.0.0
     */
    private static Object newInstance(Class<?> clazz) throws Exception {
        return clazz.getDeclaredConstructor().newInstance();
    }

    /**
     * 写入指定值。
     *
     * @param object 目标对象
     * @param field 字段
     * @param value 值
     * @throws Exception 测试执行或环境初始化失败时抛出
     * @since 1.0.0
     */
    private static void set(Object object, String field, Object value) throws Exception {
        String methodName = "set" + StrUtil.upperFirst(field);
        for (Method method : object.getClass().getMethods()) {
            if (method.getName().equals(methodName) && method.getParameterCount() == 1) {
                method.invoke(object, value);
                return;
            }
        }
        fail(object.getClass().getName() + " 缺少方法：" + methodName);
    }

    /**
     * 读取指定值。
     *
     * @param object 目标对象
     * @param field 字段
     * @return 指定值
     * @throws Exception 测试执行或环境初始化失败时抛出
     * @since 1.0.0
     */
    private static Object get(Object object, String field) throws Exception {
        return object.getClass().getMethod("get" + StrUtil.upperFirst(field)).invoke(object);
    }

    // ==================== 辅助方法 ====================

    /**
     * 生成主子表：主表（学生）无集合字段；子表（联系人，一对多）、子表（班主任，一对一）有集合字段。
     * <p>
     * 1. 联系人 tags：String + 字典，必填，“!=” 查询
     * 2. 联系人 refIds：Long + 字典，非必填，“=” 查询
     * 3. 班主任 levels：Integer + 字典，必填
     *
     * @param frontType 前端模板类型
     * @param templateType 模版类型
     * @return 匹配记录的键值映射
     * @since 1.0.0
     */
    private Map<String, String> generateSubTable(CodegenFrontTypeEnum frontType, CodegenTemplateTypeEnum templateType) {
        return generateSubTable(frontType, templateType, false);
    }

    /** 按需给两个关联列绑定不同的字典，以独立验证两种子表。 */
    private Map<String, String> generateSubTable(CodegenFrontTypeEnum frontType, CodegenTemplateTypeEnum templateType,
                                                  boolean bindJoinColumns) {
        CodegenTableDO table = getTable("student").setFrontType(frontType.getType())
                .setTemplateType(templateType.getType());
        CodegenTableDO contact = getTable("contact").setFrontType(frontType.getType())
                .setTemplateType(CodegenTemplateTypeEnum.SUB.getType()).setSubJoinColumnId(100L).setSubJoinMany(true);
        CodegenTableDO teacher = getTable("teacher").setFrontType(frontType.getType())
                .setTemplateType(CodegenTemplateTypeEnum.SUB.getType()).setSubJoinColumnId(200L).setSubJoinMany(false);
        List<CodegenColumnDO> contactColumns = getColumnList("contact");
        contactColumns.add(buildColumn("tags", "tags", "String", "system_user_sex", "标签", false)
                .setListOperation(true).setListOperationCondition("!="));
        contactColumns.add(buildColumn("ref_ids", "refIds", "Long", "system_user_sex", "关联编号", true)
                .setListOperation(true).setListOperationCondition("="));
        List<CodegenColumnDO> teacherColumns = getColumnList("teacher");
        if (bindJoinColumns) {
            contactColumns.stream().filter(c -> "studentId".equals(c.getJavaField())).findFirst()
                    .orElseThrow(AssertionError::new).setDictType("contact_student");
            teacherColumns.stream().filter(c -> "studentId".equals(c.getJavaField())).findFirst()
                    .orElseThrow(AssertionError::new).setDictType("teacher_student");
        }
        teacherColumns.add(buildColumn("levels", "levels", "Integer", "system_user_sex", "等级", false));
        Map<String, String> result = codegenEngine.execute(DbType.MYSQL, table, getColumnList("student"),
                ImmutableList.of(contact, teacher), ImmutableList.of(contactColumns, teacherColumns));
        assertNoUnresolvedReference(result);
        return result;
    }

    /**
     * 构建包含集合字段的字段列表：
     * <p>
     * 1. tags：String + 字典，必填，“=” 查询
     * 2. levels：Integer + 字典，非必填，“=” 查询
     * 3. refIds：Long + 字典，非必填，“!=” 查询
     * 4. scores：Long，未设置字典，仅列表展示（以及 Excel 导出）
     *
     * @param columns 列
     * @return 代码生成 column 字段定义列表
     * @since 1.0.0
     */
    private static List<CodegenColumnDO> buildCollectionColumns(List<CodegenColumnDO> columns) {
        List<CodegenColumnDO> result = new ArrayList<>(columns);
        result.add(buildColumn("tags", "tags", "String", "system_user_sex", "标签", false)
                .setListOperation(true).setListOperationCondition("="));
        result.add(buildColumn("levels", "levels", "Integer", "system_user_sex", "等级", true)
                .setListOperation(true).setListOperationCondition("="));
        result.add(buildColumn("ref_ids", "refIds", "Long", "system_user_sex", "关联编号", true)
                .setListOperation(true).setListOperationCondition("!="));
        result.add(buildColumn("scores", "scores", "Long", "", "分数", true)
                .setCreateOperation(false).setUpdateOperation(false));
        return result;
    }

    /**
     * 构建列名。
     *
     * @param columnName 列名
     * @param javaField Java 属性名
     * @param javaType Java 属性类型
     * @param dictType 字典类型
     * @param comment 备注内容
     * @param nullable 是否允许为空
     * @return 列名
     * @since 1.0.0
     */
    private static CodegenColumnDO buildColumn(String columnName, String javaField, String javaType, String dictType,
                                               String comment, boolean nullable) {
        return new CodegenColumnDO().setColumnName(columnName).setDataType("VARCHAR")
                .setJavaField(javaField).setJavaType(javaType).setDictType(dictType)
                .setColumnComment(comment).setHtmlType("checkbox").setNullable(nullable).setPrimaryKey(false)
                .setCreateOperation(true).setUpdateOperation(true)
                .setListOperation(false).setListOperationResult(true);
    }

    /**
     * 【调试 / 验收使用】导出真实生成结果。
     * <p>
     * 命令行加 {@code -Dcodegen.collectionOutput=/path/to/dir} 启用，供前端项目的类型检查等真实验证使用
     *
     * @param result 生成结果
     * @param name 导出目录名
     * @since 1.0.0
     */
    private void exportResult(Map<String, String> result, String name) {
        String outputPath = System.getProperty("codegen.collectionOutput");
        if (StringUtils.hasText(outputPath)) {
            writeResult(result, outputPath + "/" + name);
        }
    }

    /**
     * 断言生成结果中，没有未解析的 Velocity 变量（例如说模板中拼写错误的 $codegenHelper）
     *
     * @param result 处理结果
     * @since 1.0.0
     */
    private static void assertNoUnresolvedReference(Map<String, String> result) {
        result.forEach((path, content) -> {
            assertFalse(content.contains("codegenHelper"), path + "：存在未解析的 codegenHelper");
            assertFalse(content.contains("$dictMethod") || content.contains("$collectionDictMethod"),
                    path + "：存在未解析的字典方法");
            assertFalse(content.contains("$dictType") || content.contains("DICT_TYPE.null"),
                    path + "：存在未解析的字典类型");
        });
    }

    /**
     * 查找文件。
     *
     * @param result 处理结果
     * @param suffix 后缀
     * @return 文件
     * @since 1.0.0
     */
    private static String findFile(Map<String, String> result, String suffix) {
        return result.entrySet().stream().filter(entry -> entry.getKey().endsWith(suffix))
                .findFirst().orElseThrow(() -> new AssertionError("缺少生成文件：" + suffix)).getValue();
    }

}

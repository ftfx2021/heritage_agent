package org.example.springboot.ai.tools;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.example.springboot.entity.*;
import org.example.springboot.mapper.*;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * 非遗智能助手工具函数
 * 
 * 职责：定义AI可以调用的外部工具，用于查询非遗相关数据
 * 
 * @author system
 */
@Slf4j
@Component("heritageTools")
public class HeritageTools {

    @Resource
    private HeritageItemMapper heritageItemMapper;
    
    @Resource
    private InheritorMapper inheritorMapper;
    
    @Resource
    private ActivityMapper activityMapper;
    
    @Resource
    private CourseMapper courseMapper;

    @Resource
    private ShopProductMapper shopProductMapper;

    @Resource
    private NewsMapper newsMapper;

    @Resource
    private AcademicMapper academicMapper;

    @Resource
    private PolicyMapper policyMapper;

    @Resource
    private EncyclopediaMapper encyclopediaMapper;

    @Resource
    private OrganizationMapper organizationMapper;

    @Resource
    private UnescoRegistryMapper unescoRegistryMapper;

    @Resource
    private EcoProtectionAreaMapper ecoProtectionAreaMapper;

    @Resource
    private EcoDemoBaseMapper ecoDemoBaseMapper;

    // ==================== 非遗项目查询工具 ====================
    
    /**
     * 搜索非遗项目
     * 
     * @param keyword 搜索关键词
     * @return 非遗项目列表
     */
    @Tool(
        name = "searchHeritageItems",
        description = "搜索非遗项目（如苏绣、蜀绣、皮影戏、景德镇瓷器等），支持按名称模糊搜索。" +
                "当用户询问'有哪些非遗项目'、'XX非遗'、'查找XX'等问题时使用此工具。",
        returnDirect = false
    )
    public String searchHeritageItems(
        @ToolParam(description = "搜索关键词，如'刺绣'、'陶瓷'、'皮影'等") String keyword
    ) {
        try {
            log.info("AI工具调用: 搜索非遗项目, keyword={}", keyword);
            
            LambdaQueryWrapper<HeritageItem> wrapper = new LambdaQueryWrapper<>();
            wrapper.like(HeritageItem::getTitle, keyword)
                   .or().like(HeritageItem::getDescription, keyword)
                   .eq(HeritageItem::getStatus, 1)  // 只查询已审核的
                   .orderByDesc(HeritageItem::getCreateTime)
                   .last("LIMIT 10");  // 限制返回数量
            
            List<HeritageItem> items = heritageItemMapper.selectList(wrapper);
            
            if (items.isEmpty()) {
                return String.format("未找到包含'%s'的非遗项目，您可以尝试其他关键词。", keyword);
            }
            
            StringBuilder result = new StringBuilder(String.format("找到 %d 个相关非遗项目：\n\n", items.size()));
            for (HeritageItem item : items) {
                result.append(String.format("**%s**\n", item.getTitle()));
                result.append(String.format("- 类别：%s\n", item.getCategory()));
                result.append(String.format("- 地域：%s\n", item.getRegion()));
                if (item.getDescription() != null && !item.getDescription().isEmpty()) {
                    String desc = item.getDescription().length() > 100 
                        ? item.getDescription().substring(0, 100) + "..." 
                        : item.getDescription();
                    result.append(String.format("- 简介：%s\n", desc));
                }
                result.append("\n");
            }
            
            return result.toString();
            
        } catch (Exception e) {
            log.error("搜索非遗项目失败: {}", e.getMessage(), e);
            return "查询非遗项目时发生错误，请稍后重试。";
        }
    }

    /**
     * 按类别查询非遗项目
     * 
     * @param category 非遗类别关键词
     * @return 非遗项目列表
     */
    @Tool(
        name = "getHeritageItemsByCategory",
        description = "按类别查询非遗项目。支持按类别关键词搜索，如'手工艺'、'表演艺术'、'民俗'、'刺绣'、'陶瓷'等。" +
                "当用户询问'有哪些手工艺'、'刺绣类非遗'等问题时使用此工具。",
        returnDirect = false
    )
    public String getHeritageItemsByCategory(
        @ToolParam(description = "类别关键词，如'手工艺'、'刺绣'、'陶瓷'等") String category
    ) {
        try {
            log.info("AI工具调用: 按类别查询非遗项目, category={}", category);
            
            LambdaQueryWrapper<HeritageItem> wrapper = new LambdaQueryWrapper<>();
            wrapper.like(HeritageItem::getCategory, category)
                   .eq(HeritageItem::getStatus, 2)  // 只查询已发布的
                   .orderByDesc(HeritageItem::getCreateTime)
                   .last("LIMIT 10");
            
            List<HeritageItem> items = heritageItemMapper.selectList(wrapper);
            
            if (items.isEmpty()) {
                return String.format("暂无'%s'类别的非遗项目。", category);
            }
            
            StringBuilder result = new StringBuilder(String.format("**%s**类别的非遗项目：\n\n", category));
            for (HeritageItem item : items) {
                result.append(String.format("- **%s**（%s）\n", item.getTitle(), item.getRegion()));
            }
            
            return result.toString();
            
        } catch (Exception e) {
            log.error("按类别查询非遗项目失败: {}", e.getMessage(), e);
            return "查询非遗项目时发生错误，请稍后重试。";
        }
    }

    // ==================== 传承人查询工具 ====================
    
    /**
     * 搜索非遗传承人
     * 
     * @param keyword 搜索关键词
     * @return 传承人列表
     */
    @Tool(
        name = "searchInheritors",
        description = "搜索非遗传承人信息，支持按姓名、称号、地域搜索。" +
                "当用户询问'XX传承人'、'有哪些大师'、'传承人信息'等问题时使用此工具。",
        returnDirect = false
    )
    public String searchInheritors(
        @ToolParam(description = "搜索关键词，如传承人姓名、称号或地域") String keyword
    ) {
        try {
            log.info("AI工具调用: 搜索传承人, keyword={}", keyword);
            
            LambdaQueryWrapper<Inheritor> wrapper = new LambdaQueryWrapper<>();
            wrapper.like(Inheritor::getName, keyword)
                   .or().like(Inheritor::getTitle, keyword)
                   .or().like(Inheritor::getRegion, keyword)
                   .orderByDesc(Inheritor::getCreateTime)
                   .last("LIMIT 10");
            
            List<Inheritor> inheritors = inheritorMapper.selectList(wrapper);
            
            if (inheritors.isEmpty()) {
                return String.format("未找到包含'%s'的传承人信息。", keyword);
            }
            
            StringBuilder result = new StringBuilder(String.format("找到 %d 位传承人：\n\n", inheritors.size()));
            for (Inheritor inheritor : inheritors) {
                result.append(String.format("**%s**\n", inheritor.getName()));
                if (inheritor.getTitle() != null && !inheritor.getTitle().isEmpty()) {
                    result.append(String.format("- 称号：%s\n", inheritor.getTitle()));
                }
                if (inheritor.getRegion() != null && !inheritor.getRegion().isEmpty()) {
                    result.append(String.format("- 地域：%s\n", inheritor.getRegion()));
                }
                if (inheritor.getBio() != null && !inheritor.getBio().isEmpty()) {
                    String bio = inheritor.getBio().length() > 80 
                        ? inheritor.getBio().substring(0, 80) + "..." 
                        : inheritor.getBio();
                    result.append(String.format("- 简介：%s\n", bio));
                }
                result.append("\n");
            }
            
            return result.toString();
            
        } catch (Exception e) {
            log.error("搜索传承人失败: {}", e.getMessage(), e);
            return "查询传承人信息时发生错误，请稍后重试。";
        }
    }

    // ==================== 活动查询工具 ====================
    
    /**
     * 查询正在进行的活动
     * 
     * @return 活动列表
     */
    @Tool(
        name = "getOngoingActivities",
        description = "查询当前正在进行或即将开始的非遗活动。" +
                "当用户询问'有什么活动'、'最近的活动'、'可以参加的活动'等问题时使用此工具。",
        returnDirect = false
    )
    public String getOngoingActivities() {
        try {
            log.info("AI工具调用: 查询正在进行的活动");
            
            LocalDateTime now = LocalDateTime.now();
            LambdaQueryWrapper<Activity> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(Activity::getStatus, 1)
                   .ge(Activity::getEndTime, now)  // 结束时间大于等于现在
                   .orderByAsc(Activity::getStartTime)
                   .last("LIMIT 10");
            
            List<Activity> activities = activityMapper.selectList(wrapper);
            
            if (activities.isEmpty()) {
                return "当前暂无正在进行或即将开始的活动，请关注后续更新。";
            }
            
            StringBuilder result = new StringBuilder("**正在进行或即将开始的活动：**\n\n");
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
            
            for (Activity activity : activities) {
                result.append(String.format("**%s**\n", activity.getTitle()));
                result.append(String.format("- 时间：%s 至 %s\n", 
                    activity.getStartTime().format(formatter),
                    activity.getEndTime().format(formatter)));
                result.append(String.format("- 地点：%s\n", activity.getLocation()));
                
                // 判断活动状态
                if (activity.getStartTime().isAfter(now)) {
                    result.append("- 状态：即将开始\n");
                } else {
                    result.append("- 状态：进行中\n");
                }
                
                if (activity.getDescription() != null) {
                    String desc = activity.getDescription().length() > 80 
                        ? activity.getDescription().substring(0, 80) + "..." 
                        : activity.getDescription();
                    result.append(String.format("- 简介：%s\n", desc));
                }
                result.append("\n");
            }
            
            return result.toString();
            
        } catch (Exception e) {
            log.error("查询活动失败: {}", e.getMessage(), e);
            return "查询活动信息时发生错误，请稍后重试。";
        }
    }

    // ==================== 课程查询工具 ====================
    
    /**
     * 搜索课程
     * 
     * @param keyword 搜索关键词
     * @return 课程列表
     */
    @Tool(
        name = "searchCourses",
        description = "搜索非遗课程，支持按课程名称、技艺类型搜索。" +
                "当用户询问'有什么课程'、'学习XX'、'课程推荐'等问题时使用此工具。",
        returnDirect = false
    )
    public String searchCourses(
        @ToolParam(description = "搜索关键词，如课程名称或技艺类型") String keyword
    ) {
        try {
            log.info("AI工具调用: 搜索课程, keyword={}", keyword);
            
            LambdaQueryWrapper<Course> wrapper = new LambdaQueryWrapper<>();
            wrapper.like(Course::getTitle, keyword)
                   .or().like(Course::getDescription, keyword)
                   .eq(Course::getStatus, 1)
                   .orderByDesc(Course::getCreateTime)
                   .last("LIMIT 10");
            
            List<Course> courses = courseMapper.selectList(wrapper);
            
            if (courses.isEmpty()) {
                return String.format("未找到包含'%s'的课程。", keyword);
            }
            
            StringBuilder result = new StringBuilder(String.format("找到 %d 个相关课程：\n\n", courses.size()));
            for (Course course : courses) {
                result.append(String.format("**%s**\n", course.getTitle()));
                if (course.getLevel() != null && !course.getLevel().isEmpty()) {
                    result.append(String.format("- 难度：%s\n", course.getLevel()));
                }
                if (course.getDescription() != null) {
                    String desc = course.getDescription().length() > 80 
                        ? course.getDescription().substring(0, 80) + "..." 
                        : course.getDescription();
                    result.append(String.format("- 简介：%s\n", desc));
                }
                result.append("\n");
            }
            
            return result.toString();
            
        } catch (Exception e) {
            log.error("搜索课程失败: {}", e.getMessage(), e);
            return "查询课程信息时发生错误，请稍后重试。";
        }
    }

    // ==================== 商品查询工具 ====================
    
    /**
     * 搜索非遗手办商品
     * 
     * @param keyword 搜索关键词
     * @return 商品列表
     */
    @Tool(
        name = "searchProducts",
        description = "搜索非遗手办商品，支持按商品名称搜索。" +
                "当用户询问'有什么商品'、'想买XX'、'手办推荐'等问题时使用此工具。",
        returnDirect = false
    )
    public String searchProducts(
        @ToolParam(description = "搜索关键词，如商品名称或类型") String keyword
    ) {
        try {
            log.info("AI工具调用: 搜索商品, keyword={}", keyword);
            
            LambdaQueryWrapper<ShopProduct> wrapper = new LambdaQueryWrapper<>();
            wrapper.like(ShopProduct::getTitle, keyword)
                   .or().like(ShopProduct::getDetail, keyword)
                   .eq(ShopProduct::getStatus, 1)
                   .orderByDesc(ShopProduct::getCreateTime)
                   .last("LIMIT 10");
            
            List<ShopProduct> products = shopProductMapper.selectList(wrapper);
            
            if (products.isEmpty()) {
                return String.format("未找到包含'%s'的商品。", keyword);
            }
            
            StringBuilder result = new StringBuilder(String.format("找到 %d 个相关商品：\n\n", products.size()));
            for (ShopProduct product : products) {
                result.append(String.format("**%s**\n", product.getTitle()));
                result.append(String.format("- 价格：¥%.2f\n", product.getPrice()));
                if (product.getStock() != null) {
                    result.append(String.format("- 库存：%d\n", product.getStock()));
                }
                if (product.getDetail() != null) {
                    String detail = product.getDetail().length() > 80 
                        ? product.getDetail().substring(0, 80) + "..." 
                        : product.getDetail();
                    result.append(String.format("- 详情：%s\n", detail));
                }
                result.append("\n");
            }
            
            return result.toString();
            
        } catch (Exception e) {
            log.error("搜索商品失败: {}", e.getMessage(), e);
            return "查询商品信息时发生错误，请稍后重试。";
        }
    }

    // ==================== 资讯查询工具 ====================

    @Tool(
        name = "searchNews",
        description = "搜索非遗相关资讯（新闻动态、专题报道、通知公告）。" +
                "当用户询问'最新新闻'、'非遗资讯'、'有什么通知'等问题时使用此工具。",
        returnDirect = false
    )
    public String searchNews(
        @ToolParam(description = "搜索关键词，如'苏绣'、'传承'、'保护'等") String keyword
    ) {
        try {
            log.info("AI工具调用: 搜索资讯, keyword={}", keyword);

            LambdaQueryWrapper<News> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(News::getStatus, 1)
                   .and(q -> q.like(News::getTitle, keyword).or().like(News::getSummary, keyword))
                   .orderByDesc(News::getCreateTime)
                   .last("LIMIT 10");

            List<News> newsList = newsMapper.selectList(wrapper);

            if (newsList.isEmpty()) {
                return String.format("未找到包含'%s'的资讯。", keyword);
            }

            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
            StringBuilder result = new StringBuilder(String.format("找到 %d 条相关资讯：\n\n", newsList.size()));
            for (News news : newsList) {
                result.append(String.format("**%s**\n", news.getTitle()));
                if (news.getCreateTime() != null) {
                    result.append(String.format("- 发布时间：%s\n", news.getCreateTime().format(formatter)));
                }
                if (news.getSource() != null && !news.getSource().isEmpty()) {
                    result.append(String.format("- 来源：%s\n", news.getSource()));
                }
                if (news.getSummary() != null && !news.getSummary().isEmpty()) {
                    String summary = news.getSummary().length() > 100
                        ? news.getSummary().substring(0, 100) + "..."
                        : news.getSummary();
                    result.append(String.format("- 摘要：%s\n", summary));
                }
                result.append("\n");
            }
            return result.toString();
        } catch (Exception e) {
            log.error("搜索资讯失败: {}", e.getMessage(), e);
            return "查询资讯时发生错误，请稍后重试。";
        }
    }

    // ==================== 学术查询工具 ====================

    @Tool(
        name = "searchAcademics",
        description = "搜索非遗学术内容（论坛、调研、访谈、学科建设）。" +
                "当用户询问'学术研究'、'非遗论文'、'调研报告'、'访谈'等问题时使用此工具。",
        returnDirect = false
    )
    public String searchAcademics(
        @ToolParam(description = "搜索关键词，如'传承'、'保护'、'调研'等") String keyword
    ) {
        try {
            log.info("AI工具调用: 搜索学术, keyword={}", keyword);

            LambdaQueryWrapper<Academic> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(Academic::getStatus, 1)
                   .and(q -> q.like(Academic::getTitle, keyword).or().like(Academic::getSummary, keyword))
                   .orderByDesc(Academic::getCreateTime)
                   .last("LIMIT 10");

            List<Academic> academics = academicMapper.selectList(wrapper);

            if (academics.isEmpty()) {
                return String.format("未找到包含'%s'的学术内容。", keyword);
            }

            StringBuilder result = new StringBuilder(String.format("找到 %d 条相关学术内容：\n\n", academics.size()));
            for (Academic a : academics) {
                result.append(String.format("**%s**\n", a.getTitle()));
                if (a.getAuthor() != null && !a.getAuthor().isEmpty()) {
                    result.append(String.format("- 作者：%s\n", a.getAuthor()));
                }
                if (a.getSummary() != null && !a.getSummary().isEmpty()) {
                    String summary = a.getSummary().length() > 100
                        ? a.getSummary().substring(0, 100) + "..."
                        : a.getSummary();
                    result.append(String.format("- 摘要：%s\n", summary));
                }
                result.append("\n");
            }
            return result.toString();
        } catch (Exception e) {
            log.error("搜索学术失败: {}", e.getMessage(), e);
            return "查询学术内容时发生错误，请稍后重试。";
        }
    }

    // ==================== 政策法规查询工具 ====================

    @Tool(
        name = "searchPolicies",
        description = "搜索非遗相关政策法规（国内法规、联合国教科文组织文件、重要论述）。" +
                "当用户询问'非遗政策'、'法规'、'保护条例'、'文件'等问题时使用此工具。",
        returnDirect = false
    )
    public String searchPolicies(
        @ToolParam(description = "搜索关键词，如'保护'、'传承'、'非遗法'等") String keyword
    ) {
        try {
            log.info("AI工具调用: 搜索政策法规, keyword={}", keyword);

            LambdaQueryWrapper<Policy> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(Policy::getStatus, 1)
                   .like(Policy::getTitle, keyword)
                   .orderByDesc(Policy::getCreateTime)
                   .last("LIMIT 10");

            List<Policy> policies = policyMapper.selectList(wrapper);

            if (policies.isEmpty()) {
                return String.format("未找到包含'%s'的政策法规。", keyword);
            }

            StringBuilder result = new StringBuilder(String.format("找到 %d 条相关政策法规：\n\n", policies.size()));
            for (Policy p : policies) {
                result.append(String.format("**%s**\n", p.getTitle()));
                if (p.getPublishYear() != null) {
                    result.append(String.format("- 发布年份：%d\n", p.getPublishYear()));
                }
                if (p.getSource() != null && !p.getSource().isEmpty()) {
                    result.append(String.format("- 来源：%s\n", p.getSource()));
                }
                result.append("\n");
            }
            return result.toString();
        } catch (Exception e) {
            log.error("搜索政策法规失败: {}", e.getMessage(), e);
            return "查询政策法规时发生错误，请稍后重试。";
        }
    }

    // ==================== 百科查询工具 ====================

    @Tool(
        name = "searchEncyclopedia",
        description = "搜索非遗百科知识（申报指南、知识窗）。" +
                "当用户询问'非遗申报'、'怎么申请非遗'、'非遗百科'、'非遗知识'等问题时使用此工具。",
        returnDirect = false
    )
    public String searchEncyclopedia(
        @ToolParam(description = "搜索关键词，如'申报'、'评审'、'名录'等") String keyword
    ) {
        try {
            log.info("AI工具调用: 搜索百科, keyword={}", keyword);

            LambdaQueryWrapper<Encyclopedia> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(Encyclopedia::getStatus, 1)
                   .and(q -> q.like(Encyclopedia::getTitle, keyword).or().like(Encyclopedia::getKeywords, keyword))
                   .orderByAsc(Encyclopedia::getSortOrder)
                   .last("LIMIT 10");

            List<Encyclopedia> list = encyclopediaMapper.selectList(wrapper);

            if (list.isEmpty()) {
                return String.format("未找到包含'%s'的百科内容。", keyword);
            }

            StringBuilder result = new StringBuilder(String.format("找到 %d 条相关百科内容：\n\n", list.size()));
            for (Encyclopedia enc : list) {
                result.append(String.format("**%s**\n", enc.getTitle()));
                if (enc.getKeywords() != null && !enc.getKeywords().isEmpty()) {
                    result.append(String.format("- 关键词：%s\n", enc.getKeywords()));
                }
                if (enc.getProcedureText() != null && !enc.getProcedureText().isEmpty()) {
                    String proc = enc.getProcedureText().length() > 100
                        ? enc.getProcedureText().substring(0, 100) + "..."
                        : enc.getProcedureText();
                    result.append(String.format("- 相关程序：%s\n", proc));
                }
                result.append("\n");
            }
            return result.toString();
        } catch (Exception e) {
            log.error("搜索百科失败: {}", e.getMessage(), e);
            return "查询百科内容时发生错误，请稍后重试。";
        }
    }

    // ==================== 机构查询工具 ====================

    @Tool(
        name = "searchOrganizations",
        description = "搜索非遗相关机构（保护中心、研究院、协会等）。" +
                "当用户询问'非遗机构'、'保护中心'、'研究院'等问题时使用此工具。",
        returnDirect = false
    )
    public String searchOrganizations(
        @ToolParam(description = "搜索关键词，如机构名称'保护中心'、'研究院'等") String keyword
    ) {
        try {
            log.info("AI工具调用: 搜索机构, keyword={}", keyword);

            LambdaQueryWrapper<Organization> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(Organization::getStatus, 1)
                   .like(Organization::getName, keyword)
                   .orderByDesc(Organization::getCreateTime)
                   .last("LIMIT 10");

            List<Organization> orgs = organizationMapper.selectList(wrapper);

            if (orgs.isEmpty()) {
                return String.format("未找到包含'%s'的机构。", keyword);
            }

            StringBuilder result = new StringBuilder(String.format("找到 %d 个相关机构：\n\n", orgs.size()));
            for (Organization org : orgs) {
                result.append(String.format("**%s**\n", org.getName()));
                if (org.getIntroduction() != null && !org.getIntroduction().isEmpty()) {
                    String intro = org.getIntroduction().replaceAll("<[^>]+>", "");
                    intro = intro.length() > 100 ? intro.substring(0, 100) + "..." : intro;
                    result.append(String.format("- 简介：%s\n", intro));
                }
                result.append("\n");
            }
            return result.toString();
        } catch (Exception e) {
            log.error("搜索机构失败: {}", e.getMessage(), e);
            return "查询机构信息时发生错误，请稍后重试。";
        }
    }

    // ==================== UNESCO名录查询工具 ====================

    @Tool(
        name = "searchUnescoRegistry",
        description = "搜索联合国教科文组织非物质文化遗产名录（名册）项目。" +
                "当用户询问'UNESCO名录'、'世界非遗'、'人类非遗代表作'、'联合国教科文组织'等问题时使用此工具。",
        returnDirect = false
    )
    public String searchUnescoRegistry(
        @ToolParam(description = "搜索关键词，如'昆曲'、'京剧'、'二十四节气'等") String keyword
    ) {
        try {
            log.info("AI工具调用: 搜索UNESCO名录, keyword={}", keyword);

            LambdaQueryWrapper<UnescoRegistry> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(UnescoRegistry::getStatus, 1)
                   .like(UnescoRegistry::getName, keyword)
                   .orderByDesc(UnescoRegistry::getInscriptionYear)
                   .last("LIMIT 10");

            List<UnescoRegistry> list = unescoRegistryMapper.selectList(wrapper);

            if (list.isEmpty()) {
                return String.format("未找到包含'%s'的UNESCO名录项目。", keyword);
            }

            StringBuilder result = new StringBuilder(String.format("找到 %d 个UNESCO名录项目：\n\n", list.size()));
            for (UnescoRegistry r : list) {
                result.append(String.format("**%s**\n", r.getName()));
                if (r.getInscriptionYear() != null) {
                    result.append(String.format("- 列入年份：%d\n", r.getInscriptionYear()));
                }
                result.append(String.format("- 申报方式：%s\n", r.getDeclarationMethod() == 1 ? "联合申报" : "单独申报"));
                result.append("\n");
            }
            return result.toString();
        } catch (Exception e) {
            log.error("搜索UNESCO名录失败: {}", e.getMessage(), e);
            return "查询UNESCO名录时发生错误，请稍后重试。";
        }
    }

    // ==================== 文化生态保护区查询工具 ====================

    @Tool(
        name = "searchEcoProtectionAreas",
        description = "搜索国家级文化生态保护区。" +
                "当用户询问'文化生态保护区'、'生态保护'、'保护区'等问题时使用此工具。",
        returnDirect = false
    )
    public String searchEcoProtectionAreas(
        @ToolParam(description = "搜索关键词，如保护区名称或地区") String keyword
    ) {
        try {
            log.info("AI工具调用: 搜索文化生态保护区, keyword={}", keyword);

            LambdaQueryWrapper<EcoProtectionArea> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(EcoProtectionArea::getStatus, 1)
                   .and(q -> q.like(EcoProtectionArea::getName, keyword).or().like(EcoProtectionArea::getRegion, keyword))
                   .orderByDesc(EcoProtectionArea::getCreateTime)
                   .last("LIMIT 10");

            List<EcoProtectionArea> list = ecoProtectionAreaMapper.selectList(wrapper);

            if (list.isEmpty()) {
                return String.format("未找到包含'%s'的文化生态保护区。", keyword);
            }

            StringBuilder result = new StringBuilder(String.format("找到 %d 个文化生态保护区：\n\n", list.size()));
            for (EcoProtectionArea area : list) {
                result.append(String.format("**%s**\n", area.getName()));
                if (area.getRegion() != null) {
                    result.append(String.format("- 地区：%s\n", area.getRegion()));
                }
                if (area.getNationalProjectCount() != null) {
                    result.append(String.format("- 国家级项目数：%d\n", area.getNationalProjectCount()));
                }
                result.append("\n");
            }
            return result.toString();
        } catch (Exception e) {
            log.error("搜索文化生态保护区失败: {}", e.getMessage(), e);
            return "查询文化生态保护区时发生错误，请稍后重试。";
        }
    }

    // ==================== 保护示范基地查询工具 ====================

    @Tool(
        name = "searchEcoDemoBases",
        description = "搜索非遗保护示范基地。" +
                "当用户询问'示范基地'、'保护基地'、'非遗基地'等问题时使用此工具。",
        returnDirect = false
    )
    public String searchEcoDemoBases(
        @ToolParam(description = "搜索关键词，如基地名称或省份") String keyword
    ) {
        try {
            log.info("AI工具调用: 搜索保护示范基地, keyword={}", keyword);

            LambdaQueryWrapper<EcoDemoBase> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(EcoDemoBase::getStatus, 1)
                   .and(q -> q.like(EcoDemoBase::getBaseName, keyword).or().like(EcoDemoBase::getProvince, keyword))
                   .orderByDesc(EcoDemoBase::getCreateTime)
                   .last("LIMIT 10");

            List<EcoDemoBase> list = ecoDemoBaseMapper.selectList(wrapper);

            if (list.isEmpty()) {
                return String.format("未找到包含'%s'的保护示范基地。", keyword);
            }

            StringBuilder result = new StringBuilder(String.format("找到 %d 个保护示范基地：\n\n", list.size()));
            for (EcoDemoBase base : list) {
                result.append(String.format("**%s**\n", base.getBaseName()));
                if (base.getProvince() != null) {
                    result.append(String.format("- 省份：%s\n", base.getProvince()));
                }
                if (base.getProjectCategory() != null) {
                    result.append(String.format("- 项目类别：%s\n", base.getProjectCategory()));
                }
                result.append("\n");
            }
            return result.toString();
        } catch (Exception e) {
            log.error("搜索保护示范基地失败: {}", e.getMessage(), e);
            return "查询保护示范基地时发生错误，请稍后重试。";
        }
    }


}


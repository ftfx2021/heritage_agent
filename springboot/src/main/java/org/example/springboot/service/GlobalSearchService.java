package org.example.springboot.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.example.springboot.dto.response.GlobalSearchResultDTO;
import org.example.springboot.entity.*;
import org.example.springboot.mapper.*;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.*;

/**
 * 全局搜索服务
 * @author system
 */
@Slf4j
@Service
public class GlobalSearchService {

    @Resource
    private HeritageItemMapper heritageItemMapper;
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

    /**
     * 全局搜索（跨实体）
     */
    public Page<GlobalSearchResultDTO> globalSearch(String keyword, String type,
            String startDate, String endDate, Long current, Long size) {
        String kw = keyword == null ? "" : keyword.trim();
        if (kw.isEmpty()) {
            return new Page<>(current, size);
        }

        LocalDateTime startTime = parseStart(startDate);
        LocalDateTime endTime = parseEnd(endDate);

        List<GlobalSearchResultDTO> allResults = new ArrayList<>();

        if (type == null || type.isEmpty()) {
            allResults.addAll(searchHeritage(kw, startTime, endTime));
            allResults.addAll(searchNews(kw, startTime, endTime));
            allResults.addAll(searchAcademic(kw, startTime, endTime));
            allResults.addAll(searchPolicy(kw, startTime, endTime));
            allResults.addAll(searchEncyclopedia(kw, startTime, endTime));
            allResults.addAll(searchOrganization(kw, startTime, endTime));
        } else {
            switch (type) {
                case "heritage" -> allResults.addAll(searchHeritage(kw, startTime, endTime));
                case "news" -> allResults.addAll(searchNews(kw, startTime, endTime));
                case "academic" -> allResults.addAll(searchAcademic(kw, startTime, endTime));
                case "policy" -> allResults.addAll(searchPolicy(kw, startTime, endTime));
                case "encyclopedia" -> allResults.addAll(searchEncyclopedia(kw, startTime, endTime));
                case "organization" -> allResults.addAll(searchOrganization(kw, startTime, endTime));
            }
        }

        // 按创建时间倒序
        allResults.sort(Comparator.comparing(
                GlobalSearchResultDTO::getCreateTime, Comparator.nullsLast(Comparator.reverseOrder())));

        // 手动分页
        int total = allResults.size();
        int fromIndex = (int) ((current - 1) * size);
        int toIndex = Math.min(fromIndex + size.intValue(), total);

        Page<GlobalSearchResultDTO> page = new Page<>(current, size);
        page.setTotal(total);
        page.setRecords(fromIndex >= total ? List.of() : allResults.subList(fromIndex, toIndex));
        return page;
    }

    /**
     * 统计各类型数量（用于前端Tab显示）
     */
    public Map<String, Long> countByType(String keyword, String startDate, String endDate) {
        String kw = keyword == null ? "" : keyword.trim();
        Map<String, Long> counts = new LinkedHashMap<>();
        if (kw.isEmpty()) return counts;

        LocalDateTime startTime = parseStart(startDate);
        LocalDateTime endTime = parseEnd(endDate);

        counts.put("heritage", (long) searchHeritage(kw, startTime, endTime).size());
        counts.put("news", (long) searchNews(kw, startTime, endTime).size());
        counts.put("academic", (long) searchAcademic(kw, startTime, endTime).size());
        counts.put("policy", (long) searchPolicy(kw, startTime, endTime).size());
        counts.put("encyclopedia", (long) searchEncyclopedia(kw, startTime, endTime).size());
        counts.put("organization", (long) searchOrganization(kw, startTime, endTime).size());

        long totalCount = counts.values().stream().mapToLong(Long::longValue).sum();
        Map<String, Long> result = new LinkedHashMap<>();
        result.put("all", totalCount);
        result.putAll(counts);
        return result;
    }

    private LocalDateTime parseStart(String dateStr) {
        if (dateStr == null || dateStr.isEmpty()) return null;
        try { return LocalDate.parse(dateStr).atStartOfDay(); }
        catch (Exception e) { return null; }
    }

    private LocalDateTime parseEnd(String dateStr) {
        if (dateStr == null || dateStr.isEmpty()) return null;
        try { return LocalDate.parse(dateStr).atTime(LocalTime.MAX); }
        catch (Exception e) { return null; }
    }

    private List<GlobalSearchResultDTO> searchHeritage(String kw, LocalDateTime start, LocalDateTime end) {
        LambdaQueryWrapper<HeritageItem> w = new LambdaQueryWrapper<>();
        w.eq(HeritageItem::getStatus, 2)
         .and(q -> q.like(HeritageItem::getTitle, kw).or().like(HeritageItem::getSummary, kw));
        if (start != null) w.ge(HeritageItem::getCreateTime, start);
        if (end != null) w.le(HeritageItem::getCreateTime, end);
        w.orderByDesc(HeritageItem::getCreateTime).last("LIMIT 50");
        return heritageItemMapper.selectList(w).stream().map(e ->
                GlobalSearchResultDTO.builder()
                        .id(e.getId()).title(e.getTitle()).summary(e.getSummary())
                        .type("heritage").typeName("非遗作品")
                        .createTime(e.getCreateTime()).build()
        ).toList();
    }

    private List<GlobalSearchResultDTO> searchNews(String kw, LocalDateTime start, LocalDateTime end) {
        LambdaQueryWrapper<News> w = new LambdaQueryWrapper<>();
        w.eq(News::getStatus, 1)
         .and(q -> q.like(News::getTitle, kw).or().like(News::getSummary, kw));
        if (start != null) w.ge(News::getCreateTime, start);
        if (end != null) w.le(News::getCreateTime, end);
        w.orderByDesc(News::getCreateTime).last("LIMIT 50");
        return newsMapper.selectList(w).stream().map(e ->
                GlobalSearchResultDTO.builder()
                        .id(String.valueOf(e.getId())).title(e.getTitle()).summary(e.getSummary())
                        .type("news").typeName("资讯").coverUrl(e.getCoverUrl())
                        .createTime(e.getCreateTime()).build()
        ).toList();
    }

    private List<GlobalSearchResultDTO> searchAcademic(String kw, LocalDateTime start, LocalDateTime end) {
        LambdaQueryWrapper<Academic> w = new LambdaQueryWrapper<>();
        w.eq(Academic::getStatus, 1)
         .and(q -> q.like(Academic::getTitle, kw).or().like(Academic::getSummary, kw));
        if (start != null) w.ge(Academic::getCreateTime, start);
        if (end != null) w.le(Academic::getCreateTime, end);
        w.orderByDesc(Academic::getCreateTime).last("LIMIT 50");
        return academicMapper.selectList(w).stream().map(e ->
                GlobalSearchResultDTO.builder()
                        .id(String.valueOf(e.getId())).title(e.getTitle()).summary(e.getSummary())
                        .type("academic").typeName("学术").coverUrl(e.getCoverUrl())
                        .createTime(e.getCreateTime()).build()
        ).toList();
    }

    private List<GlobalSearchResultDTO> searchPolicy(String kw, LocalDateTime start, LocalDateTime end) {
        LambdaQueryWrapper<Policy> w = new LambdaQueryWrapper<>();
        w.eq(Policy::getStatus, 1).like(Policy::getTitle, kw);
        if (start != null) w.ge(Policy::getCreateTime, start);
        if (end != null) w.le(Policy::getCreateTime, end);
        w.orderByDesc(Policy::getCreateTime).last("LIMIT 50");
        return policyMapper.selectList(w).stream().map(e ->
                GlobalSearchResultDTO.builder()
                        .id(String.valueOf(e.getId())).title(e.getTitle())
                        .type("policy").typeName("政策法规")
                        .createTime(e.getCreateTime()).build()
        ).toList();
    }

    private List<GlobalSearchResultDTO> searchEncyclopedia(String kw, LocalDateTime start, LocalDateTime end) {
        LambdaQueryWrapper<Encyclopedia> w = new LambdaQueryWrapper<>();
        w.eq(Encyclopedia::getStatus, 1)
         .and(q -> q.like(Encyclopedia::getTitle, kw).or().like(Encyclopedia::getKeywords, kw));
        if (start != null) w.ge(Encyclopedia::getCreateTime, start);
        if (end != null) w.le(Encyclopedia::getCreateTime, end);
        w.orderByDesc(Encyclopedia::getCreateTime).last("LIMIT 50");
        return encyclopediaMapper.selectList(w).stream().map(e ->
                GlobalSearchResultDTO.builder()
                        .id(String.valueOf(e.getId())).title(e.getTitle())
                        .type("encyclopedia").typeName("百科")
                        .createTime(e.getCreateTime()).build()
        ).toList();
    }

    private List<GlobalSearchResultDTO> searchOrganization(String kw, LocalDateTime start, LocalDateTime end) {
        LambdaQueryWrapper<Organization> w = new LambdaQueryWrapper<>();
        w.eq(Organization::getStatus, 1).like(Organization::getName, kw);
        if (start != null) w.ge(Organization::getCreateTime, start);
        if (end != null) w.le(Organization::getCreateTime, end);
        w.orderByDesc(Organization::getCreateTime).last("LIMIT 50");
        return organizationMapper.selectList(w).stream().map(e ->
                GlobalSearchResultDTO.builder()
                        .id(String.valueOf(e.getId())).title(e.getName())
                        .type("organization").typeName("机构")
                        .createTime(e.getCreateTime()).build()
        ).toList();
    }
}

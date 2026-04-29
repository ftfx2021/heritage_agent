package org.example.springboot.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.example.springboot.common.Result;
import org.example.springboot.dto.response.GlobalSearchResultDTO;
import org.example.springboot.service.GlobalSearchService;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * 全局搜索控制器
 * @author system
 */
@Tag(name = "全局搜索", description = "跨模块全局搜索接口")
@RequestMapping("/search")
@RestController
@Slf4j
public class GlobalSearchController {

    @Resource
    private GlobalSearchService globalSearchService;

    @Operation(summary = "全局搜索")
    @GetMapping
    public Result<Page<GlobalSearchResultDTO>> globalSearch(
            @Parameter(description = "关键词") @RequestParam String keyword,
            @Parameter(description = "类型筛选：heritage/news/academic/policy/encyclopedia/organization") @RequestParam(required = false) String type,
            @Parameter(description = "开始日期 yyyy-MM-dd") @RequestParam(required = false) String startDate,
            @Parameter(description = "结束日期 yyyy-MM-dd") @RequestParam(required = false) String endDate,
            @Parameter(description = "当前页码") @RequestParam(defaultValue = "1") Long current,
            @Parameter(description = "每页大小") @RequestParam(defaultValue = "10") Long size) {
        return Result.success(globalSearchService.globalSearch(keyword, type, startDate, endDate, current, size));
    }

    @Operation(summary = "搜索结果各类型数量统计")
    @GetMapping("/count")
    public Result<Map<String, Long>> searchCount(
            @Parameter(description = "关键词") @RequestParam String keyword,
            @Parameter(description = "开始日期 yyyy-MM-dd") @RequestParam(required = false) String startDate,
            @Parameter(description = "结束日期 yyyy-MM-dd") @RequestParam(required = false) String endDate) {
        return Result.success(globalSearchService.countByType(keyword, startDate, endDate));
    }
}

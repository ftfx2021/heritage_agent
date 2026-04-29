package org.example.springboot.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.example.springboot.common.Result;
import org.example.springboot.dto.command.NewsCreateDTO;
import org.example.springboot.dto.command.NewsUpdateDTO;
import org.example.springboot.dto.response.NewsResponseDTO;
import org.example.springboot.service.NewsService;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 资讯管理控制器
 * @author system
 */
@Tag(name = "资讯管理", description = "资讯的增删改查操作")
@RequestMapping("/news")
@RestController
@Slf4j
@Validated
public class NewsController {

    @Resource
    private NewsService newsService;

    @Operation(summary = "后台分页查询")
    @GetMapping("/page")
    public Result<Page<NewsResponseDTO>> getNewsPage(
            @Parameter(description = "当前页码") @RequestParam(defaultValue = "1") Long current,
            @Parameter(description = "每页大小") @RequestParam(defaultValue = "10") Long size,
            @Parameter(description = "关键词") @RequestParam(required = false) String keyword,
            @Parameter(description = "大类") @RequestParam(required = false) Integer category,
            @Parameter(description = "子类") @RequestParam(required = false) Integer subCategory,
            @Parameter(description = "是否推介") @RequestParam(required = false) Integer isFeatured,
            @Parameter(description = "状态") @RequestParam(required = false) Integer status) {
        return Result.success(newsService.getNewsPage(current, size, keyword, category, subCategory, isFeatured, status));
    }

    @Operation(summary = "前台：获取推介资讯")
    @GetMapping("/front/featured")
    public Result<List<NewsResponseDTO>> getFeaturedNews(
            @Parameter(description = "数量限制") @RequestParam(defaultValue = "6") Integer limit) {
        return Result.success(newsService.getFeaturedNews(limit));
    }

    @Operation(summary = "前台：按大类分页查询")
    @GetMapping("/front/page")
    public Result<Page<NewsResponseDTO>> getNewsByCategoryPage(
            @Parameter(description = "当前页码") @RequestParam(defaultValue = "1") Long current,
            @Parameter(description = "每页大小") @RequestParam(defaultValue = "10") Long size,
            @Parameter(description = "大类") @RequestParam(required = false) Integer category,
            @Parameter(description = "子类") @RequestParam(required = false) Integer subCategory) {
        return Result.success(newsService.getNewsByCategoryPage(current, size, category, subCategory));
    }

    @Operation(summary = "前台：按大类获取最新N条")
    @GetMapping("/front/latest")
    public Result<List<NewsResponseDTO>> getLatestByCategory(
            @Parameter(description = "大类") @RequestParam(required = false) Integer category,
            @Parameter(description = "子类") @RequestParam(required = false) Integer subCategory,
            @Parameter(description = "数量") @RequestParam(defaultValue = "6") Integer limit) {
        return Result.success(newsService.getLatestByCategory(category, subCategory, limit));
    }

    @Operation(summary = "获取资讯详情")
    @GetMapping("/{id}")
    public Result<NewsResponseDTO> getNewsById(@PathVariable Long id) {
        return Result.success(newsService.getNewsById(id));
    }

    @Operation(summary = "创建资讯")
    @PostMapping
    public Result<Void> createNews(@Valid @RequestBody NewsCreateDTO dto) {
        newsService.createNews(dto);
        return Result.success();
    }

    @Operation(summary = "更新资讯")
    @PutMapping
    public Result<Void> updateNews(@Valid @RequestBody NewsUpdateDTO dto) {
        newsService.updateNews(dto);
        return Result.success();
    }

    @Operation(summary = "删除资讯")
    @DeleteMapping("/{id}")
    public Result<Void> deleteNews(@PathVariable Long id) {
        newsService.deleteNews(id);
        return Result.success();
    }

    @Operation(summary = "更新状态")
    @PutMapping("/{id}/status")
    public Result<Void> updateStatus(@PathVariable Long id, @RequestParam Integer status) {
        newsService.updateStatus(id, status);
        return Result.success();
    }

    @Operation(summary = "更新推介状态")
    @PutMapping("/{id}/featured")
    public Result<Void> updateFeatured(@PathVariable Long id, @RequestParam Integer isFeatured) {
        newsService.updateFeatured(id, isFeatured);
        return Result.success();
    }
}

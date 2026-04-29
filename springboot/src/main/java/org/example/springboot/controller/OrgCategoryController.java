package org.example.springboot.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.example.springboot.common.Result;
import org.example.springboot.dto.command.OrgCategoryCreateDTO;
import org.example.springboot.dto.command.OrgCategoryUpdateDTO;
import org.example.springboot.dto.response.OrgCategoryResponseDTO;
import org.example.springboot.service.OrgCategoryService;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 机构分类管理控制器
 * @author system
 */
@Tag(name = "机构分类管理", description = "机构分类的增删改查操作")
@RequestMapping("/org/category")
@RestController
@Slf4j
@Validated
public class OrgCategoryController {

    @Resource
    private OrgCategoryService orgCategoryService;

    @Operation(summary = "获取机构分类树形列表")
    @GetMapping("/tree")
    public Result<List<OrgCategoryResponseDTO>> getCategoryTree() {
        log.info("获取机构分类树形列表");
        List<OrgCategoryResponseDTO> tree = orgCategoryService.getCategoryTree();
        return Result.success(tree);
    }

    @Operation(summary = "获取所有机构分类列表（平铺）")
    @GetMapping("/list")
    public Result<List<OrgCategoryResponseDTO>> getAllCategories() {
        log.info("获取所有机构分类列表");
        List<OrgCategoryResponseDTO> categories = orgCategoryService.getAllCategories();
        return Result.success(categories);
    }

    @Operation(summary = "获取机构分类详情")
    @GetMapping("/{id}")
    public Result<OrgCategoryResponseDTO> getCategoryById(
            @Parameter(description = "分类ID") @PathVariable Long id) {
        log.info("获取机构分类详情，ID: {}", id);
        OrgCategoryResponseDTO category = orgCategoryService.getCategoryById(id);
        return Result.success(category);
    }

    @Operation(summary = "创建机构分类")
    @PostMapping
    public Result<Void> createCategory(@Valid @RequestBody OrgCategoryCreateDTO dto) {
        log.info("创建机构分类: {}", dto.getName());
        orgCategoryService.createCategory(dto);
        return Result.success();
    }

    @Operation(summary = "更新机构分类")
    @PutMapping
    public Result<Void> updateCategory(@Valid @RequestBody OrgCategoryUpdateDTO dto) {
        log.info("更新机构分类: {}", dto.getId());
        orgCategoryService.updateCategory(dto);
        return Result.success();
    }

    @Operation(summary = "删除机构分类")
    @DeleteMapping("/{id}")
    public Result<Void> deleteCategory(
            @Parameter(description = "分类ID") @PathVariable Long id) {
        log.info("删除机构分类，ID: {}", id);
        orgCategoryService.deleteCategory(id);
        return Result.success();
    }

    @Operation(summary = "更新机构分类状态")
    @PutMapping("/{id}/status")
    public Result<Void> updateCategoryStatus(
            @Parameter(description = "分类ID") @PathVariable Long id,
            @Parameter(description = "状态 0禁用 1启用") @RequestParam Integer status) {
        log.info("更新机构分类状态，ID: {}, 状态: {}", id, status);
        orgCategoryService.updateCategoryStatus(id, status);
        return Result.success();
    }
}

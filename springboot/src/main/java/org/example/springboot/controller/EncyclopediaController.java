package org.example.springboot.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.example.springboot.common.Result;
import org.example.springboot.dto.command.EncyclopediaCreateDTO;
import org.example.springboot.dto.command.EncyclopediaUpdateDTO;
import org.example.springboot.dto.response.EncyclopediaResponseDTO;
import org.example.springboot.service.EncyclopediaService;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 百科管理控制器
 * @author system
 */
@Tag(name = "百科管理", description = "百科的增删改查操作")
@RequestMapping("/encyclopedia")
@RestController
@Slf4j
@Validated
public class EncyclopediaController {

    @Resource
    private EncyclopediaService encyclopediaService;

    @Operation(summary = "后台分页查询")
    @GetMapping("/page")
    public Result<Page<EncyclopediaResponseDTO>> getEncyclopediaPage(
            @Parameter(description = "当前页码") @RequestParam(defaultValue = "1") Long current,
            @Parameter(description = "每页大小") @RequestParam(defaultValue = "10") Long size,
            @Parameter(description = "关键词") @RequestParam(required = false) String keyword,
            @Parameter(description = "类型") @RequestParam(required = false) Integer type,
            @Parameter(description = "子类型") @RequestParam(required = false) Integer subType,
            @Parameter(description = "状态") @RequestParam(required = false) Integer status) {
        return Result.success(encyclopediaService.getEncyclopediaPage(current, size, keyword, type, subType, status));
    }

    @Operation(summary = "前台：按类型查询列表")
    @GetMapping("/front/list")
    public Result<List<EncyclopediaResponseDTO>> getEncyclopediaByType(
            @Parameter(description = "类型：1申报指南 2知识窗") @RequestParam Integer type,
            @Parameter(description = "子类型") @RequestParam(required = false) Integer subType) {
        return Result.success(encyclopediaService.getEncyclopediaByType(type, subType));
    }

    @Operation(summary = "获取百科详情")
    @GetMapping("/{id}")
    public Result<EncyclopediaResponseDTO> getEncyclopediaById(@PathVariable Long id) {
        return Result.success(encyclopediaService.getEncyclopediaById(id));
    }

    @Operation(summary = "创建百科")
    @PostMapping
    public Result<Void> createEncyclopedia(@Valid @RequestBody EncyclopediaCreateDTO dto) {
        encyclopediaService.createEncyclopedia(dto);
        return Result.success();
    }

    @Operation(summary = "更新百科")
    @PutMapping
    public Result<Void> updateEncyclopedia(@Valid @RequestBody EncyclopediaUpdateDTO dto) {
        encyclopediaService.updateEncyclopedia(dto);
        return Result.success();
    }

    @Operation(summary = "删除百科")
    @DeleteMapping("/{id}")
    public Result<Void> deleteEncyclopedia(@PathVariable Long id) {
        encyclopediaService.deleteEncyclopedia(id);
        return Result.success();
    }

    @Operation(summary = "更新状态")
    @PutMapping("/{id}/status")
    public Result<Void> updateStatus(@PathVariable Long id, @RequestParam Integer status) {
        encyclopediaService.updateStatus(id, status);
        return Result.success();
    }
}

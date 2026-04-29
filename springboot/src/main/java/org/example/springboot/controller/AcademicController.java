package org.example.springboot.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.example.springboot.common.Result;
import org.example.springboot.dto.command.AcademicCreateDTO;
import org.example.springboot.dto.command.AcademicUpdateDTO;
import org.example.springboot.dto.response.AcademicResponseDTO;
import org.example.springboot.service.AcademicService;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

/**
 * 学术管理控制器
 * @author system
 */
@Tag(name = "学术管理", description = "学术的增删改查操作")
@RequestMapping("/academic")
@RestController
@Slf4j
@Validated
public class AcademicController {

    @Resource
    private AcademicService academicService;

    @Operation(summary = "后台分页查询")
    @GetMapping("/page")
    public Result<Page<AcademicResponseDTO>> getAcademicPage(
            @Parameter(description = "当前页码") @RequestParam(defaultValue = "1") Long current,
            @Parameter(description = "每页大小") @RequestParam(defaultValue = "10") Long size,
            @Parameter(description = "关键词") @RequestParam(required = false) String keyword,
            @Parameter(description = "类别") @RequestParam(required = false) Integer category,
            @Parameter(description = "状态") @RequestParam(required = false) Integer status) {
        return Result.success(academicService.getAcademicPage(current, size, keyword, category, status));
    }

    @Operation(summary = "前台：按类别分页查询")
    @GetMapping("/front/page")
    public Result<Page<AcademicResponseDTO>> getAcademicByCategoryPage(
            @Parameter(description = "当前页码") @RequestParam(defaultValue = "1") Long current,
            @Parameter(description = "每页大小") @RequestParam(defaultValue = "10") Long size,
            @Parameter(description = "类别") @RequestParam(required = false) Integer category) {
        return Result.success(academicService.getAcademicByCategoryPage(current, size, category));
    }

    @Operation(summary = "获取学术详情")
    @GetMapping("/{id}")
    public Result<AcademicResponseDTO> getAcademicById(@PathVariable Long id) {
        return Result.success(academicService.getAcademicById(id));
    }

    @Operation(summary = "创建学术")
    @PostMapping
    public Result<Void> createAcademic(@Valid @RequestBody AcademicCreateDTO dto) {
        academicService.createAcademic(dto);
        return Result.success();
    }

    @Operation(summary = "更新学术")
    @PutMapping
    public Result<Void> updateAcademic(@Valid @RequestBody AcademicUpdateDTO dto) {
        academicService.updateAcademic(dto);
        return Result.success();
    }

    @Operation(summary = "删除学术")
    @DeleteMapping("/{id}")
    public Result<Void> deleteAcademic(@PathVariable Long id) {
        academicService.deleteAcademic(id);
        return Result.success();
    }

    @Operation(summary = "更新状态")
    @PutMapping("/{id}/status")
    public Result<Void> updateStatus(@PathVariable Long id, @RequestParam Integer status) {
        academicService.updateStatus(id, status);
        return Result.success();
    }
}

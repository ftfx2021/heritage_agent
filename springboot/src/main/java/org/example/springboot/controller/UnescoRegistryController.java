package org.example.springboot.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.example.springboot.common.Result;
import org.example.springboot.dto.command.UnescoRegistryCreateDTO;
import org.example.springboot.dto.command.UnescoRegistryUpdateDTO;
import org.example.springboot.dto.response.UnescoRegistryResponseDTO;
import org.example.springboot.service.UnescoRegistryService;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 联合国教科文组织非遗名录管理控制器
 * @author system
 */
@Tag(name = "联合国教科文组织非遗名录管理", description = "非遗名录的增删改查操作")
@RequestMapping("/unesco-registry")
@RestController
@Slf4j
@Validated
public class UnescoRegistryController {

    @Resource
    private UnescoRegistryService unescoRegistryService;

    @Operation(summary = "分页查询名录列表（后台）")
    @GetMapping("/page")
    public Result<Page<UnescoRegistryResponseDTO>> getPage(
            @Parameter(description = "当前页码") @RequestParam(defaultValue = "1") Long current,
            @Parameter(description = "每页大小") @RequestParam(defaultValue = "10") Long size,
            @Parameter(description = "申报方式") @RequestParam(required = false) Integer declarationMethod,
            @Parameter(description = "列入年份") @RequestParam(required = false) Integer inscriptionYear,
            @Parameter(description = "申报国家ID") @RequestParam(required = false) Long declaringCountryId,
            @Parameter(description = "类型ID") @RequestParam(required = false) Long typeId,
            @Parameter(description = "关键词") @RequestParam(required = false) String keyword,
            @Parameter(description = "状态") @RequestParam(required = false) Integer status) {
        return Result.success(unescoRegistryService.getPage(current, size, declarationMethod,
                inscriptionYear, declaringCountryId, typeId, keyword, status));
    }

    @Operation(summary = "前台分页查询名录列表")
    @GetMapping("/front/page")
    public Result<Page<UnescoRegistryResponseDTO>> getFrontPage(
            @Parameter(description = "当前页码") @RequestParam(defaultValue = "1") Long current,
            @Parameter(description = "每页大小") @RequestParam(defaultValue = "9") Long size,
            @Parameter(description = "申报方式") @RequestParam(required = false) Integer declarationMethod,
            @Parameter(description = "列入年份") @RequestParam(required = false) Integer inscriptionYear,
            @Parameter(description = "申报国家ID") @RequestParam(required = false) Long declaringCountryId,
            @Parameter(description = "类型ID") @RequestParam(required = false) Long typeId,
            @Parameter(description = "关键词") @RequestParam(required = false) String keyword) {
        return Result.success(unescoRegistryService.getFrontPage(current, size, declarationMethod,
                inscriptionYear, declaringCountryId, typeId, keyword));
    }

    @Operation(summary = "获取统计数据")
    @GetMapping("/statistics")
    public Result<Map<String, Object>> getStatistics() {
        return Result.success(unescoRegistryService.getStatistics());
    }

    @Operation(summary = "获取所有列入年份列表")
    @GetMapping("/years")
    public Result<List<Integer>> getInscriptionYears() {
        return Result.success(unescoRegistryService.getInscriptionYears());
    }

    @Operation(summary = "获取中国入选项目（按年份分组）")
    @GetMapping("/china")
    public Result<Map<String, Object>> getChinaRegistry() {
        return Result.success(unescoRegistryService.getChinaRegistryByYear());
    }

    @Operation(summary = "获取名录详情")
    @GetMapping("/{id}")
    public Result<UnescoRegistryResponseDTO> getDetail(
            @Parameter(description = "名录ID") @PathVariable Long id) {
        return Result.success(unescoRegistryService.getDetail(id));
    }

    @Operation(summary = "获取同一年份入选项目")
    @GetMapping("/{id}/same-year")
    public Result<List<UnescoRegistryResponseDTO>> getSameYearItems(
            @Parameter(description = "名录ID") @PathVariable Long id,
            @Parameter(description = "列入年份") @RequestParam Integer inscriptionYear) {
        return Result.success(unescoRegistryService.getSameYearItems(id, inscriptionYear, 6));
    }

    @Operation(summary = "创建名录")
    @PostMapping
    public Result<Void> create(@Valid @RequestBody UnescoRegistryCreateDTO dto) {
        unescoRegistryService.create(dto);
        return Result.success();
    }

    @Operation(summary = "更新名录")
    @PutMapping
    public Result<Void> update(@Valid @RequestBody UnescoRegistryUpdateDTO dto) {
        unescoRegistryService.update(dto);
        return Result.success();
    }

    @Operation(summary = "删除名录")
    @DeleteMapping("/{id}")
    public Result<Void> delete(@Parameter(description = "名录ID") @PathVariable Long id) {
        unescoRegistryService.delete(id);
        return Result.success();
    }

    @Operation(summary = "更新名录状态")
    @PutMapping("/{id}/status")
    public Result<Void> updateStatus(
            @Parameter(description = "名录ID") @PathVariable Long id,
            @Parameter(description = "状态 0禁用 1启用") @RequestParam Integer status) {
        unescoRegistryService.updateStatus(id, status);
        return Result.success();
    }
}

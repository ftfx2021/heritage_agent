package org.example.springboot.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.example.springboot.common.Result;
import org.example.springboot.dto.command.OrganizationCreateDTO;
import org.example.springboot.dto.command.OrganizationUpdateDTO;
import org.example.springboot.dto.response.OrganizationResponseDTO;
import org.example.springboot.service.OrganizationService;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 机构管理控制器
 * @author system
 */
@Tag(name = "机构管理", description = "机构的增删改查操作")
@RequestMapping("/organization")
@RestController
@Slf4j
@Validated
public class OrganizationController {

    @Resource
    private OrganizationService organizationService;

    @Operation(summary = "分页查询机构列表")
    @GetMapping("/page")
    public Result<Page<OrganizationResponseDTO>> getOrganizationPage(
            @Parameter(description = "当前页码") @RequestParam(defaultValue = "1") Long current,
            @Parameter(description = "每页大小") @RequestParam(defaultValue = "10") Long size,
            @Parameter(description = "机构名称") @RequestParam(required = false) String name,
            @Parameter(description = "分类ID") @RequestParam(required = false) Long categoryId,
            @Parameter(description = "状态") @RequestParam(required = false) Integer status) {
        Page<OrganizationResponseDTO> result = organizationService.getOrganizationPage(current, size, name, categoryId, status);
        return Result.success(result);
    }

    @Operation(summary = "获取所有启用的机构列表", description = "前台使用")
    @GetMapping("/list/enabled")
    public Result<List<OrganizationResponseDTO>> getEnabledOrganizations() {
        List<OrganizationResponseDTO> list = organizationService.getEnabledOrganizations();
        return Result.success(list);
    }

    @Operation(summary = "获取机构详情")
    @GetMapping("/{id}")
    public Result<OrganizationResponseDTO> getOrganizationById(
            @Parameter(description = "机构ID") @PathVariable Long id) {
        OrganizationResponseDTO org = organizationService.getOrganizationById(id);
        return Result.success(org);
    }

    @Operation(summary = "创建机构")
    @PostMapping
    public Result<Void> createOrganization(@Valid @RequestBody OrganizationCreateDTO dto) {
        log.info("创建机构: {}", dto.getName());
        organizationService.createOrganization(dto);
        return Result.success();
    }

    @Operation(summary = "更新机构")
    @PutMapping
    public Result<Void> updateOrganization(@Valid @RequestBody OrganizationUpdateDTO dto) {
        log.info("更新机构: {}", dto.getId());
        organizationService.updateOrganization(dto);
        return Result.success();
    }

    @Operation(summary = "删除机构")
    @DeleteMapping("/{id}")
    public Result<Void> deleteOrganization(
            @Parameter(description = "机构ID") @PathVariable Long id) {
        log.info("删除机构，ID: {}", id);
        organizationService.deleteOrganization(id);
        return Result.success();
    }

    @Operation(summary = "更新机构状态")
    @PutMapping("/{id}/status")
    public Result<Void> updateStatus(
            @Parameter(description = "机构ID") @PathVariable Long id,
            @Parameter(description = "状态 0禁用 1启用") @RequestParam Integer status) {
        organizationService.updateStatus(id, status);
        return Result.success();
    }
}

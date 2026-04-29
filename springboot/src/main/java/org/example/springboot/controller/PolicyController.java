package org.example.springboot.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.example.springboot.common.Result;
import org.example.springboot.dto.command.PolicyCreateDTO;
import org.example.springboot.dto.command.PolicyUpdateDTO;
import org.example.springboot.dto.response.PolicyResponseDTO;
import org.example.springboot.service.PolicyService;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 政策法规管理控制器
 * @author system
 */
@Tag(name = "政策法规管理", description = "政策法规的增删改查操作")
@RequestMapping("/policy")
@RestController
@Slf4j
@Validated
public class PolicyController {

    @Resource
    private PolicyService policyService;

    @Operation(summary = "分页查询政策列表（后台）")
    @GetMapping("/page")
    public Result<Page<PolicyResponseDTO>> getPolicyPage(
            @Parameter(description = "当前页码") @RequestParam(defaultValue = "1") Long current,
            @Parameter(description = "每页大小") @RequestParam(defaultValue = "10") Long size,
            @Parameter(description = "关键词") @RequestParam(required = false) String keyword,
            @Parameter(description = "大类") @RequestParam(required = false) Integer majorCategory,
            @Parameter(description = "级别") @RequestParam(required = false) Integer level,
            @Parameter(description = "小类") @RequestParam(required = false) Integer subCategory,
            @Parameter(description = "发布年份") @RequestParam(required = false) Integer publishYear,
            @Parameter(description = "状态") @RequestParam(required = false) Integer status) {
        Page<PolicyResponseDTO> result = policyService.getPolicyPage(current, size, keyword, majorCategory, level, subCategory, publishYear, status);
        return Result.success(result);
    }

    @Operation(summary = "前台分页查询政策列表")
    @GetMapping("/front/page")
    public Result<Page<PolicyResponseDTO>> getEnabledPolicyPage(
            @Parameter(description = "当前页码") @RequestParam(defaultValue = "1") Long current,
            @Parameter(description = "每页大小") @RequestParam(defaultValue = "10") Long size,
            @Parameter(description = "关键词") @RequestParam(required = false) String keyword,
            @Parameter(description = "大类") @RequestParam(required = false) Integer majorCategory,
            @Parameter(description = "级别") @RequestParam(required = false) Integer level,
            @Parameter(description = "小类") @RequestParam(required = false) Integer subCategory,
            @Parameter(description = "发布年份") @RequestParam(required = false) Integer publishYear) {
        Page<PolicyResponseDTO> result = policyService.getEnabledPolicyPage(current, size, keyword, majorCategory, level, subCategory, publishYear);
        return Result.success(result);
    }

    @Operation(summary = "获取发布年份列表")
    @GetMapping("/years")
    public Result<List<Integer>> getPublishYears() {
        List<Integer> years = policyService.getPublishYears();
        return Result.success(years);
    }

    @Operation(summary = "获取政策详情")
    @GetMapping("/{id}")
    public Result<PolicyResponseDTO> getPolicyById(
            @Parameter(description = "政策ID") @PathVariable Long id) {
        PolicyResponseDTO policy = policyService.getPolicyById(id);
        return Result.success(policy);
    }

    @Operation(summary = "创建政策")
    @PostMapping
    public Result<Void> createPolicy(@Valid @RequestBody PolicyCreateDTO dto) {
        log.info("创建政策: {}", dto.getTitle());
        policyService.createPolicy(dto);
        return Result.success();
    }

    @Operation(summary = "更新政策")
    @PutMapping
    public Result<Void> updatePolicy(@Valid @RequestBody PolicyUpdateDTO dto) {
        log.info("更新政策: {}", dto.getId());
        policyService.updatePolicy(dto);
        return Result.success();
    }

    @Operation(summary = "删除政策")
    @DeleteMapping("/{id}")
    public Result<Void> deletePolicy(
            @Parameter(description = "政策ID") @PathVariable Long id) {
        log.info("删除政策，ID: {}", id);
        policyService.deletePolicy(id);
        return Result.success();
    }

    @Operation(summary = "更新政策状态")
    @PutMapping("/{id}/status")
    public Result<Void> updateStatus(
            @Parameter(description = "政策ID") @PathVariable Long id,
            @Parameter(description = "状态 0禁用 1启用") @RequestParam Integer status) {
        policyService.updateStatus(id, status);
        return Result.success();
    }
}
